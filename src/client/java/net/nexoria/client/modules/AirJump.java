package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

public class AirJump extends Module {
	private boolean jumpWas;

	public AirJump() {
		super("AirJump", "Jump again while in the air.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		boolean down = mc.options.keyJump.isDown();
		if (down && !jumpWas && !p.onGround() && !p.isInWater() && !p.isInLava() && !p.onClimbable() && !p.getAbilities().flying) {
			Vec3 v = p.getDeltaMovement();
			p.setDeltaMovement(v.x, 0.42, v.z);
		}
		jumpWas = down;
	}
}
