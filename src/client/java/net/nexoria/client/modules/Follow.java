package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Commands;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Rotations;
import net.nexoria.client.core.SilentRotations;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Walks after a player you pick with ".follow <name>". */
public class Follow extends Module {
	private static String target = "";

	private final NumberSetting stopDistance = num("Stop Distance", 2.5, 1.0, 10.0, 0.5);
	private final NumberSetting maxDistance = num("Give Up Beyond", 64, 10, 256, 8);
	private final BoolSetting sprint = bool("Sprint", true);
	private final BoolSetting jump = bool("Jump When Blocked", true);
	private final NumberSetting turnSpeed = num("Turn Speed", 0.5, 0.1, 1.0, 0.05);
	private final BoolSetting humanize = bool("Humanize Turning", true);
	private final BoolSetting silent = bool("Silent Rotations (keep looking around)", false);

	public Follow() {
		super("Follow", "Follows a player. Set who with .follow <name>.", Category.MOVEMENT);
	}

	/** ".follow <name>" or ".follow off". */
	public static void command(String[] a) {
		if (a.length < 2) {
			Commands.say("Usage: .follow <player>  or  .follow off   (current: " + (target.isEmpty() ? "nobody" : target) + ")");
			return;
		}
		if (a[1].equalsIgnoreCase("off") || a[1].equalsIgnoreCase("stop")) {
			target = "";
			Commands.say("Stopped following.");
			return;
		}
		target = a[1];
		Commands.say("Following " + target + ". Turn the Follow module on.");
	}

	private Player find() {
		if (target.isEmpty()) return null;
		for (Player p : mc.level.players()) {
			if (p != mc.player && p.getName().getString().equalsIgnoreCase(target)) return p;
		}
		return null;
	}

	@Override
	public boolean pausesInScreens() {
		return true;
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		Player t = find();
		if (t == null || !t.isAlive() || p.distanceTo(t) > maxDistance.get()) {
			release();
			return;
		}

		Vec3 aim = new Vec3(t.getX(), p.getEyeY(), t.getZ());
		float f = turnSpeed.getFloat();
		if (silent.get()) {
			if (f >= 0.99f) SilentRotations.face(p, aim);
			else SilentRotations.smoothHuman(p, aim, f, 0f, humanize.get() ? 0.6f : 0f, humanize.get());
		} else if (f >= 0.99f) {
			Rotations.face(p, aim);
		} else {
			Rotations.smoothHuman(p, aim, f, 0f, humanize.get() ? 0.6f : 0f, humanize.get());
		}

		boolean far = p.distanceTo(t) > stopDistance.get();
		press(mc.options.keyUp, far);
		press(mc.options.keySprint, far && sprint.get());
		if (far && jump.get() && p.horizontalCollision && p.onGround()) {
			Vec3 v = p.getDeltaMovement();
			p.setDeltaMovement(v.x, 0.42, v.z);
		}
		if (far && humanize.get() && p.onGround() && Humanize.chance(0.3) && !p.horizontalCollision) {
			// every now and then hop while running, like a person would
			Vec3 v = p.getDeltaMovement();
			p.setDeltaMovement(v.x, 0.42, v.z);
		}
	}

	private void release() {
		press(mc.options.keyUp, false);
		press(mc.options.keySprint, false);
	}

	@Override
	protected void onDisable() {
		release();
	}

	@Override
	public void onWorldLeave() {
		release();
	}
}
