package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Placer;
import net.nexoria.client.core.Targets;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Respawn anchors explode when charged outside the Nether. Places one next to the nearest player, charges it with
 * glowstone, then detonates it. Needs a respawn anchor and glowstone in your hotbar.
 */
public class AnchorAura extends Module {
	private final NumberSetting range = num("Range", 4.5, 2.0, 6.0, 0.5);
	private final NumberSetting targetRange = num("Target Range", 8, 3, 20, 1);
	private final NumberSetting charges = num("Glowstone Charges", 1, 1, 4, 1);
	private final NumberSetting minSelf = num("Min Self Distance", 4.0, 2.0, 10.0, 0.5);
	private final NumberSetting delay = num("Delay (ticks)", 2, 0, 20, 1);
	private final BoolSetting switchBack = bool("Switch Back", true);

	private final BoolSetting instant = bool("Instant Detonate", true);

	private BlockPos anchor;
	private int charged;
	private int timer;
	private int prevSlot = -1;

	public AnchorAura() {
		super("AnchorAura", "Places, charges and detonates respawn anchors near the nearest player (not in the Nether).", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null || mc.level.dimension() == Level.NETHER) return;
		if (timer > 0) {
			timer--;
			return;
		}
		Vec3 eye = p.getEyePosition();

		if (anchor == null) {
			Player t = Targets.nearestPlayer(targetRange.get());
			if (t == null) return;
			int slot = Placer.findHotbar(s -> s.is(Items.RESPAWN_ANCHOR));
			if (slot == -1) return;
			BlockPos feet = t.blockPosition();
			// next to the target at foot and head height, then above their head
			BlockPos[] tries = new BlockPos[9];
			int n = 0;
			for (Direction d : Direction.Plane.HORIZONTAL) {
				tries[n++] = feet.relative(d);
				tries[n++] = feet.relative(d).above();
			}
			tries[n] = feet.above(2);
			for (BlockPos pos : tries) {
				if (pos == null || Vec3.atCenterOf(pos).distanceToSqr(eye) > range.get() * range.get()) continue;
				if (Vec3.atCenterOf(pos).distanceToSqr(p.position()) < minSelf.get() * minSelf.get()) continue;
				if (Placer.place(pos, slot)) {
					anchor = pos;
					charged = 0;
					timer = delay.getInt();
					return;
				}
			}
			return;
		}

		if (!mc.level.getBlockState(anchor).is(Blocks.RESPAWN_ANCHOR)) {
			anchor = null; // gone (blown up or broken)
			restore();
			return;
		}
		Vec3 center = Vec3.atCenterOf(anchor);
		if (center.distanceToSqr(p.position()) < minSelf.get() * minSelf.get() || center.distanceToSqr(eye) > range.get() * range.get() + 4) return;

		Inventory inv = p.getInventory();
		if (charged < charges.getInt()) {
			int glow = Placer.findHotbar(s -> s.is(Items.GLOWSTONE));
			if (glow == -1) return;
			remember(inv);
			inv.setSelectedSlot(glow);
			use(p);
			charged++;
			if (!instant.get() || charged < charges.getInt()) {
				timer = delay.getInt();
				return;
			}
		}

		// detonate with anything that isn't glowstone
		int other = Placer.findHotbar(s -> !s.is(Items.GLOWSTONE));
		if (other == -1) other = inv.getSelectedSlot();
		remember(inv);
		inv.setSelectedSlot(other);
		use(p);
		anchor = null;
		timer = delay.getInt();
		restore();
	}

	private void use(LocalPlayer p) {
		mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(anchor).add(0, 0.5, 0), Direction.UP, anchor, false));
		p.swing(InteractionHand.MAIN_HAND);
	}

	private void remember(Inventory inv) {
		if (prevSlot < 0) prevSlot = inv.getSelectedSlot();
	}

	private void restore() {
		if (switchBack.get() && prevSlot >= 0 && mc.player != null) mc.player.getInventory().setSelectedSlot(prevSlot);
		prevSlot = -1;
	}

	@Override
	protected void onDisable() {
		anchor = null;
		restore();
	}

	@Override
	public void onWorldLeave() {
		anchor = null;
		prevSlot = -1;
	}
}
