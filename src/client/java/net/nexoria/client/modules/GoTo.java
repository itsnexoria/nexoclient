package net.nexoria.client.modules;

import net.nexoria.client.core.Placer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.Direction;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Commands;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Pathfinder;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.core.Rotations;
import net.nexoria.client.core.SilentRotations;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.gui.Theme;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Walks to coordinates you give with ".goto x y z" (or ".goto x z"). It finds a path over the blocks that are
 * already there and follows it: it doesn't dig or place anything. ".goto stop" cancels.
 */
public class GoTo extends Module implements Renderable {
	private static GoTo instance;
	private static BlockPos target;

	private final BoolSetting sprint = bool("Sprint", true);
	private final BoolSetting swim = bool("Allow Swimming", true);
	private final NumberSetting maxDrop = num("Max Drop (blocks)", 3, 1, 10, 1);
	private final NumberSetting maxNodes = num("Search Budget", 12000, 2000, 60000, 1000);
	private final NumberSetting replan = num("Replan Every (ticks)", 100, 20, 400, 10);
	private final NumberSetting arrive = num("Arrive Distance", 1.5, 0.5, 5.0, 0.5);
	private final BoolSetting humanize = bool("Humanize Turning", true);
	private final BoolSetting silent = bool("Silent Rotations (keep looking around)", false);
	private final NumberSetting turnSpeed = num("Turn Speed", 0.45, 0.1, 1.0, 0.05);
	private final BoolSetting showPath = bool("Show Path", true);
	private final BoolSetting digThrough = bool("Dig Through Blocks When Stuck", false);
	private final BoolSetting bridge = bool("Bridge Gaps When Stuck", false);
	private final BoolSetting pillar = bool("Pillar Up When Stuck", false);
	private final NumberSetting helperTime = num("Stuck Helper Time (ticks)", 400, 40, 2000, 20);
	private final BoolSetting helperTool = bool("Stuck Helper Picks Tool", true);

	private List<BlockPos> path = new ArrayList<>();
	private boolean complete;
	private int idx;
	private int timer;
	private int stuck;
	private Vec3 lastPos = Vec3.ZERO;
	private int stuckCheck;
	private int helperBudget;
	private BlockPos mining;
	private final double[] a = new double[3];
	private final double[] b = new double[3];

	public GoTo() {
		super("GoTo", "Walks to coordinates. Use .goto <x> <y> <z>, .goto <x> <z> or .goto stop.", Category.MOVEMENT);
		instance = this;
	}

	/** ".goto ..." */
	public static void command(String[] args) {
		if (args.length >= 2 && (args[1].equalsIgnoreCase("stop") || args[1].equalsIgnoreCase("cancel"))) {
			target = null;
			if (instance != null && instance.isEnabled()) instance.setEnabled(false);
			Commands.say("GoTo cancelled.");
			return;
		}
		var mc = net.minecraft.client.Minecraft.getInstance();
		if (mc.player == null || (args.length != 3 && args.length != 4)) {
			Commands.say("Usage: .goto <x> <y> <z>   or   .goto <x> <z>   or   .goto stop");
			return;
		}
		try {
			int x = (int) Math.floor(Double.parseDouble(args[1]));
			int y = args.length == 4 ? (int) Math.floor(Double.parseDouble(args[2])) : mc.player.blockPosition().getY();
			int z = (int) Math.floor(Double.parseDouble(args[args.length - 1]));
			target = new BlockPos(x, y, z);
		} catch (NumberFormatException e) {
			Commands.say("\u00a7cThose aren't numbers. Example: .goto 100 64 -250");
			return;
		}
		Commands.say("Going to " + target.getX() + " " + target.getY() + " " + target.getZ() + ".  .goto stop to cancel.");
		if (instance != null) {
			instance.setEnabled(false);
			instance.setEnabled(true);
		}
	}

	@Override
	protected void onEnable() {
		path = new ArrayList<>();
		idx = 0;
		timer = 0;
		stuck = 0;
		stuckCheck = 0;
		helperBudget = helperTime.getInt();
		stopMining();
		if (mc.player != null) lastPos = mc.player.position();
		if (target == null) Commands.say("GoTo has no target. Use .goto <x> <y> <z>");
	}

	@Override
	public boolean isMining() {
		return mining != null;
	}

	@Override
	public void stopActions() {
		stopMining();
	}

