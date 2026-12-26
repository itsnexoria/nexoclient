package net.nexoria.client.core;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.Block;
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
		if (p == null || mc.level == null || mc.gameMode == null || slot < 0) return false;
		if (!mc.level.getBlockState(pos).canBeReplaced()) return false;

		// Only build against plain blocks: clicking a chest, door, button and so on opens or toggles it instead of placing.
		for (Direction d : Direction.values()) {
			BlockPos n = pos.relative(d);
			BlockState ns = mc.level.getBlockState(n);
			if (ns.isAir() || ns.canBeReplaced() || interactive(ns)) continue;

			Direction face = d.getOpposite();
			Vec3 hit = Vec3.atCenterOf(n).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
			Inventory inv = p.getInventory();
			int prev = inv.getSelectedSlot();
			inv.setSelectedSlot(slot);
			InteractionResult result = mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, new BlockHitResult(hit, face, n, false));
			if (result.consumesAction()) p.swing(InteractionHand.MAIN_HAND);
			inv.setSelectedSlot(prev);
			return result.consumesAction(); // false = nothing was placed, so callers try again
		}
		return false;
	}

	/** Blocks that react to a right-click instead of letting you build against them. */
	private static boolean interactive(BlockState s) {
		Block b = s.getBlock();
		return b instanceof BaseEntityBlock || b instanceof CraftingTableBlock || b instanceof DoorBlock || b instanceof TrapDoorBlock
			|| b instanceof FenceGateBlock || b instanceof ButtonBlock || b instanceof LeverBlock || b instanceof BedBlock
			|| b instanceof AnvilBlock || b instanceof NoteBlock || b instanceof DiodeBlock;
	}

	public static boolean inReach(BlockPos pos, double reach) {
		Minecraft mc = Minecraft.getInstance();
		return Vec3.atCenterOf(pos).distanceToSqr(mc.player.getEyePosition()) <= reach * reach;
	}
}
