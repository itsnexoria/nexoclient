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

/**
 * A* over walkable positions: flat steps, diagonals, one-block step-ups, short drops, running jumps over small
 * gaps, and ladders. It never digs or builds, it only finds a way through what is already there.
 * The search only talks to a {@link Terrain}, so it can run on the real world or on a made-up one in tests.
 */
public final class Pathfinder {
	public record Result(List<BlockPos> path, boolean complete) {}

	/** What the search needs to know about the world. */
	public interface Terrain {
		/** Can the body occupy this cell (air, plants, ladders, water if allowed) and is it loaded and not dangerous? */
		boolean passable(BlockPos pos, boolean swim);

		/** Can you stand on top of the block at this position (or swim on it, for water)? */
		boolean floor(BlockPos pos, boolean swim);

		boolean climbable(BlockPos pos);

		boolean water(BlockPos pos);
	}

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

	/** Path over the real world. */
	public static Result find(BlockPos start, BlockPos goal, int maxNodes, boolean allowSwim, int maxDrop) {
		var level = Minecraft.getInstance().level;
		if (level == null) return new Result(new ArrayList<>(), false);
		return find(new LevelTerrain(level), start, goal, maxNodes, allowSwim, maxDrop);
	}

	/**
	 * @param goal      the target block (feet position). Reaching it, or standing next to it, counts as arriving
	 * @param maxNodes  search budget; if it runs out the path to the closest point found is returned (complete = false)
	 */
	public static Result find(Terrain t, BlockPos start, BlockPos goal, int maxNodes, boolean allowSwim, int maxDrop) {
		PriorityQueue<Node> open = new PriorityQueue<>();
		Map<Long, Node> best = new HashMap<>();
		Node first = new Node(start, null, 0, h(start, goal));
		open.add(first);
		best.put(start.asLong(), first);
		Node closest = first;
		double closestH = h(start, goal);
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

			climb(t, cur, goal, open, best, allowSwim);
			for (Direction d : Direction.Plane.HORIZONTAL) expand(t, cur, d.getStepX(), d.getStepZ(), false, goal, open, best, allowSwim, maxDrop);
			for (int dx = -1; dx <= 1; dx += 2) {
				for (int dz = -1; dz <= 1; dz += 2) expand(t, cur, dx, dz, true, goal, open, best, allowSwim, maxDrop);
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

	private static void expand(Terrain t, Node cur, int dx, int dz, boolean diagonal, BlockPos goal, PriorityQueue<Node> open,
		Map<Long, Node> best, boolean swim, int maxDrop) {
		BlockPos p = cur.pos;
		if (diagonal) {
			// a diagonal needs both side blocks free, otherwise you would clip a corner
			if (!clear(t, p.offset(dx, 0, 0), swim) || !clear(t, p.offset(0, 0, dz), swim)) return;
		}
		double step = diagonal ? 1.414 : 1.0;

		// flat
		BlockPos flat = p.offset(dx, 0, dz);
		if (clear(t, flat, swim) && (t.floor(flat.below(), swim) || t.climbable(flat))) {
			push(cur, flat, step + (t.water(flat) ? 2.0 : 0.0), goal, open, best);
			return; // walking on level ground is always the best option, no need to try the others
		}
		// step up one block (needs headroom above where we stand)
		BlockPos up = p.offset(dx, 1, dz);
		if (!diagonal && t.passable(p.above(2), swim) && clear(t, up, swim) && t.floor(up.below(), swim)) {
			push(cur, up, 2.0, goal, open, best);
			return;
		}
		// walk off an edge and drop down
		if (!clear(t, flat, swim)) return;
		for (int drop = 1; drop <= maxDrop; drop++) {
			BlockPos down = p.offset(dx, -drop, dz);
			if (!t.passable(down, swim) || !t.passable(down.above(), swim)) return;
			if (t.floor(down.below(), swim)) {
				push(cur, down, step + 0.5 * drop, goal, open, best);
				return;
			}
		}
		// no floor within reach below: a running jump across a gap of one or two blocks
		if (diagonal || !t.passable(p.above(2), swim)) return;
		for (int gap = 1; gap <= 2; gap++) {
			boolean free = true;
			for (int k = 1; k <= gap + 1; k++) {
				if (!clear(t, p.offset(dx * k, 0, dz * k), swim)) {
					free = false;
					break;
				}
			}
			BlockPos land = p.offset(dx * (gap + 1), 0, dz * (gap + 1));
			if (free && t.floor(land.below(), swim)) {
				push(cur, land, 2.5 + gap, goal, open, best);
				return;
			}
		}
	}

	/** Moves along a ladder or vine: up one block, or down one block. */
	private static void climb(Terrain t, Node cur, BlockPos goal, PriorityQueue<Node> open, Map<Long, Node> best, boolean swim) {
		BlockPos p = cur.pos;
		if (!t.climbable(p)) return;
		BlockPos up = p.above();
		if ((t.passable(up, swim) || t.climbable(up)) && (t.passable(up.above(), swim) || t.climbable(up.above()))) {
			push(cur, up, 2.0, goal, open, best);
		}
		BlockPos down = p.below();
		if (t.passable(down, swim) && (t.climbable(down) || t.floor(down.below(), swim))) {
			push(cur, down, 1.5, goal, open, best);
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
	private static boolean clear(Terrain t, BlockPos feet, boolean swim) {
		return t.passable(feet, swim) && t.passable(feet.above(), swim);
	}
}