	/** Tells the server we gave up on the block, so no half-broken state is left behind. */
	private void stopMining() {
		if (mining != null && mc.gameMode != null) mc.gameMode.stopDestroyBlock();
		mining = null;
	}

	@Override
	public boolean pausesInScreens() {
		return true;
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (target == null) {
			setEnabled(false);
			return;
		}

		double dx = target.getX() + 0.5 - p.getX();
		double dz = target.getZ() + 0.5 - p.getZ();
		if (Math.sqrt(dx * dx + dz * dz) <= arrive.get() && Math.abs(target.getY() - p.getY()) <= 2.5) {
			Commands.say("Arrived.");
			target = null;
			setEnabled(false);
			return;
		}

		if (++stuckCheck >= 20) {
			stuckCheck = 0;
			if (p.position().distanceToSqr(lastPos) < 0.04) stuck++;
			else stuck = 0;
			lastPos = p.position();
		}
		boolean helper = digThrough.get() || bridge.get() || pillar.get();
		if (path.isEmpty() || idx >= path.size() || timer-- <= 0 || stuck >= 3) {
			Pathfinder.Result r = Pathfinder.find(p.blockPosition(), target, maxNodes.getInt(), swim.get(), maxDrop.getInt());
			path = r.path();
			complete = r.complete();
			idx = 0;
			timer = replan.getInt();
			if (complete) helperBudget = helperTime.getInt(); // a real route exists again, so the helper's time starts over
			if (stuck >= 3) stuck = helper ? 2 : 0;
			if (path.isEmpty() && !helper) {
				Commands.say("\u00a7cNo path found (blocked, or the area isn't loaded). Stopping.  Tip: turn on the dig/bridge options.");
				target = null;
				setEnabled(false);
				return;
			}
		}

		// at the end of a partial route (or physically stuck) the helper digs, bridges or pillars the rest of the way
		boolean pathDone = path.isEmpty() || idx >= path.size();
		if (helper && ((!complete && pathDone) || stuck >= 2)) {
			if (helperBudget-- <= 0) {
				Commands.say("\u00a7cGoTo gave up: the stuck helper ran out of time.");
				target = null;
				setEnabled(false);
				return;
			}
			if (runHelper(p)) return;
		}
		stopMining();
		if (pathDone) {
			timer = 0; // route finished but we're not there yet: plan again next tick
			release();
			return;
		}

		// move on to the next node once we're standing on this one
		while (idx < path.size() - 1 && nodeReached(p, path.get(idx))) idx++;
		BlockPos next = path.get(Math.min(idx, path.size() - 1));
		BlockPos from = idx > 0 ? path.get(idx - 1) : p.blockPosition();
		Vec3 c = Vec3.atBottomCenterOf(next);

		Vec3 aim = new Vec3(c.x, p.getEyeY(), c.z);
		float f = turnSpeed.getFloat();
		if (silent.get()) {
			if (f >= 0.99f) SilentRotations.face(p, aim);
			else SilentRotations.smoothHuman(p, aim, f, 0f, humanize.get() ? 0.5f : 0f, humanize.get());
		} else if (f >= 0.99f) {
			Rotations.face(p, aim);
		} else {
			Rotations.smoothHuman(p, aim, f, 0f, humanize.get() ? 0.5f : 0f, humanize.get());
		}

		double hx = next.getX() - from.getX();
		double hz = next.getZ() - from.getZ();
		boolean gapJump = Math.sqrt(hx * hx + hz * hz) >= 2.0 && next.getY() <= from.getY(); // two blocks or more in one move = a running jump
		boolean climbing = p.onClimbable();
		boolean goingUp = next.getY() > p.blockPosition().getY();
		boolean goingDown = next.getY() < p.blockPosition().getY();

		press(mc.options.keyUp, !(climbing && goingDown)); // sliding down a ladder needs no keys
		press(mc.options.keySprint, sprint.get() || gapJump);
		press(mc.options.keyShift, p.isInWater() && goingDown);
		boolean jump;
		if (climbing) jump = goingUp;
		else if (p.isInWater()) jump = swim.get() && !goingDown;
		else jump = (goingUp || gapJump || p.horizontalCollision) && p.onGround();
		press(mc.options.keyJump, jump);
	}

