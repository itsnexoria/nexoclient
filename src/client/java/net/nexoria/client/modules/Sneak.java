package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

public class Sneak extends Module {
	public Sneak() {
		super("Sneak", "Holds the sneak key for you.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		mc.options.keyShift.setDown(true);
	}

	@Override
	protected void onDisable() {
		mc.options.keyShift.setDown(false);
	}
}
