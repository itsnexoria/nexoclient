package net.nexoria.client.modules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.AntiBot;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Predict;
import net.nexoria.client.core.Rotations;
import net.nexoria.client.core.SilentRotations;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class Aimbot extends Module {
	private final NumberSetting range = num("Range", 6, 2, 50, 1);
	private final NumberSetting smooth = num("Smoothness", 0.35, 0.05, 1.0, 0.05);
	private final NumberSetting speedVar = num("Speed Variance %", 0, 0, 50, 5);
	private final NumberSetting maxTurn = num("Max Turn (deg/tick)", 0, 0, 180, 5);
	private final NumberSetting wobble = num("Aim Wobble (deg)", 0, 0, 5, 0.1);
	private final BoolSetting gcd = bool("Mouse GCD Snap", false);
	private final ModeSetting aimAt = mode("Aim At", "Center", "Center", "Head", "Feet", "Closest");
	private final ModeSetting priority = mode("Priority", "Distance", "Distance", "Angle", "Health");
	private final NumberSetting fov = num("FOV", 360, 10, 360, 5);
	private final BoolSetting walls = bool("Through Walls", true);
	private final BoolSetting sticky = bool("Sticky Target", false);
	private final BoolSetting onlyAttacking = bool("Only When Attacking", false);
	private final BoolSetting weaponOnly = bool("Weapon Only", false);
	private final BoolSetting pauseUsing = bool("Pause While Using Item", false);
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);
	private final BoolSetting animals = bool("Animals", false);
	private final BoolSetting antiBot = bool("AntiBot", true);
	private final BoolSetting teams = bool("Ignore Teammates", true);
	private final BoolSetting creative = bool("Aim At Creative Players", false);
	private final BoolSetting silent = bool("Silent Rotations", false);
	private final BoolSetting predict = bool("Predict Movement", false);
	private final NumberSetting predictScale = num("Predict Strength", 1.0, 0.1, 3.0, 0.1);

	private Entity current;

	public Aimbot() {
		super("Aimbot", "Smoothly aims at the best target.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.screen != null) return;
		if (onlyAttacking.get() && !mc.options.keyAttack.isDown()) return;
		if (pauseUsing.get() && p.isUsingItem()) return;
		if (weaponOnly.get() && !holdingWeapon(p)) return;

		Vec3 eye = p.getEyePosition();
		Vec3 look = p.getLookAngle();
		double r = range.get();
		List<Entity> list = mc.level.getEntities((Entity) null, p.getBoundingBox().inflate(r), e -> valid(e));

		List<Entity> cands = new ArrayList<>();
		for (Entity e : list) {
			if (e.getBoundingBox().distanceToSqr(eye) > r * r) continue;
			if (!walls.get() && !p.hasLineOfSight(e)) continue;
			if (fov.get() < 360 && angle(look, eye, e) > fov.get() / 2.0) continue;
			cands.add(e);
		}
		if (cands.isEmpty()) {
			current = null;
			return;
		}

		Comparator<Entity> cmp;
		if (priority.is("Angle")) cmp = Comparator.comparingDouble(e -> angle(look, eye, e));
		else if (priority.is("Health")) cmp = Comparator.comparingDouble(e -> ((LivingEntity) e).getHealth());
		else cmp = Comparator.comparingDouble(e -> e.getBoundingBox().distanceToSqr(eye));
		cands.sort(cmp);

		Entity best = cands.get(0);
		if (sticky.get() && current != null && cands.contains(current)) best = current;
		current = best;

		float f = smooth.getFloat();
		if (speedVar.get() > 0) f *= 1f + (float) Humanize.between(-speedVar.get(), speedVar.get()) / 100f;
		f = Mth.clamp(f, 0.01f, 1f);
		if (silent.get()) SilentRotations.smoothHuman(p, aimPoint(best, eye), f, maxTurn.getFloat(), wobble.getFloat(), gcd.get());
		else Rotations.smoothHuman(p, aimPoint(best, eye), f, maxTurn.getFloat(), wobble.getFloat(), gcd.get());
	}

	private double pingMs() {
		var conn = mc.getConnection();
		net.minecraft.client.multiplayer.PlayerInfo info = conn == null ? null : conn.getPlayerInfo(mc.player.getUUID());
		return info == null ? 60.0 : Math.max(0, info.getLatency());
	}

	private boolean holdingWeapon(LocalPlayer p) {
		ItemStack s = p.getMainHandItem();
		return s.is(ItemTags.SWORDS) || s.is(ItemTags.AXES) || s.is(Items.MACE) || s.is(Items.TRIDENT) || s.is(Items.BOW) || s.is(Items.CROSSBOW);
	}

	private Vec3 aimPoint(Entity e, Vec3 eye) {
		AABB b = predict.get() ? Predict.boxAhead(e, Predict.leadTicks(pingMs()) * predictScale.get()) : e.getBoundingBox();
		Vec3 c = b.getCenter();
		if (aimAt.is("Head")) return new Vec3(c.x, e.getEyeY(), c.z);
		if (aimAt.is("Feet")) return new Vec3(c.x, b.minY + 0.2, c.z);
		if (aimAt.is("Closest")) {
			return new Vec3(Mth.clamp(eye.x, b.minX + 0.05, b.maxX - 0.05),
				Mth.clamp(eye.y, b.minY + 0.05, b.maxY - 0.05),
				Mth.clamp(eye.z, b.minZ + 0.05, b.maxZ - 0.05));
		}
		return c;
	}

	private static double angle(Vec3 look, Vec3 eye, Entity e) {
		Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
		double len = to.length();
		if (len < 1.0E-4) return 0;
		double dot = Math.max(-1.0, Math.min(1.0, look.dot(to) / len));
		return Math.toDegrees(Math.acos(dot));
	}

	@Override
	protected void onDisable() {
		current = null;
	}

	@Override
	public void onWorldLeave() {
		current = null;
	}

	private boolean valid(Entity e) {
		if (e == mc.player || !e.isAlive() || !(e instanceof LivingEntity) || Friends.is(e)) return false;
		if (teams.get() && mc.player.isAlliedTo(e)) return false;
		if (e instanceof Player pl) {
			if (!players.get() || pl.isSpectator()) return false;
			if (!creative.get() && pl.isCreative()) return false;
			return !(antiBot.get() && AntiBot.isBot(e));
		}
		if (e instanceof Animal) return animals.get();
		return mobs.get();
	}
}
