package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.ModuleManager;
import net.nexoria.client.setting.BoolSetting;

public class Panic extends Module {
	private final BoolSetting closeScreen = bool("Close Open Menu", true);
	private final BoolSetting clearChat = bool("Clear Chat Window", false);

	public Panic() {
		super("Panic", "Turns off every module at once.", Category.CLIENT);
	}

	@Override
	protected void onEnable() {
		for (Module m : ModuleManager.MODULES) {
			if (m != this && m.isEnabled() && !(m instanceof ClientModule)) m.setEnabled(false);
		}
		if (closeScreen.get() && mc.screen != null) mc.setScreen(null);
		if (clearChat.get() && mc.gui != null) mc.gui.getChat().clearMessages(true);
		setEnabled(false);
	}
}
