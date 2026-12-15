package net.nexoria.client.modules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.AntiBot;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Rotations;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class KillAura extends Module {
	/** Last entity attacked (used by the Target HUD). */
	public static volatile Entity lastTarget;

	private final NumberSetting range = num("Range", 3.5, 1.0, 4.0, 0.1); // vanilla servers cap around 4
	private final ModeSetting priority = mode("Priority", "Distance", "Distance", "Health", "Angle");
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);
	private final BoolSetting animals = bool("Animals", false);
	private final BoolSetting antiBot = bool("AntiBot", true);
	private final BoolSetting teams = bool("Ignore Teammates", true);
	private final BoolSetting rotate = bool("Rotate", true);
	private final NumberSetting rotSpeed = num("Rotation Speed", 0.6, 0.1, 1.0, 0.05);
	private final NumberSetting fov = num("FOV", 360, 30, 360, 10);
	private final BoolSetting multi = bool("Multi Target", false);
	private final NumberSetting maxTargets = num("Max Targets", 3, 2, 6, 1);
	private final BoolSetting walls = bool("Through Walls", true);
	private final BoolSetting cooldown = bool("Wait Cooldown", true);
	private final ModeSetting aimAt = mode("Aim At", "Center", "Center", "Head", "Feet");
	private final NumberSetting jitter = num("Attack Jitter (ticks)", 0, 0, 4, 1);
	private final BoolSetting pauseInScreens = bool("Pause In Screens", true);
	private int attackDelay;

	public KillAura() {
		super("KillAura", "Auto-attacks targets in range.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.isSpectator() || !p.isAlive() || mc.gameMode == null) return;
		if (pauseInScreens.get() && mc.screen != null) return;

		Vec3 eye = p.getEyePosition();
		Vec3 look = p.getLookAngle();
		double r = range.get();
		AABB search = p.getBoundingBox().inflate(r + 1.0);
		List<Entity> list = mc.level.getEntities((Entity) null, search, e -> valid(e));

		List<Entity> cands = new ArrayList<>();
		for (Entity e : list) {
			if (e.getBoundingBox().distanceToSqr(eye) > r * r) continue;
			if (!walls.get() && !p.hasLineOfSight(e)) continue;
			if (fov.get() < 360 && angle(look, eye, e) > fov.get() / 2.0) continue;
			cands.add(e);
		}
		if (cands.isEmpty()) {
			lastTarget = null;
			return;
		}

		Comparator<Entity> cmp;
		if (priority.is("Health")) cmp = Comparator.comparingDouble(e -> ((LivingEntity) e).getHealth());
		else if (priority.is("Angle")) cmp = Comparator.comparingDouble(e -> angle(look, eye, e));
		else cmp = Comparator.comparingDouble(e -> e.getBoundingBox().distanceToSqr(eye));
		cands.sort(cmp);

		Entity first = cands.get(0);
		lastTarget = first;

		if (rotate.get()) {
			Vec3 c = aimPoint(first);
			if (rotSpeed.get() >= 0.99) Rotations.face(p, c);
			else Rotations.smooth(p, c, rotSpeed.getFloat());
		}
		if (attackDelay > 0) {
			attackDelay--;
			return;
		}
		if (cooldown.get() && p.getAttackStrengthScale(0.5f) < 1.0f) return;

		int count = multi.get() ? Math.min(maxTargets.getInt(), cands.size()) : 1;
		AutoWeapon.apply(p);
		Criticals.tryCrit(p);
		for (int i = 0; i < count; i++) mc.gameMode.attack(p, cands.get(i));
		p.swing(InteractionHand.MAIN_HAND);
		// small random pause between attacks so the rhythm isn't perfectly regular
		attackDelay = jitter.getInt() > 0 ? ThreadLocalRandom.current().nextInt(jitter.getInt() + 1) : 0;
	}

	private Vec3 aimPoint(Entity e) {
		AABB b = e.getBoundingBox();
		Vec3 c = b.getCenter();
		if (aimAt.is("Head")) return new Vec3(c.x, e.getEyeY(), c.z);
		if (aimAt.is("Feet")) return new Vec3(c.x, b.minY + 0.2, c.z);
		return c;
	}

	@Override
	protected void onDisable() {
		attackDelay = 0;
		lastTarget = null;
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
		if (e instanceof Player pl) return players.get() && !pl.isSpectator() && !(antiBot.get() && AntiBot.isBot(e));
		if (e instanceof Animal) return animals.get();
		return mobs.get();
	}
}
