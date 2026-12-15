package net.nexoria.client.core;

import java.util.function.Predicate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Shared "place a block here" helper for Surround, AutoTrap, etc. */
public final class Placer {
	private Placer() {}

	public static int findHotbar(Predicate<ItemStack> pred) {
		Inventory inv = Minecraft.getInstance().player.getInventory();
		for (int i = 0; i < 9; i++) {
			ItemStack s = inv.getItem(i);
			if (!s.isEmpty() && pred.test(s)) return i;
		}
		return -1;
	}

	/** Places the block from hotbar `slot` at `pos` by clicking an adjacent solid block. Returns true if a placement was sent. */
	public static boolean place(BlockPos pos, int slot) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || slot < 0) return false;
		if (!mc.level.getBlockState(pos).canBeReplaced()) return false;

		for (Direction d : Direction.values()) {
			BlockPos n = pos.relative(d);
			BlockState ns = mc.level.getBlockState(n);
			if (ns.isAir() || ns.canBeReplaced()) continue;

			Direction face = d.getOpposite();
			Vec3 hit = Vec3.atCenterOf(n).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
			Inventory inv = p.getInventory();
			int prev = inv.getSelectedSlot();
			inv.setSelectedSlot(slot);
			mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, new BlockHitResult(hit, face, n, false));
			p.swing(InteractionHand.MAIN_HAND);
			inv.setSelectedSlot(prev);
			return true;
		}
		return false;
	}

	public static boolean inReach(BlockPos pos, double reach) {
		Minecraft mc = Minecraft.getInstance();
		return Vec3.atCenterOf(pos).distanceToSqr(mc.player.getEyePosition()) <= reach * reach;
	}
}
