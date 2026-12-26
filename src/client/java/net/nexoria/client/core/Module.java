package net.nexoria.client.core;

import net.minecraft.client.KeyMapping;
import java.util.Set;
import java.util.HashSet;
import net.nexoria.client.setting.ActionSetting;
import net.nexoria.client.setting.ColorSetting;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.nexoria.client.gui.Notifications;
import net.nexoria.client.gui.Theme;
import net.nexoria.client.modules.ClientModule;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;
import net.nexoria.client.setting.Setting;

public abstract class Module {
	protected static final Minecraft mc = Minecraft.getInstance();

	public final String name;
	public final String description;
	public final Category category;
	private final Set<KeyMapping> heldKeys = new HashSet<>();
	private int changes;
	private int failures;
	private long lastFailure;
	public final List<Setting> settings = new ArrayList<>();
	/** When on, the keybind only keeps the module enabled while the key is held. */
	public final BoolSetting holdBind = new BoolSetting("Hold Bind", false);
	/** Untick to keep this module out of the on-screen module list. */
	public final BoolSetting showInList = new BoolSetting("Show In List", true);
	/** Tick to pin this module to the Favorites tab of the menu. */
	public final BoolSetting favorite = new BoolSetting("Favorite", false);

	private volatile boolean enabled;
	private int key = -1; // GLFW key code, -1 = unbound
	boolean keyWasDown;
	/** Smoothed cost in microseconds (see .debug perf). */
	public double tickMicros;
	public double renderMicros;

	protected Module(String name, String description, Category category) {
		this.name = name;
		this.description = description;
		this.category = category;
		settings.add(holdBind);
		settings.add(showInList);
		settings.add(favorite);
	}

	public boolean isEnabled() {
		return enabled;
	}

	public int getKey() {
		return key;
	}

	public void setKey(int key) {
		this.key = key;
	}

	public void toggle() {
		setEnabled(!enabled);
	}

	public void setEnabled(boolean value) {
		if (value == enabled) return;
		if (value && !License.allowed(this)) {
			Notifications.push("License required for " + name + " (.license <key>)", 0xFFFF5566);
			return;
		}
		enabled = value;
		int mine = ++changes;
		try {
			if (value) onEnable(); else onDisable();
		} catch (Throwable t) {
			ModuleManager.LOGGER.error("Module {} failed on toggle", name, t);
			if (value && mine == changes) {
				// it never started properly: roll back instead of leaving a half-enabled module behind
				enabled = false;
				try {
					onDisable();
				} catch (Throwable again) {
					ModuleManager.LOGGER.error("Module {} also failed to clean up", name, again);
				}
				releaseKeys();
				Notifications.push(name + " failed to start (see the log)", 0xFFFF5566);
				return;
			}
		}
		if (!enabled) {
			releaseKeys();
			stopActions();
		}
		// onEnable() may have switched the module straight off again; that inner call already saved and notified
		if (mine != changes) return;
		Config.save();
		ClientModule cm = ClientModule.INSTANCE;
		if (!Config.isLoading() && mc.player != null && cm != null && cm.toggleSounds.get()) net.nexoria.client.gui.Sounds.toggle(value);
		if (!Config.isLoading() && mc.player != null && cm != null && cm.toggleMessages.get() && cm != this && !name.equals("Panic")) {
			Notifications.push(name + (value ? " enabled" : " disabled"), value ? Theme.accent() : 0xFFFF5566);
		}
	}

	/**
	 * Holds or releases a movement/use key for this module. Keys held this way are let go automatically when the module
	 * is switched off, when you leave the world, and (for modules that pause in menus) when a screen opens.
	 * Releasing only affects a key this module is actually holding, so it never fights your own keyboard.
	 */
	protected void press(KeyMapping key, boolean down) {
		if (down) {
			key.setDown(true);
			heldKeys.add(key);
		} else if (heldKeys.remove(key)) {
			key.setDown(false);
		}
	}

	/** Lets go of every key this module is holding. */
	public void releaseKeys() {
		for (KeyMapping key : heldKeys) key.setDown(false);
		heldKeys.clear();
	}

	/** Short detail shown next to the name in the on-screen module list; "" for none. */
	public String listInfo() {
		for (Setting s : settings) {
			if (s instanceof ModeSetting m && m.name.equals("Mode")) return m.get();
		}
		return "";
	}

	/** True while this module is breaking a block itself. */
	public boolean isMining() {
		return false;
	}

	/** Abandon whatever is in progress (a block being mined...). Called when paused, switched off or leaving the world. */
	public void stopActions() {}

	/** Modules that steer or attack on their own override this to stop while a menu, chat or inventory is open. */
	public boolean pausesInScreens() {
		return false;
	}

	/** Counts a tick crash; true once it has happened often enough (5 times within 10 seconds) to give up. */
	boolean tickFailed() {
		long now = System.currentTimeMillis();
		if (now - lastFailure > 10_000L) failures = 0;
		lastFailure = now;
		return ++failures >= 5;
	}

	/** Used by the config loader: sets state without firing onEnable/onDisable. */
	void loadState(boolean value) {
		this.enabled = value;
	}

	protected BoolSetting bool(String name, boolean def) {
		BoolSetting s = new BoolSetting(name, def);
		settings.add(s);
		return s;
	}

	protected NumberSetting num(String name, double def, double min, double max, double step) {
		NumberSetting s = new NumberSetting(name, def, min, max, step);
		settings.add(s);
		return s;
	}

	/** Adds a button row to this module's options. */
	public ActionSetting addAction(String name, String tip, Runnable run) {
		ActionSetting a = new ActionSetting(name, tip, run);
		settings.add(a);
		return a;
	}

	protected ColorSetting color(String name, int rgb) {
		ColorSetting s = new ColorSetting(name, rgb);
		settings.add(s);
		return s;
	}

	protected ModeSetting mode(String name, String def, String... modes) {
		ModeSetting s = new ModeSetting(name, def, modes);
		settings.add(s);
		return s;
	}

	/** Called when the player disconnects / leaves the world. Drop any per-session state here (queued packets, timers...). */
	public void onWorldLeave() {}

	protected void onEnable() {}

	protected void onDisable() {}

	/** Called every client tick while enabled and in a world. */
	public void onTick() {}
}
