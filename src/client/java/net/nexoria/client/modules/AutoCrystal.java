package net.nexoria.client.modules;

import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Placer;
import net.nexoria.client.core.Rotations;
import net.nexoria.client.core.SilentRotations;
import net.nexoria.client.setting.ModeSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.AntiBot;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Damage;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Crystal PvP helper with damage estimation: only places/breaks crystals that hurt the enemy enough and
 * can't hurt you too much. Estimates ignore enchantments and potion effects, so keep the limits conservative.
 */
public class AutoCrystal extends Module {
	private final BoolSetting place = bool("Place", true);
	private final BoolSetting breakB = bool("Break", true);
	private final BoolSetting autoSwitch = bool("Auto Switch", true);
	private final NumberSetting delay = num("Delay (ticks)", 2, 0, 20, 1);
	private final NumberSetting range = num("Range", 4.5, 2.0, 8.0, 0.5);
	private final NumberSetting targetRange = num("Target Range", 8, 3, 20, 1);
	private final NumberSetting minDamage = num("Min Damage", 5, 1, 40, 1);
	private final NumberSetting maxSelf = num("Max Self Damage", 6, 1, 40, 1);
	private final NumberSetting minHealth = num("Min Health", 10, 0, 20, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final NumberSetting placeDelay = num("Place Delay (ticks)", 2, 0, 20, 1);
	private final BoolSetting wallCheck = bool("Wall Check", true);
	private final BoolSetting predict = bool("Predict Target Movement", true);
	private final NumberSetting predictTicks = num("Prediction (ticks)", 2, 1, 8, 1);
	private final BoolSetting rotate = bool("Rotate", false);
	private final BoolSetting switchBack = bool("Switch Back", true);
	private final BoolSetting autoObsidian = bool("Auto Obsidian", false);
	private final ModeSetting targeting = mode("Target Priority", "Closest", "Closest", "Lowest Health");
	private final BoolSetting instant = bool("Instant Place", true);
	private final BoolSetting silent = bool("Silent Rotations", false);
	// most clients restore your old slot the instant a single place/break finishes, which means a rapid
	// combo flickers your hotbar every tick - an obvious tell on a spectator's screen and in replay. holding
	// the slot through a short grace window means it only flickers once per combo, not once per hit.
	private final NumberSetting holdSlot = num("Hold Slot After Use (ticks)", 4, 0, 20, 1);
	private final NumberSetting facePlace = num("Face Place Below HP", 8, 0, 36, 1);
	private int timer;
	private int placeTimer;
	private int switchedFrom = -1;
	private int settle = -1; // ticks left before we switch back off the crystal slot; -1 = not holding it

	public AutoCrystal() {
		super("AutoCrystal", "Places and breaks end crystals using estimated damage (enemy vs you).", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null || p.isSpectator()) return;
		if (Damage.effectiveHealth(p) < minHealth.get()) return;
		// check before counting down, so a delay of N still skips N ticks
		boolean canBreak = timer == 0;
		boolean canPlace = placeTimer == 0;
		if (timer > 0) timer--;
		if (placeTimer > 0) placeTimer--;

		Player target = findTarget(p);
		if (target == null) return;
		Vec3 eye = p.getEyePosition();
		double r = range.get();

		boolean broke = breakB.get() && canBreak && breakBest(p, target, eye, r);
		if (broke && !instant.get()) {
			tickSettle(p);
			return;
		}
		if (place.get() && canPlace) placeBest(p, target, eye, r, !broke);
		tickSettle(p);
	}

	/** Counts the hold window down and only actually switches your hotbar back once it reaches zero. */
	private void tickSettle(LocalPlayer p) {
		if (settle < 0) return;
		if (--settle < 0) {
			if (switchBack.get() && switchedFrom >= 0) p.getInventory().setSelectedSlot(switchedFrom);
			switchedFrom = -1;
		}
	}

	/** A nearly dead target is worth a weak crystal. */
	private double needed(Player target) {
		return target.getHealth() + target.getAbsorptionAmount() <= facePlace.get() ? Math.min(1.5, minDamage.get()) : minDamage.get();
	}

	private boolean safe(LocalPlayer p, float selfDmg) {
		return selfDmg <= maxSelf.get() && selfDmg < Damage.effectiveHealth(p) - 1f;
	}

	private boolean breakBest(LocalPlayer p, Player target, Vec3 eye, double r) {
		List<Entity> crystals = mc.level.getEntities((Entity) null, p.getBoundingBox().inflate(r + 1),
			e -> e instanceof EndCrystal && e.isAlive());
		Entity best = null;
		float bestScore = -Float.MAX_VALUE;
		for (Entity c : crystals) {
			if (c.getBoundingBox().distanceToSqr(eye) > r * r) continue;
			// a crystal behind a wall can't be hit reliably, so skip it unless it's right next to you
			if (wallCheck.get() && c.distanceTo(p) > 3.0 && !p.hasLineOfSight(c)) continue;
			Vec3 center = c.position();
			float dt = Damage.crystal(center.subtract(lead(target)), target);
			float ds = Damage.crystal(center, p);
			if (dt < needed(target) || !safe(p, ds)) continue;
			float score = dt - ds * 0.5f;
			if (score > bestScore) {
				bestScore = score;
				best = c;
			}
		}
		if (best == null) return false;
		if (rotate.get()) {
			Vec3 aimAt = best.getBoundingBox().getCenter();
			if (silent.get()) { SilentRotations.face(p, aimAt); SilentRotations.sync(p); }
			else { Rotations.face(p, aimAt); Rotations.sync(p); }
		}
		mc.gameMode.attack(p, best);
		p.swing(InteractionHand.MAIN_HAND);
		timer = delay.getInt() + jitter();
		return true;
	}

	private void placeBest(LocalPlayer p, Player target, Vec3 eye, double r, boolean mayBuild) {
		InteractionHand hand;
		if (p.getMainHandItem().is(Items.END_CRYSTAL)) {
			hand = InteractionHand.MAIN_HAND;
		} else if (p.getOffhandItem().is(Items.END_CRYSTAL)) {
			hand = InteractionHand.OFF_HAND;
		} else if (autoSwitch.get()) {
			Inventory inv = p.getInventory();
			int slot = -1;
			for (int i = 0; i < 9; i++) {
				if (inv.getItem(i).is(Items.END_CRYSTAL)) {
					slot = i;
					break;
				}
			}
			if (slot == -1) return;
			switchedFrom = inv.getSelectedSlot();
			inv.setSelectedSlot(slot);
			hand = InteractionHand.MAIN_HAND;
		} else {
			return;
		}

		// 1. cheap filtering of candidate base blocks
		int ri = (int) Math.ceil(r);
		BlockPos origin = p.blockPosition();
		List<BlockPos> bases = new ArrayList<>();
		BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
		for (int x = -ri; x <= ri; x++) {
			for (int y = -ri; y <= ri; y++) {
				for (int z = -ri; z <= ri; z++) {
					// distance first: it is far cheaper than reading the block
					probe.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
					double ex = probe.getX() + 0.5 - eye.x, ey = probe.getY() + 1.0 - eye.y, ez = probe.getZ() + 0.5 - eye.z;
					if (ex * ex + ey * ey + ez * ez > r * r) continue;
					BlockPos pos = probe;
					BlockState st = mc.level.getBlockState(pos);
					if (!st.is(Blocks.OBSIDIAN) && !st.is(Blocks.BEDROCK)) continue;
					BlockPos a1 = pos.above();
					if (!mc.level.getBlockState(a1).isAir() || !mc.level.getBlockState(pos.above(2)).isAir()) continue;
					if (Vec3.atCenterOf(a1).distanceTo(target.position()) > 6.0) continue;
					AABB cb = new AABB(a1.getX(), a1.getY(), a1.getZ(), a1.getX() + 1, a1.getY() + 2, a1.getZ() + 1);
					if (!mc.level.getEntities((Entity) null, cb, e -> true).isEmpty()) continue;
					bases.add(pos.immutable());
				}
			}
		}
		if (bases.isEmpty()) {
			// right after a break the crystal still occupies its spot, so no new obsidian yet
			if (mayBuild) placeObsidianBase(p, target);
			scheduleHold();
			return;
		}

		// 2. evaluate the closest-to-target ones with the damage model (capped for performance)
		bases.sort(Comparator.comparingDouble(b -> Vec3.atCenterOf(b.above()).distanceToSqr(target.position())));
		BlockPos best = null;
		float bestScore = -Float.MAX_VALUE;
		for (int i = 0; i < Math.min(20, bases.size()); i++) {
			BlockPos b = bases.get(i);
			Vec3 center = new Vec3(b.getX() + 0.5, b.getY() + 1.0, b.getZ() + 0.5);
			float dt = Damage.crystal(center.subtract(lead(target)), target);
			if (dt < needed(target)) continue;
			float ds = Damage.crystal(center, p);
			if (!safe(p, ds)) continue;
			float score = dt - ds * 0.5f;
			if (score > bestScore) {
				bestScore = score;
				best = b;
			}
		}
		if (best == null) {
			scheduleHold();
			return;
		}

		Vec3 hitPos = Vec3.atCenterOf(best).add(0, 0.5, 0);
		if (rotate.get()) {
			if (silent.get()) { SilentRotations.face(p, hitPos); SilentRotations.sync(p); }
			else { Rotations.face(p, hitPos); Rotations.sync(p); }
		}
		mc.gameMode.useItemOn(p, hand, new BlockHitResult(hitPos, Direction.UP, best, false));
		p.swing(hand);
		placeTimer = placeDelay.getInt() + jitter();
		scheduleHold();
	}

	/** How far the target is expected to move before the crystal goes off. Shifting the blast the other way is the same as moving them. */
	private Vec3 lead(Player target) {
		if (!predict.get()) return Vec3.ZERO;
		return new Vec3(target.getX() - target.xo, 0, target.getZ() - target.zo).scale(predictTicks.get());
	}

	private int jitter() {
		return delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0;
	}

	private void scheduleHold() {
		if (switchedFrom < 0) return; // nothing was switched this call (already holding crystal, or autoSwitch is off)
		settle = holdSlot.getInt();
	}

	/** No obsidian to put a crystal on near the target: lay one next to them so the next tick can use it. */
	private void placeObsidianBase(LocalPlayer p, Player target) {
		if (!autoObsidian.get()) return;
		int slot = Placer.findHotbar(s -> s.is(Items.OBSIDIAN));
		if (slot == -1) return;
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos pos = target.blockPosition().relative(d).below();
			if (Placer.inReach(pos, range.get()) && Placer.place(pos, slot)) {
				placeTimer = placeDelay.getInt() + jitter();
				return;
			}
		}
	}

	private Player findTarget(LocalPlayer p) {
		Player best = null;
		double bestD = Double.MAX_VALUE;
		double tr = targetRange.get();
		for (Player o : mc.level.players()) {
			if (o == p || !o.isAlive() || o.isSpectator() || Friends.is(o) || AntiBot.isBot(o)) continue;
			double d = o.distanceToSqr(p);
			if (d > tr * tr) continue;
			double score = targeting.is("Lowest Health") ? o.getHealth() + o.getAbsorptionAmount() : d;
			if (score < bestD) {
				bestD = score;
				best = o;
			}
		}
		return best;
	}
}
