package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

public class Parkour extends Module {
	public Parkour() {
		super("Parkour", "Automatically jumps when you reach the edge of a block.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (!p.onGround() || p.isShiftKeyDown()) return;
		Vec3 v = p.getDeltaMovement();
		if (v.x * v.x + v.z * v.z < 0.0004) return; // not really moving

		BlockPos ahead = BlockPos.containing(p.getX() + v.x * 3.0, p.getY() - 1.0, p.getZ() + v.z * 3.0);
		if (mc.level.getBlockState(ahead).isAir()) {
			p.setDeltaMovement(v.x, 0.42, v.z);
		}
	}
}
