package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

public class AutoSprint extends Module {
	public AutoSprint() {
		super("AutoSprint", "Always sprint while moving forward.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.options.keyUp.isDown() && !p.horizontalCollision && !p.isShiftKeyDown() && !p.isUsingItem()) {
			p.setSprinting(true);
		}
	}
}
