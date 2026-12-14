package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

public class AutoWalk extends Module {
	public AutoWalk() {
		super("AutoWalk", "Holds the forward key for you.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		mc.options.keyUp.setDown(true);
	}

	@Override
	protected void onDisable() {
		mc.options.keyUp.setDown(false);
	}
}
