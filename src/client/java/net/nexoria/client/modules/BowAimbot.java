package net.nexoria.client.modules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.AntiBot;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Rotations;
import net.nexoria.client.core.SilentRotations;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class BowAimbot extends Module {
	private final NumberSetting range = num("Range", 50, 10, 200, 5);
	private final BoolSetting silent = bool("Silent Rotations", false);
	private final BoolSetting predict = bool("Predict Movement", true);
	private final NumberSetting predictScale = num("Prediction Scale", 1.0, 0.5, 2.0, 0.1);
	private final ModeSetting aimAt = mode("Aim At", "Center", "Center", "Head", "Feet");
	private final ModeSetting priority = mode("Priority", "Distance", "Distance", "Angle", "Health");
	private final NumberSetting smooth = num("Smoothness", 1.0, 0.05, 1.0, 0.05);
	private final NumberSetting maxTurn = num("Max Turn (deg/tick)", 0, 0, 180, 5);
	private final NumberSetting wobble = num("Aim Wobble (deg)", 0, 0, 5, 0.1);
	private final BoolSetting gcd = bool("Mouse GCD Snap", false);
	private final NumberSetting minCharge = num("Min Charge %", 15, 0, 100, 5);
	private final BoolSetting crossbow = bool("Crossbow", true);
	private final BoolSetting walls = bool("Through Walls", false);
	private final NumberSetting fov = num("FOV", 360, 10, 360, 5);
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);
	private final BoolSetting animals = bool("Animals", false);
	private final BoolSetting teams = bool("Ignore Teammates", true);

	public BowAimbot() {
		super("BowAimbot", "Aims your bow or crossbow at the best target (drop + lead).", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		ItemStack held = p.getMainHandItem();
		boolean bow = p.isUsingItem() && p.getUseItem().is(Items.BOW);
		boolean xbow = crossbow.get() && held.is(Items.CROSSBOW) && CrossbowItem.isCharged(held);
		if (!bow && !xbow) return;

		double speed;
		if (xbow) {
			speed = 3.15;
		} else {
			float t = p.getTicksUsingItem() / 20f;
			float power = Math.min(1f, (t * t + t * 2f) / 3f);
			if (power * 100f < minCharge.get()) return;
			speed = power * 3.0;
		}

		Vec3 eye = p.getEyePosition();
		Vec3 look = p.getLookAngle();
		double r = range.get();
		List<Entity> list = mc.level.getEntities((Entity) null, p.getBoundingBox().inflate(r), e -> valid(e));
		List<Entity> cands = new ArrayList<>();
		for (Entity e : list) {
			if (e.distanceToSqr(p) > r * r) continue;
			if (!walls.get() && !p.hasLineOfSight(e)) continue;
			if (fov.get() < 360 && angle(look, eye, e) > fov.get() / 2.0) continue;
			cands.add(e);
		}
		if (cands.isEmpty()) return;

		Comparator<Entity> cmp;
		if (priority.is("Angle")) cmp = Comparator.comparingDouble(e -> angle(look, eye, e));
		else if (priority.is("Health")) cmp = Comparator.comparingDouble(e -> ((LivingEntity) e).getHealth());
		else cmp = Comparator.comparingDouble(e -> e.distanceToSqr(p));
		cands.sort(cmp);
		Entity best = cands.get(0);

		AABB b = best.getBoundingBox();
		Vec3 center = b.getCenter();
		if (aimAt.is("Head")) center = new Vec3(center.x, best.getEyeY(), center.z);
		else if (aimAt.is("Feet")) center = new Vec3(center.x, b.minY + 0.2, center.z);

		Vec3 vel = predict.get() ? new Vec3(best.getX() - best.xo, best.getY() - best.yo, best.getZ() - best.zo) : Vec3.ZERO;
		if (best.onGround()) vel = new Vec3(vel.x, 0, vel.z);
		vel = vel.scale(predictScale.get());

		Vec3 aim = center;
		double flight = eye.distanceTo(center) / speed;
		for (int i = 0; i < 3; i++) {
			aim = center.add(vel.scale(flight));
			flight = solve(eye, aim, speed)[1];
		}

		float yaw = Rotations.to(eye, aim)[0];
		float pitch = Mth.clamp((float) solve(eye, aim, speed)[0], -90f, 90f);
		// turn toward the solved direction (a point far along it) with the same human-like smoothing as the other aimbots
		Vec3 dir = Vec3.directionFromRotation(pitch, yaw);
		if (silent.get()) SilentRotations.smoothHuman(p, eye.add(dir.scale(16.0)), smooth.getFloat(), maxTurn.getFloat(), wobble.getFloat(), gcd.get());
		else Rotations.smoothHuman(p, eye.add(dir.scale(16.0)), smooth.getFloat(), maxTurn.getFloat(), wobble.getFloat(), gcd.get());
	}

	/** Finds the pitch (degrees, MC convention: negative = up) that hits `aim`, and the flight time in ticks. */
	private static double[] solve(Vec3 eye, Vec3 aim, double speed) {
		double dx = aim.x - eye.x;
		double dz = aim.z - eye.z;
		double horiz = Math.sqrt(dx * dx + dz * dz);
		double bestPitch = 0;
		double bestErr = Double.MAX_VALUE;
		double bestTicks = horiz / Math.max(0.1, speed);

		for (double pitch = -89; pitch <= 89; pitch += 0.5) {
			double rad = Math.toRadians(pitch);
			double vh = Math.cos(rad) * speed;
			double vy = -Math.sin(rad) * speed;
			double h = 0;
			double y = 0;
			int ticks = 0;
			while (h < horiz && ticks < 200) {
				h += vh;
				y += vy;
				vh *= 0.99;
				vy = vy * 0.99 - 0.05;
				ticks++;
			}
			double err = Math.abs(y - (aim.y - eye.y));
			if (err < bestErr) {
				bestErr = err;
				bestPitch = pitch;
				bestTicks = ticks;
			}
		}
		return new double[] {bestPitch, bestTicks};
	}

	private static double angle(Vec3 look, Vec3 eye, Entity e) {
		Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
		double len = to.length();
		if (len < 1.0E-4) return 0;
		double dot = Math.max(-1.0, Math.min(1.0, look.dot(to) / len));
		return Math.toDegrees(Math.acos(dot));
	}

	private boolean valid(Entity e) {
		if (e == mc.player || !e.isAlive() || !(e instanceof LivingEntity) || Friends.is(e)) return false;
		if (teams.get() && mc.player.isAlliedTo(e)) return false;
		if (e instanceof Player pl) return players.get() && !pl.isSpectator() && !AntiBot.isBot(e);
		if (e instanceof Animal) return animals.get();
		return mobs.get();
	}
}
