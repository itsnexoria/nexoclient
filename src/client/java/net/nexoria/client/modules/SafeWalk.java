package net.nexoria.client.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

public class SafeWalk extends Module {
	public SafeWalk() {
		super("SafeWalk", "You can't walk off the edge of blocks (hold Shift to override).", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		stopAtEdge(mc.player);
	}

	/** Zeroes horizontal movement that would take you off a ledge. Also used by Scaffold. */
	public static void stopAtEdge(LocalPlayer p) {
		if (!p.onGround() || p.isShiftKeyDown()) return;
		Vec3 v = p.getDeltaMovement();
		double lookAhead = 3.0;
		double x = v.x;
		double z = v.z;
		if (airBelow(p.getX() + v.x * lookAhead, p.getY(), p.getZ())) x = 0;
		if (airBelow(p.getX(), p.getY(), p.getZ() + v.z * lookAhead)) z = 0;
		if (x != v.x || z != v.z) p.setDeltaMovement(x, v.y, z);
	}

	private static boolean airBelow(double x, double y, double z) {
		return Minecraft.getInstance().level.getBlockState(BlockPos.containing(x, y - 1.0, z)).isAir();
	}
}
