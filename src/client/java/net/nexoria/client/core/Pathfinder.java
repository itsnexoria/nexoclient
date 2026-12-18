package net.nexoria.client.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A* over walkable positions: flat steps, diagonals, one-block step-ups and short drops.
 * It never digs or builds, it only finds a way through what is already there.
 */
public final class Pathfinder {
	public record Result(List<BlockPos> path, boolean complete) {}

	private static final class Node implements Comparable<Node> {
		final BlockPos pos;
		final Node parent;
		final double g;
		final double f;

		Node(BlockPos pos, Node parent, double g, double h) {
			this.pos = pos;
			this.parent = parent;
			this.g = g;
			this.f = g + h;
		}

		@Override
		public int compareTo(Node o) {
			return Double.compare(f, o.f);
		}
	}

	private Pathfinder() {}

	/**
	 * @param goal      the target block (feet position). Reaching it, or standing next to it, counts as arriving
	 * @param maxNodes  search budget; if it runs out the path to the closest point found is returned (complete = false)
	 */
	public static Result find(BlockPos start, BlockPos goal, int maxNodes, boolean allowSwim, int maxDrop) {
		Level level = Minecraft.getInstance().level;
		if (level == null) return new Result(new ArrayList<>(), false);

		PriorityQueue<Node> open = new PriorityQueue<>();
		Map<Long, Node> best = new HashMap<>();
		Node first = new Node(start, null, 0, h(start, goal));
		open.add(first);
		best.put(start.asLong(), first);
		Node closest = first;
		double closestH = first.f;
		int expanded = 0;

		while (!open.isEmpty() && expanded < maxNodes) {
			Node cur = open.poll();
			if (cur.g > best.get(cur.pos.asLong()).g + 1e-9) continue; // outdated entry
			expanded++;

			if (arrived(cur.pos, goal)) return new Result(build(cur), true);
			double ch = h(cur.pos, goal);
			if (ch < closestH) {
				closestH = ch;
				closest = cur;
			}

			for (Direction d : Direction.Plane.HORIZONTAL) expand(level, cur, d.getStepX(), d.getStepZ(), false, goal, open, best, allowSwim, maxDrop);
			for (int dx = -1; dx <= 1; dx += 2) {
				for (int dz = -1; dz <= 1; dz += 2) expand(level, cur, dx, dz, true, goal, open, best, allowSwim, maxDrop);
			}
		}
		return new Result(build(closest), false);
	}

	private static boolean arrived(BlockPos p, BlockPos goal) {
		int dx = p.getX() - goal.getX();
		int dz = p.getZ() - goal.getZ();
		return dx * dx + dz * dz <= 1 && Math.abs(p.getY() - goal.getY()) <= 1;
	}

	private static double h(BlockPos a, BlockPos b) {
		double dx = a.getX() - b.getX();
		double dz = a.getZ() - b.getZ();
		return Math.sqrt(dx * dx + dz * dz) + Math.abs(a.getY() - b.getY()) * 0.5;
	}

	private static void expand(Level level, Node cur, int dx, int dz, boolean diagonal, BlockPos goal, PriorityQueue<Node> open,
		Map<Long, Node> best, boolean swim, int maxDrop) {
		BlockPos p = cur.pos;
		if (diagonal) {
			// a diagonal needs both side blocks free, otherwise you would clip a corner
			if (!clear(level, p.offset(dx, 0, 0), swim) || !clear(level, p.offset(0, 0, dz), swim)) return;
		}
		double step = diagonal ? 1.414 : 1.0;

		// flat
		BlockPos flat = p.offset(dx, 0, dz);
		if (clear(level, flat, swim) && floor(level, flat.below(), swim)) {
			push(cur, flat, step + (inWater(level, flat) ? 2.0 : 0.0), goal, open, best);
			return; // walking on level ground is always the best option, no need to try the others
		}
		// step up one block (needs headroom above where we stand)
		BlockPos up = p.offset(dx, 1, dz);
		if (!diagonal && passable(level, p.above(2), swim) && clear(level, up, swim) && floor(level, up.below(), swim)) {
			push(cur, up, 2.0, goal, open, best);
			return;
		}
		// walk off an edge and drop down
		if (!clear(level, flat, swim)) return;
		for (int drop = 1; drop <= maxDrop; drop++) {
			BlockPos down = p.offset(dx, -drop, dz);
			if (!passable(level, down, swim) || !passable(level, down.above(), swim)) return;
			if (floor(level, down.below(), swim)) {
				push(cur, down, step + 0.5 * drop, goal, open, best);
				return;
			}
		}
	}

	private static void push(Node cur, BlockPos to, double cost, BlockPos goal, PriorityQueue<Node> open, Map<Long, Node> best) {
		double g = cur.g + cost;
		Node old = best.get(to.asLong());
		if (old != null && old.g <= g) return;
		Node n = new Node(to, cur, g, h(to, goal));
		best.put(to.asLong(), n);
		open.add(n);
	}

	private static List<BlockPos> build(Node end) {
		List<BlockPos> out = new ArrayList<>();
		for (Node n = end; n != null && n.parent != null; n = n.parent) out.add(n.pos);
		Collections.reverse(out);
		return out;
	}

	/** Feet and head space are both free. */
	private static boolean clear(Level level, BlockPos feet, boolean swim) {
		return passable(level, feet, swim) && passable(level, feet.above(), swim);
	}

	private static boolean passable(Level level, BlockPos pos, boolean swim) {
		if (!level.hasChunkAt(pos)) return false;
		BlockState s = level.getBlockState(pos);
		if (s.is(Blocks.LAVA) || s.is(Blocks.FIRE) || s.is(Blocks.SOUL_FIRE) || s.is(Blocks.CACTUS) || s.is(Blocks.SWEET_BERRY_BUSH)
			|| s.is(Blocks.WITHER_ROSE) || s.is(Blocks.COBWEB) || s.is(Blocks.MAGMA_BLOCK) || s.is(Blocks.POWDER_SNOW)) return false;
		if (!s.getFluidState().isEmpty() && !(swim && s.getFluidState().is(FluidTags.WATER))) return false;
		return s.getCollisionShape(level, pos).isEmpty();
	}

	/** Something solid (or water you may swim in) to stand on. */
	private static boolean floor(Level level, BlockPos below, boolean swim) {
		if (!level.hasChunkAt(below)) return false;
		BlockState s = level.getBlockState(below);
		if (s.is(Blocks.MAGMA_BLOCK) || s.is(Blocks.CACTUS) || s.is(Blocks.CAMPFIRE) || s.is(Blocks.SOUL_CAMPFIRE) || s.is(Blocks.LAVA)) return false;
		if (swim && s.getFluidState().is(FluidTags.WATER)) return true;
		return s.isFaceSturdy(level, below, Direction.UP);
	}

	private static boolean inWater(Level level, BlockPos pos) {
		return level.getBlockState(pos).getFluidState().is(FluidTags.WATER);
	}
}
