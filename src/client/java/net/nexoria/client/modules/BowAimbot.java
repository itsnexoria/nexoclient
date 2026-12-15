package net.nexoria.client.modules;

import java.util.List;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.AntiBot;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Rotations;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** While drawing a bow, aims at the closest target with gravity drop and movement prediction. */
public class BowAimbot extends Module {
	private final NumberSetting range = num("Range", 50, 10, 100, 5);
	private final BoolSetting predict = bool("Predict Movement", true);
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);

	public BowAimbot() {
		super("BowAimbot", "Aims your bow at the closest target (drop + lead).", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (!p.isUsingItem() || !p.getUseItem().is(Items.BOW)) return;

		float t = p.getTicksUsingItem() / 20f;
		float power = Math.min(1f, (t * t + t * 2f) / 3f);
		if (power < 0.15f) return;
		double speed = power * 3.0;

		Vec3 eye = p.getEyePosition();
		double r = range.get();
		List<Entity> list = mc.level.getEntities((Entity) null, p.getBoundingBox().inflate(r), e -> valid(e));
		Entity best = null;
		double bestD = Double.MAX_VALUE;
		for (Entity e : list) {
			double d = e.distanceToSqr(p);
			if (d < bestD && d <= r * r) {
				bestD = d;
				best = e;
			}
		}
		if (best == null) return;

		Vec3 center = best.getBoundingBox().getCenter();
		Vec3 vel = predict.get() ? new Vec3(best.getX() - best.xo, best.getY() - best.yo, best.getZ() - best.zo) : Vec3.ZERO;
		if (best.onGround()) vel = new Vec3(vel.x, 0, vel.z);

		Vec3 aim = center;
		double flight = eye.distanceTo(center) / speed;
		for (int i = 0; i < 3; i++) {
			aim = center.add(vel.scale(flight));
			flight = solve(eye, aim, speed)[1];
		}

		float yaw = Rotations.to(eye, aim)[0];
		float pitch = (float) solve(eye, aim, speed)[0];
		p.setYRot(yaw);
		p.setXRot(Mth.clamp(pitch, -90f, 90f));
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

	private boolean valid(Entity e) {
		if (e == mc.player || !e.isAlive() || !(e instanceof LivingEntity) || Friends.is(e) || AntiBot.isBot(e)) return false;
		if (e instanceof Player pl) return players.get() && !pl.isSpectator();
		return mobs.get();
	}
}
