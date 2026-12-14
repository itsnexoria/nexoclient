package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

public class Scaffold extends Module {
	public Scaffold() {
		super("Scaffold", "Places blocks under your feet while you walk.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null) return;

		BlockPos below = BlockPos.containing(p.getX(), p.getY() - 1.0, p.getZ());
		if (!mc.level.getBlockState(below).canBeReplaced()) return;

		Inventory inv = p.getInventory();
		int slot = -1;
		for (int i = 0; i < 9; i++) {
			ItemStack s = inv.getItem(i);
			if (!s.isEmpty() && s.getItem() instanceof BlockItem) {
				slot = i;
				break;
			}
		}
		if (slot == -1) return;

		for (Direction d : Direction.values()) {
			BlockPos neighbor = below.relative(d);
			if (mc.level.getBlockState(neighbor).canBeReplaced()) continue;

			Direction face = d.getOpposite();
			Vec3 hitPos = Vec3.atCenterOf(neighbor).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
			BlockHitResult hit = new BlockHitResult(hitPos, face, neighbor, false);

			int prev = inv.getSelectedSlot();
			inv.setSelectedSlot(slot);
			mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, hit);
			p.swing(InteractionHand.MAIN_HAND);
			inv.setSelectedSlot(prev);
			return;
		}
	}
}
