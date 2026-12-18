package net.nexoria.client.modules;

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
	private final NumberSetting turnSpeed = num("Turn Speed", 0.45, 0.1, 1.0, 0.05);
	private final BoolSetting showPath = bool("Show Path", true);

	private List<BlockPos> path = new ArrayList<>();
	private boolean complete;
	private int idx;
	private int timer;
	private int stuck;
	private Vec3 lastPos = Vec3.ZERO;
	private int stuckCheck;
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
		if (mc.player != null) lastPos = mc.player.position();
		if (target == null) Commands.say("GoTo has no target. Use .goto <x> <y> <z>");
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
		if (path.isEmpty() || idx >= path.size() || timer-- <= 0 || stuck >= 3) {
			Pathfinder.Result r = Pathfinder.find(p.blockPosition(), target, maxNodes.getInt(), swim.get(), maxDrop.getInt());
			path = r.path();
			complete = r.complete();
			idx = 0;
			timer = replan.getInt();
			stuck = 0;
			if (path.isEmpty()) {
				Commands.say("\u00a7cNo path found (blocked, or the area isn't loaded). Stopping.");
				target = null;
				setEnabled(false);
				return;
			}
		}

		// move on to the next node once we're standing on this one
		while (idx < path.size() - 1 && nodeReached(p, path.get(idx))) idx++;
		BlockPos next = path.get(Math.min(idx, path.size() - 1));
		Vec3 c = Vec3.atBottomCenterOf(next);

		Vec3 aim = new Vec3(c.x, p.getEyeY(), c.z);
		float f = turnSpeed.getFloat();
		if (f >= 0.99f) Rotations.face(p, aim);
		else Rotations.smoothHuman(p, aim, f, 0f, humanize.get() ? 0.5f : 0f, humanize.get());

		mc.options.keyUp.setDown(true);
		mc.options.keySprint.setDown(sprint.get());
		boolean needsJump = next.getY() > p.blockPosition().getY() || (p.horizontalCollision && p.onGround());
		mc.options.keyJump.setDown(needsJump || (p.isInWater() && swim.get()));
	}

	private boolean nodeReached(LocalPlayer p, BlockPos n) {
		double dx = n.getX() + 0.5 - p.getX();
		double dz = n.getZ() + 0.5 - p.getZ();
		return dx * dx + dz * dz < 0.3 * 0.3 && Math.abs(n.getY() - p.getY()) < 1.2;
	}

	private void release() {
		mc.options.keyUp.setDown(false);
		mc.options.keySprint.setDown(false);
		mc.options.keyJump.setDown(false);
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
