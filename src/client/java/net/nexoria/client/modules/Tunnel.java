package net.nexoria.client.modules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Commands;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Rotations;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Digs a straight tunnel in the direction you face, and can walk forward through it. */
public class Tunnel extends Module {
	private final NumberSetting width = num("Width", 1, 1, 5, 2);
	private final NumberSetting height = num("Height", 2, 2, 4, 1);
	private final NumberSetting reach = num("Dig Reach", 3, 1, 4, 1);
	private final BoolSetting walk = bool("Walk Forward", true);
	private final BoolSetting lockYaw = bool("Lock To Straight Line", true);
	private final BoolSetting rotate = bool("Rotate To Blocks", false);
	private final BoolSetting silent = bool("Silent Rotations", false);
	private final BoolSetting stopFluids = bool("Stop At Lava/Water", true);
	private final BoolSetting stopDrops = bool("Stop At Drops", true);
	private final BoolSetting stopHurt = bool("Stop When Hurt", true);
	private BlockPos current;

	public Tunnel() {
		super("Tunnel", "Digs a straight tunnel the way you face. Stops at lava, water and drops.", Category.PLAYER);
	}

	@Override
	public boolean isMining() {
		return current != null;
	}

	@Override
	public void stopActions() {
		stopMining();
	}

	/** Tells the server we gave up on the block, so no half-broken state is left behind. */
	private void stopMining() {
		if (current != null && mc.gameMode != null) mc.gameMode.stopDestroyBlock();
		current = null;
	}

	@Override
	public boolean pausesInScreens() {
		return true;
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null) return;
		if (stopHurt.get() && p.hurtTime > 0) {
			halt("hurt");
			return;
		}

		Direction dir = p.getDirection();
		if (lockYaw.get()) p.setYRot(dir.toYRot());
		Direction side = dir.getCounterClockWise();
		BlockPos base = p.blockPosition();
		int half = width.getInt() / 2;

		List<BlockPos> targets = new ArrayList<>();
		for (int d = 1; d <= reach.getInt(); d++) {
			for (int w = -half; w <= half; w++) {
				for (int h = 0; h < height.getInt(); h++) {
					BlockPos pos = base.relative(dir, d).relative(side, w).above(h);
					BlockState st = mc.level.getBlockState(pos);
					if (stopFluids.get() && !st.getFluidState().isEmpty()) {
						halt("liquid ahead");
						return;
					}
					if (st.isAir()) continue;
					if (st.getDestroySpeed(mc.level, pos) < 0) {
						halt("unbreakable block");
						return;
					}
					targets.add(pos);
				}
			}
		}

		if (!targets.isEmpty()) {
			press(mc.options.keyUp, false);
			// nearest slice first, then lowest: clears the floor row before the roof
			targets.sort(Comparator.comparingDouble((BlockPos b) -> b.distSqr(base)).thenComparingInt((BlockPos b) -> b.getY()));
			BlockPos best = targets.get(0);
			if (rotate.get()) {
				if (silent.get()) SilentRotations.face(p, Vec3.atCenterOf(best));
				else Rotations.face(p, Vec3.atCenterOf(best));
			}
			if (!best.equals(current)) {
				mc.gameMode.startDestroyBlock(best, Direction.UP);
				current = best;
			} else {
				mc.gameMode.continueDestroyBlock(best, Direction.UP);
			}
			p.swing(InteractionHand.MAIN_HAND);
			return;
		}

		stopMining();
		if (!walk.get()) return;
		if (stopDrops.get() && SafeWalk.airBelow(p.getX() + dir.getStepX() * 1.5, p.getY(), p.getZ() + dir.getStepZ() * 1.5, 2)) {
			halt("drop ahead");
			return;
		}
		press(mc.options.keyUp, true);
	}

	private void halt(String why) {
		press(mc.options.keyUp, false);
		stopMining();
		Commands.say("Tunnel stopped: " + why);
		setEnabled(false);
	}

	@Override
	protected void onDisable() {
		press(mc.options.keyUp, false);
		stopMining();
	}

	@Override
	public void onWorldLeave() {
		stopMining();
	}
}
