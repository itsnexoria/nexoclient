package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class Nuker extends Module {
	private final NumberSetting range = num("Range", 4.0, 1.0, 4.5, 0.5);
	private BlockPos current;

	public Nuker() {
		super("Nuker", "Breaks the closest block around you.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null) return;

		Vec3 eye = p.getEyePosition();
		double r = range.get();
		int ri = (int) Math.ceil(r);
		BlockPos origin = p.blockPosition();

		BlockPos best = null;
		double bestDist = Double.MAX_VALUE;
		for (int x = -ri; x <= ri; x++) {
			for (int y = -ri; y <= ri; y++) {
				for (int z = -ri; z <= ri; z++) {
					BlockPos pos = origin.offset(x, y, z);
					double d = Vec3.atCenterOf(pos).distanceToSqr(eye);
					if (d > r * r || d >= bestDist) continue;
					BlockState state = mc.level.getBlockState(pos);
					if (state.isAir() || !state.getFluidState().isEmpty()) continue;
					if (state.getDestroySpeed(mc.level, pos) < 0) continue; // unbreakable
					bestDist = d;
					best = pos;
				}
			}
		}

		if (best == null) {
			current = null;
			return;
		}

		if (!best.equals(current)) {
			mc.gameMode.startDestroyBlock(best, Direction.UP);
			current = best;
		} else {
			mc.gameMode.continueDestroyBlock(best, Direction.UP);
		}
		p.swing(InteractionHand.MAIN_HAND);
	}

	@Override
	protected void onDisable() {
		current = null;
	}
}
