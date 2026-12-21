package net.nexoria.client.core;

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
		try {
			if (value) onEnable(); else onDisable();
		} catch (Throwable t) {
			ModuleManager.LOGGER.error("Module {} failed on toggle", name, t);
		}
		Config.save();
		ClientModule cm = ClientModule.INSTANCE;
		if (!Config.isLoading() && mc.player != null && cm != null && cm.toggleMessages.get() && cm != this && !name.equals("Panic")) {
			Notifications.push(name + (value ? " enabled" : " disabled"), value ? Theme.accent() : 0xFFFF5566);
		}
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