	/**
	 * Stuck helper: face the goal and clear or build the way. Returns true if it handled this tick.
	 * Digs through blocks in the way, bridges a missing floor, and pillars up when the goal is above.
	 */
	private boolean runHelper(LocalPlayer p) {
		Vec3 goal = Vec3.atBottomCenterOf(target);
		double dx = goal.x - p.getX();
		double dz = goal.z - p.getZ();
		Direction dir = Direction.getApproximateNearest(dx, 0.0, dz);
		Rotations.face(p, new Vec3(p.getX() + dir.getStepX() * 2.0, p.getEyeY(), p.getZ() + dir.getStepZ() * 2.0));
		BlockPos feet = p.blockPosition();
		BlockPos ahead = feet.relative(dir);

		if (pillar.get() && target.getY() > feet.getY() + 1 && Math.abs(dx) + Math.abs(dz) < 4) {
			press(mc.options.keyUp, false);
			press(mc.options.keyJump, p.onGround());
			BlockPos below = feet.below();
			if (!p.onGround() && mc.level.getBlockState(below).canBeReplaced()) {
				int slot = Placer.findHotbar(s -> s.getItem() instanceof BlockItem);
				if (slot != -1) Placer.place(below, slot);
			}
			return true;
		}

		if (digThrough.get()) {
			for (BlockPos cell : new BlockPos[] {ahead, ahead.above()}) {
				BlockState st = mc.level.getBlockState(cell);
				if (st.isAir() || st.getCollisionShape(mc.level, cell).isEmpty()) continue;
				if (!st.getFluidState().isEmpty() || st.getDestroySpeed(mc.level, cell) < 0) continue;
				press(mc.options.keyUp, false);
				if (helperTool.get()) pickTool(p, st);
				if (!cell.equals(mining)) {
					mc.gameMode.startDestroyBlock(cell, Direction.UP);
					mining = cell;
				} else {
					mc.gameMode.continueDestroyBlock(cell, Direction.UP);
				}
				p.swing(InteractionHand.MAIN_HAND);
				return true;
			}
		}

		if (bridge.get()) {
			BlockPos floor = ahead.below();
			if (mc.level.getBlockState(floor).canBeReplaced() && mc.level.getBlockState(ahead).getCollisionShape(mc.level, ahead).isEmpty()) {
				int slot = Placer.findHotbar(s -> s.getItem() instanceof BlockItem);
				if (slot != -1) {
					press(mc.options.keyUp, false);
					Placer.place(floor, slot);
					return true;
				}
			}
		}

		// the way is clear: just walk
		press(mc.options.keyUp, true);
		press(mc.options.keySprint, sprint.get());
		press(mc.options.keyJump, p.horizontalCollision && p.onGround());
		return true;
	}

	private void pickTool(LocalPlayer p, BlockState state) {
		int bestSlot = p.getInventory().getSelectedSlot();
		float bestSpeed = p.getInventory().getItem(bestSlot).getDestroySpeed(state);
		for (int i = 0; i < 9; i++) {
			float speed = p.getInventory().getItem(i).getDestroySpeed(state);
			if (speed > bestSpeed) {
				bestSpeed = speed;
				bestSlot = i;
			}
		}
		if (bestSlot != p.getInventory().getSelectedSlot()) p.getInventory().setSelectedSlot(bestSlot);
	}

	private boolean nodeReached(LocalPlayer p, BlockPos n) {
		double dx = n.getX() + 0.5 - p.getX();
		double dz = n.getZ() + 0.5 - p.getZ();
		return dx * dx + dz * dz < 0.3 * 0.3 && Math.abs(n.getY() - p.getY()) < 1.2;
	}

	private void release() {
		press(mc.options.keyUp, false);
		press(mc.options.keySprint, false);
		press(mc.options.keyJump, false);
		press(mc.options.keyShift, false);
	}

	@Override
	protected void onDisable() {
		release();
		path = new ArrayList<>();
	}

	@Override
	public void onWorldLeave() {
		release();
		path = new ArrayList<>();
		target = null;
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		if (!showPath.get() || path.isEmpty()) return;
		int color = complete ? Theme.accent() : 0xFFFFC233; // yellow = only part of the way is planned so far
		Vec3 prev = mc.player.position().add(0, 0.1, 0);
		int end = Math.min(path.size(), idx + 60);
		for (int i = idx; i < end; i++) {
			Vec3 c = Vec3.atBottomCenterOf(path.get(i)).add(0, 0.1, 0);
			if (Projector.project(prev.x, prev.y, prev.z, a) && Projector.project(c.x, c.y, c.z, b)) {
				Draw.line(g, (float) a[0], (float) a[1], (float) b[0], (float) b[1], color, 2);
			}
			prev = c;
		}
	}
}
