package net.nexoria.client.modules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Placer;
import net.nexoria.client.core.Targets;
import net.nexoria.client.setting.NumberSetting;

/**
 * Beds explode when you use them in the Nether or the End. Places a bed near the nearest player and sets it off.
 * Needs a bed in your hotbar. The bed points the way you're facing.
 */
public class BedAura extends Module {
	private final NumberSetting range = num("Range", 4.5, 2.0, 6.0, 0.5);
	private final NumberSetting targetRange = num("Target Range", 8, 3, 20, 1);
	private final NumberSetting minSelf = num("Min Self Distance", 4.0, 2.0, 10.0, 0.5);
	private final NumberSetting delay = num("Delay (ticks)", 2, 0, 20, 1);

	private BlockPos bed;
	private int timer;

	public BedAura() {
		super("BedAura", "Places beds next to the nearest player and detonates them (works in the Nether and the End).", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null || mc.level.dimension() == Level.OVERWORLD) return;
		if (timer > 0) {
			timer--;
			return;
		}
		Vec3 eye = p.getEyePosition();

		if (bed == null) {
			Player t = Targets.nearestPlayer(targetRange.get());
			if (t == null) return;
			int slot = Placer.findHotbar(s -> s.is(ItemTags.BEDS));
			if (slot == -1) return;

			Direction facing = p.getDirection();
			BlockPos feet = t.blockPosition();
			List<BlockPos> candidates = new ArrayList<>();
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					for (int dy = -1; dy <= 0; dy++) {
						BlockPos foot = feet.offset(dx, dy, dz);
						BlockPos head = foot.relative(facing);
						if (!mc.level.getBlockState(foot).canBeReplaced() || !mc.level.getBlockState(head).canBeReplaced()) continue;
						if (!mc.level.getBlockState(foot.below()).isFaceSturdy(mc.level, foot.below(), Direction.UP)) continue;
						if (!mc.level.getBlockState(head.below()).isFaceSturdy(mc.level, head.below(), Direction.UP)) continue;
						if (Vec3.atCenterOf(foot).distanceToSqr(eye) > range.get() * range.get()) continue;
						if (Vec3.atCenterOf(foot).distanceToSqr(p.position()) < minSelf.get() * minSelf.get()) continue;
						candidates.add(foot);
					}
				}
			}
			candidates.sort(Comparator.comparingDouble(c -> Vec3.atCenterOf(c).distanceToSqr(t.position())));
			for (BlockPos foot : candidates) {
				if (Placer.place(foot, slot)) {
					bed = foot;
					timer = delay.getInt();
					return;
				}
			}
			return;
		}

		if (!(mc.level.getBlockState(bed).getBlock() instanceof BedBlock)) {
			bed = null; // not placed, or already exploded
			return;
		}
		Vec3 center = Vec3.atCenterOf(bed);
		if (center.distanceToSqr(p.position()) < minSelf.get() * minSelf.get()) return;
		mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, new BlockHitResult(center.add(0, 0.3, 0), Direction.UP, bed, false));
		p.swing(InteractionHand.MAIN_HAND);
		bed = null;
		timer = delay.getInt();
	}

	@Override
	protected void onDisable() {
		bed = null;
	}

	@Override
	public void onWorldLeave() {
		bed = null;
	}
}
