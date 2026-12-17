package net.nexoria.client.modules;

import java.util.HashMap;
import java.util.Map;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.player.LocalPlayer;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.UserLists;
import net.nexoria.client.setting.NumberSetting;

/** Runs the chat messages / commands you set with ".macro <key> <text>" when you press the key. */
public class Macros extends Module {
	private final NumberSetting cooldown = num("Cooldown (ticks)", 10, 0, 200, 1);
	private final Map<Integer, Boolean> wasDown = new HashMap<>();
	private int wait;

	public Macros() {
		super("Macros", "Press a key to send a chat message or run a command. Set them with .macro <key> <text>.", Category.CLIENT);
	}

	@Override
	public void onTick() {
		if (wait > 0) wait--;
		if (mc.screen != null) {
			wasDown.clear(); // a key held while a menu was open shouldn't fire when it closes
			return;
		}
		LocalPlayer p = mc.player;
		long handle = mc.getWindow().handle();
		for (String entry : UserLists.get(UserLists.BINDS)) {
			int bar = entry.indexOf('|');
			if (bar < 1) continue;
			int key;
			try {
				key = Integer.parseInt(entry.substring(0, bar));
			} catch (NumberFormatException e) {
				continue;
			}
			boolean down = GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS;
			boolean was = wasDown.getOrDefault(key, false);
			wasDown.put(key, down);
			if (!down || was || wait > 0) continue;

			String text = entry.substring(bar + 1);
			if (text.startsWith("/")) p.connection.sendCommand(text.substring(1));
			else p.connection.sendChat(text);
			wait = cooldown.getInt();
		}
	}

	@Override
	protected void onEnable() {
		wasDown.clear();
	}
}
