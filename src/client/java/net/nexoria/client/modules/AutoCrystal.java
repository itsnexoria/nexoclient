package net.nexoria.client.modules;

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
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Simple crystal PvP helper: places crystals on obsidian/bedrock near the closest enemy and breaks crystals near them.
 * It does NOT calculate damage, so keep MinHealth up and use it carefully.
 */
public class AutoCrystal extends Module {
	private final BoolSetting place = bool("Place", true);
	private final BoolSetting breakB = bool("Break", true);
	private final BoolSetting autoSwitch = bool("Auto Switch", true);
	private final NumberSetting delay = num("Delay (ticks)", 2, 0, 10, 1);
	private final NumberSetting range = num("Range", 4.5, 2.0, 6.0, 0.5);
	private final NumberSetting targetRange = num("Target Range", 8, 3, 12, 1);
	private final NumberSetting minHealth = num("Min Health", 10, 0, 20, 1);
	private int timer;

	public AutoCrystal() {
		super("AutoCrystal", "Places and breaks end crystals near the closest enemy.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null || p.isSpectator()) return;
		if (p.getHealth() + p.getAbsorptionAmount() < minHealth.get()) return;
		if (timer > 0) {
			timer--;
			return;
		}

		Player target = findTarget(p);
		if (target == null) return;
		Vec3 eye = p.getEyePosition();
		double r = range.get();

		if (breakB.get()) {
			List<Entity> crystals = mc.level.getEntities((Entity) null, p.getBoundingBox().inflate(r + 1),
				e -> e instanceof EndCrystal && e.isAlive() && e.distanceToSqr(target) <= 36.0);
			Entity best = null;
			double bestD = Double.MAX_VALUE;
			for (Entity c : crystals) {
				double d = c.getBoundingBox().distanceToSqr(eye);
				if (d <= r * r && d < bestD) {
					bestD = d;
					best = c;
				}
			}
			if (best != null) {
				mc.gameMode.attack(p, best);
				p.swing(InteractionHand.MAIN_HAND);
				timer = delay.getInt();
				return;
			}
		}

		if (place.get()) tryPlace(p, target, eye, r);
	}

	private Player findTarget(LocalPlayer p) {
		Player best = null;
		double bestD = Double.MAX_VALUE;
		double tr = targetRange.get();
		for (Player o : mc.level.players()) {
			if (o == p || !o.isAlive() || o.isSpectator() || Friends.is(o)) continue;
			double d = o.distanceToSqr(p);
			if (d <= tr * tr && d < bestD) {
				bestD = d;
				best = o;
			}
		}
		return best;
	}

	private void tryPlace(LocalPlayer p, Player target, Vec3 eye, double r) {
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
			inv.setSelectedSlot(slot);
			hand = InteractionHand.MAIN_HAND;
		} else {
			return;
		}

		int ri = (int) Math.ceil(r);
		BlockPos origin = p.blockPosition();
		BlockPos best = null;
		double bestScore = -Double.MAX_VALUE;

		for (int x = -ri; x <= ri; x++) {
			for (int y = -ri; y <= ri; y++) {
				for (int z = -ri; z <= ri; z++) {
					BlockPos pos = origin.offset(x, y, z);
					BlockState st = mc.level.getBlockState(pos);
					if (!st.is(Blocks.OBSIDIAN) && !st.is(Blocks.BEDROCK)) continue;

					Vec3 top = Vec3.atCenterOf(pos).add(0, 0.5, 0);
					if (top.distanceToSqr(eye) > r * r) continue;

					BlockPos a1 = pos.above();
					if (!mc.level.getBlockState(a1).isAir() || !mc.level.getBlockState(pos.above(2)).isAir()) continue;

					Vec3 crystalPos = Vec3.atCenterOf(a1);
					double dt = crystalPos.distanceTo(target.position());
					double ds = crystalPos.distanceTo(p.position());
					if (dt > 4.5 || ds < 2.5) continue;

					AABB cb = new AABB(a1.getX(), a1.getY(), a1.getZ(), a1.getX() + 1, a1.getY() + 2, a1.getZ() + 1);
					if (!mc.level.getEntities((Entity) null, cb, e -> true).isEmpty()) continue;

					double score = ds - dt * 1.5;
					if (score > bestScore) {
						bestScore = score;
						best = pos;
					}
				}
			}
		}
		if (best == null) return;

		Vec3 hitPos = Vec3.atCenterOf(best).add(0, 0.5, 0);
		mc.gameMode.useItemOn(p, hand, new BlockHitResult(hitPos, Direction.UP, best, false));
		p.swing(hand);
		timer = delay.getInt();
	}
}
