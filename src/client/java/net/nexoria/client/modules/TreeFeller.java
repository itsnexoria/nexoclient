package net.nexoria.client.modules;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Rotations;
import net.nexoria.client.core.SilentRotations;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Start breaking one log and the whole connected tree is cut down, top first. */
public class TreeFeller extends Module {
	private final NumberSetting range = num("Reach", 4.5, 2.0, 6.0, 0.5);
	private final NumberSetting maxLogs = num("Max Logs", 150, 10, 500, 10);
	private final BoolSetting topDown = bool("Top Down", true);
	private final BoolSetting rotate = bool("Rotate", false);
	private final BoolSetting silent = bool("Silent Rotations", false);
	private final BoolSetting keepStump = bool("Keep Bottom Log", false);

	private final List<BlockPos> logs = new ArrayList<>();
	private BlockPos start;
	private BlockPos current;

	public TreeFeller() {
		super("TreeFeller", "Hold attack on a log to chop the entire tree it belongs to.", Category.PLAYER);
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
		if (mc.gameMode == null || mc.screen != null || !mc.options.keyAttack.isDown()) {
			stopMining();
			if (!mc.options.keyAttack.isDown()) {
				logs.clear();
				start = null;
			}
			return;
		}

		if (logs.isEmpty()) {
			if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
			BlockPos hitPos = hit.getBlockPos();
			if (!mc.level.getBlockState(hitPos).is(BlockTags.LOGS)) return;
			if (start == null || !start.equals(hitPos)) {
				start = hitPos;
				collect(hitPos);
			}
			if (logs.isEmpty()) return;
		}

		Vec3 eye = p.getEyePosition();
		double r = range.get();
		logs.removeIf(pos -> !mc.level.getBlockState(pos).is(BlockTags.LOGS)); // already gone

		BlockPos best = null;
		Comparator<BlockPos> cmp = topDown.get()
			? Comparator.comparingInt((BlockPos b) -> -b.getY()).thenComparingDouble(b -> Vec3.atCenterOf(b).distanceToSqr(eye))
			: Comparator.comparingDouble(b -> Vec3.atCenterOf(b).distanceToSqr(eye));
		List<BlockPos> inReach = new ArrayList<>();
		for (BlockPos pos : logs) {
			if (Vec3.atCenterOf(pos).distanceToSqr(eye) <= r * r) inReach.add(pos);
		}
		inReach.sort(cmp);
		if (!inReach.isEmpty()) best = inReach.get(0);
		if (best == null) return;
		if (keepStump.get() && best.equals(start) && logs.size() == 1) return;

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
	}

	/** Flood fill through touching logs (including diagonals, which trees use for branches). */
	private void collect(BlockPos from) {
		logs.clear();
		Set<BlockPos> seen = new HashSet<>();
		Deque<BlockPos> queue = new ArrayDeque<>();
		queue.add(from);
		seen.add(from);
		while (!queue.isEmpty() && logs.size() < maxLogs.getInt()) {
			BlockPos cur = queue.poll();
			logs.add(cur);
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = -1; dy <= 1; dy++) {
					for (int dz = -1; dz <= 1; dz++) {
						if (dx == 0 && dy == 0 && dz == 0) continue;
						BlockPos n = cur.offset(dx, dy, dz);
						if (Math.abs(n.getX() - from.getX()) > 8 || Math.abs(n.getZ() - from.getZ()) > 8 || n.getY() < from.getY() - 1) continue;
						if (seen.add(n) && mc.level.getBlockState(n).is(BlockTags.LOGS)) queue.add(n);
					}
				}
			}
		}
	}

	@Override
	protected void onDisable() {
		logs.clear();
		start = null;
		stopMining();
	}

	@Override
	public void onWorldLeave() {
		logs.clear();
		start = null;
		stopMining();
	}
}
