package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.ModuleManager;

public class Panic extends Module {
	public Panic() {
		super("Panic", "Turns off every module at once.", Category.CLIENT);
	}

	@Override
	protected void onEnable() {
		for (Module m : ModuleManager.MODULES) {
			if (m != this && m.isEnabled() && !(m instanceof ClientModule)) m.setEnabled(false);
		}
		setEnabled(false);
	}
}
