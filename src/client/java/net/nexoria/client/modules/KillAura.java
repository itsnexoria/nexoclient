package net.nexoria.client.modules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.AntiBot;
import net.nexoria.client.core.Backtrack;
import net.nexoria.client.core.Predict;
import net.nexoria.client.core.SilentRotations;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Rotations;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class KillAura extends Module {
	/** Last entity attacked (used by the Target HUD). */
	public static volatile Entity lastTarget;

	// ---- who to attack ----
	private final NumberSetting range = num("Range", 3.5, 1.0, 6.0, 0.1);
	private final ModeSetting priority = mode("Priority", "Distance", "Distance", "Health", "Angle", "Armor", "Hurt Time", "Smart");
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);
	private final BoolSetting animals = bool("Animals", false);
	private final BoolSetting villagers = bool("Villagers", false);
	private final BoolSetting invisible = bool("Invisible", true);
	private final BoolSetting tamed = bool("Attack Tamed Pets", false);
	private final BoolSetting creative = bool("Attack Creative Players", false);
	private final BoolSetting antiBot = bool("AntiBot", true);
	private final BoolSetting teams = bool("Ignore Teammates", true);
	private final NumberSetting fov = num("FOV", 360, 30, 360, 10);
	private final BoolSetting walls = bool("Through Walls", true);
	private final BoolSetting sticky = bool("Sticky Target", false);
	private final BoolSetting multi = bool("Multi Target", false);
	private final BoolSetting cycle = bool("Cycle Targets", false);
	private final NumberSetting cycleHits = num("Hits Per Target", 2, 1, 10, 1);
	private final NumberSetting maxTargets = num("Max Targets", 3, 2, 10, 1);

	// ---- aiming ----
	private final BoolSetting rotate = bool("Rotate", true);
	private final NumberSetting rotSpeed = num("Rotation Speed", 0.6, 0.05, 1.0, 0.05);
	private final NumberSetting maxTurn = num("Max Turn (deg/tick)", 0, 0, 180, 5);
	private final NumberSetting wobble = num("Aim Wobble (deg)", 0, 0, 5, 0.1);
	private final BoolSetting gcd = bool("Mouse GCD Snap", false);
	private final ModeSetting aimAt = mode("Aim At", "Center", "Center", "Head", "Feet", "Closest", "Random");
	private final BoolSetting raycast = bool("Raycast Check", false);

	// ---- attacking ----
	private final BoolSetting cooldown = bool("Wait Cooldown", true);
	private final NumberSetting cooldownPct = num("Cooldown %", 100, 50, 100, 5);
	private final NumberSetting maxCps = num("Max CPS (no cooldown)", 12, 1, 20, 1);
	private final NumberSetting jitter = num("Attack Jitter (ticks)", 0, 0, 10, 1);
	private final NumberSetting hitSelect = num("Max Target Hurt Time", 10, 0, 10, 1);
	private final NumberSetting missChance = num("Miss Chance %", 0, 0, 50, 1);
	private final BoolSetting weaponOnly = bool("Weapon Only", false);
	private final BoolSetting shieldBreaker = bool("Shield Breaker", false);
	private final BoolSetting sprintReset = bool("Sprint Reset (W-Tap)", false);
	private final BoolSetting pauseInScreens = bool("Pause In Screens", true);
	private final BoolSetting pauseUsing = bool("Pause While Using Item", false);

	private final BoolSetting smartCrit = bool("Smart Crit", false);
	private final BoolSetting silent = bool("Silent Rotations", false);
	private final BoolSetting backtrack = bool("Backtrack", false);
	private final NumberSetting backtrackMs = num("Backtrack Window (ms)", 200, 50, 500, 10);
	private final BoolSetting predict = bool("Predict Movement", false);
	private final NumberSetting predictScale = num("Predict Strength", 1.0, 0.1, 3.0, 0.1);
	private final BoolSetting expandHitbox = bool("Expand Hitbox", false);
	private final NumberSetting expandAmount = num("Expand Amount", 0.15, 0.05, 0.6, 0.05);

	private int attackDelay;
	private int beforeAxe = -1;
	private int cycleIndex;
	private int hitsOnCurrent;
	private Entity current;
	private Entity randomFor;
	private double rx, ry, rz;
	private int randomAge;

	public KillAura() {
		super("KillAura", "Auto-attacks targets in range.", Category.COMBAT);
	}

	@Override
	public String listInfo() {
		return String.format("%.1f", range.get());
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.isSpectator() || !p.isAlive() || mc.gameMode == null) return;
		if (pauseInScreens.get() && mc.screen != null) return;
		if (pauseUsing.get() && p.isUsingItem()) return;
		if (weaponOnly.get() && !holdingWeapon(p)) return;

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
			restoreAfterShield();
			lastTarget = null;
			current = null;
			return;
		}

		Comparator<Entity> cmp;
		if (priority.is("Health")) cmp = Comparator.comparingDouble(e -> ((LivingEntity) e).getHealth());
		else if (priority.is("Angle")) cmp = Comparator.comparingDouble(e -> angle(look, eye, e));
		else if (priority.is("Armor")) cmp = Comparator.comparingInt(e -> ((LivingEntity) e).getArmorValue());
		else if (priority.is("Hurt Time")) cmp = Comparator.comparingInt(e -> ((LivingEntity) e).hurtTime);
		// Smart: low health, close and not in hurt immunity
		else if (priority.is("Smart")) cmp = Comparator.comparingDouble(e -> ((LivingEntity) e).getHealth() + ((LivingEntity) e).getAbsorptionAmount()
			+ Math.sqrt(e.getBoundingBox().distanceToSqr(eye)) * 2.0 + ((LivingEntity) e).hurtTime);
		else cmp = Comparator.comparingDouble(e -> e.getBoundingBox().distanceToSqr(eye));
		cands.sort(cmp);

		Entity first = cands.get(0);
		if (sticky.get() && current != null && cands.contains(current)) first = current;
		// spread the hits over everyone in range instead of always hitting the best target
		if (cycle.get() && cands.size() > 1) first = cands.get(cycleIndex % cands.size());
		current = first;
		lastTarget = first;

		if (rotate.get()) {
			Vec3 c = aimPoint(first, eye);
			boolean plain = rotSpeed.get() >= 0.99 && maxTurn.get() == 0 && wobble.get() == 0 && !gcd.get();
			if (silent.get()) {
				if (plain) SilentRotations.face(p, c);
				else SilentRotations.smoothHuman(p, c, rotSpeed.getFloat(), maxTurn.getFloat(), wobble.getFloat(), gcd.get());
			} else if (plain) {
				Rotations.face(p, c);
			} else {
				Rotations.smoothHuman(p, c, rotSpeed.getFloat(), maxTurn.getFloat(), wobble.getFloat(), gcd.get());
			}
		}

		if (attackDelay > 0) {
			attackDelay--;
			return;
		}
		if (cooldown.get() && p.getAttackStrengthScale(0.5f) < cooldownPct.get() / 100.0) return;
		// mid-jump and still rising: hold the hit until you start falling so it lands as a crit
		if (smartCrit.get() && !p.onGround() && !p.getAbilities().flying && !p.isFallFlying() && !p.isInWater() && !p.onClimbable() && p.getDeltaMovement().y >= 0) return;
		// backtrack trades a little of the server's trust in "when" for a lot more in "where": raycasting and
		// distance checks use where the target actually was a moment ago, covering the gap a server-side anticheat
		// usually punishes strafe-dodges for, instead of where they already strafed to by the time this tick runs
		// backtrack looks at where they were; predict looks at where they're headed - never meaningfully both at once
		AABB hitbox = backtrack.get() ? Backtrack.boxAt(first, backtrackMs.getInt())
			: predict.get() ? Predict.boxAhead(first, Predict.leadTicks(pingMs(p)) * predictScale.get())
			: first.getBoundingBox();
		// the hitbox the server actually checks against never grows - this only widens what WE raycast and target against,
		// which reads as better reaction time rather than a hack, since the server-side box is untouched either way
		if (expandHitbox.get()) hitbox = hitbox.inflate(expandAmount.get());
		if (raycast.get() && !looksAt(p, hitbox, r)) return;

		List<Entity> targets = new ArrayList<>();
		targets.add(first);
		if (multi.get()) {
			for (Entity e : cands) {
				if (targets.size() >= maxTargets.getInt()) break;
				if (e != first) targets.add(e);
			}
		}
		if (hitSelect.getInt() < 10) targets.removeIf(e -> ((LivingEntity) e).hurtTime > hitSelect.getInt());
		if (targets.isEmpty()) return;

		// an axe knocks a raised shield down, so swap to one when the target is blocking
		int axe = shieldBreaker.get() && first instanceof LivingEntity fl && fl.isBlocking() ? hotbarAxe(p) : -1;
		if (axe >= 0) {
			if (beforeAxe < 0) beforeAxe = p.getInventory().getSelectedSlot();
			p.getInventory().setSelectedSlot(axe);
		} else {
			restoreAfterShield(); // the shield is down again
			AutoWeapon.apply(p);
		}
		if (Humanize.chance(missChance.get())) {
			p.swing(InteractionHand.MAIN_HAND); // a whiff, like a real player sometimes has
		} else {
			if (rotate.get()) { if (silent.get()) SilentRotations.sync(p); else Rotations.sync(p); }
			Criticals.tryCrit(p);
			for (Entity e : targets) mc.gameMode.attack(p, e);
			p.swing(InteractionHand.MAIN_HAND);
		}

		if (sprintReset.get() && p.isSprinting()) p.setSprinting(false); // re-sprinting after the hit keeps the knockback bonus

		if (cycle.get() && ++hitsOnCurrent >= cycleHits.getInt()) {
			cycleIndex++;
			hitsOnCurrent = 0;
		}

		int base = cooldown.get() ? 0 : Math.max(0, Math.round(20f / maxCps.getFloat()) - 1);
		attackDelay = base + (jitter.getInt() > 0 ? Humanize.between(0, jitter.getInt()) : 0);
	}

	private static int hotbarAxe(LocalPlayer p) {
		for (int i = 0; i < 9; i++) {
			if (p.getInventory().getItem(i).is(ItemTags.AXES)) return i;
		}
		return -1;
	}

	private boolean holdingWeapon(LocalPlayer p) {
		ItemStack s = p.getMainHandItem();
		return s.is(ItemTags.SWORDS) || s.is(ItemTags.AXES) || s.is(Items.MACE) || s.is(Items.TRIDENT);
	}

	/** True when the line of sight from your eyes along your current view hits the target's hitbox. */
	private boolean looksAt(LocalPlayer p, AABB box, double reach) {
		Vec3 eye = p.getEyePosition();
		Vec3 end = eye.add(p.getLookAngle().scale(reach + 0.5));
		return box.inflate(0.05).clip(eye, end).isPresent();
	}

	private static double pingMs(LocalPlayer p) {
		net.minecraft.client.multiplayer.PlayerInfo info = Minecraft.getInstance().getConnection() == null ? null : Minecraft.getInstance().getConnection().getPlayerInfo(p.getUUID());
		return info == null ? 60.0 : Math.max(0, info.getLatency());
	}

	private Vec3 aimPoint(Entity e, Vec3 eye) {
		AABB b = predict.get() && !backtrack.get() ? Predict.boxAhead(e, Predict.leadTicks(pingMs(mc.player)) * predictScale.get()) : e.getBoundingBox();
		Vec3 c = b.getCenter();
		if (aimAt.is("Head")) return new Vec3(c.x, e.getEyeY(), c.z);
		if (aimAt.is("Feet")) return new Vec3(c.x, b.minY + 0.2, c.z);
		if (aimAt.is("Closest")) {
			return new Vec3(Mth.clamp(eye.x, b.minX + 0.05, b.maxX - 0.05),
				Mth.clamp(eye.y, b.minY + 0.05, b.maxY - 0.05),
				Mth.clamp(eye.z, b.minZ + 0.05, b.maxZ - 0.05));
		}
		if (aimAt.is("Random")) {
			// pick a spot on the body and keep it for a few ticks, so the aim doesn't flicker around
			if (randomFor != e || ++randomAge > 12) {
				randomFor = e;
				randomAge = 0;
				rx = Humanize.between(0.25, 0.75);
				ry = Humanize.between(0.2, 0.95);
				rz = Humanize.between(0.25, 0.75);
			}
			return new Vec3(b.minX + (b.maxX - b.minX) * rx, b.minY + (b.maxY - b.minY) * ry, b.minZ + (b.maxZ - b.minZ) * rz);
		}
		return c;
	}

	private void restoreAfterShield() {
		if (beforeAxe >= 0 && mc.player != null) mc.player.getInventory().setSelectedSlot(beforeAxe);
		beforeAxe = -1;
	}

	@Override
	protected void onDisable() {
		restoreAfterShield();
		attackDelay = 0;
		lastTarget = null;
		current = null;
		randomFor = null;
	}

	@Override
	public void onWorldLeave() {
		current = null;
		beforeAxe = -1;
		randomFor = null;
		lastTarget = null;
		attackDelay = 0;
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
		if (!invisible.get() && e.isInvisible()) return false;
		if (teams.get() && mc.player.isAlliedTo(e)) return false;
		if (e instanceof Player pl) {
			if (!players.get() || pl.isSpectator()) return false;
			if (!creative.get() && pl.isCreative()) return false;
			return !(antiBot.get() && AntiBot.isBot(e));
		}
		if (e instanceof TamableAnimal t && t.isTame() && !tamed.get()) return false;
		if (e instanceof AbstractVillager) return villagers.get();
		if (e instanceof Animal) return animals.get();
		return mobs.get();
	}
}
