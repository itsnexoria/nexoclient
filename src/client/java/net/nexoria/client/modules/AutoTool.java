package net.nexoria.client.modules;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

public class AutoTool extends Module {
	public AutoTool() {
		super("AutoTool", "Switches to the fastest hotbar tool for the block you are mining.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		if (mc.screen != null || !mc.options.keyAttack.isDown()) return;
		if (!(mc.hitResult instanceof BlockHitResult hit)) return;

		BlockState state = mc.level.getBlockState(hit.getBlockPos());
		if (state.isAir()) return;

		Inventory inv = mc.player.getInventory();
		int best = inv.getSelectedSlot();
		float bestSpeed = inv.getItem(best).getDestroySpeed(state);
		for (int i = 0; i < 9; i++) {
			ItemStack s = inv.getItem(i);
			float speed = s.getDestroySpeed(state);
			if (speed > bestSpeed) {
				bestSpeed = speed;
				best = i;
			}
		}
		if (best != inv.getSelectedSlot()) inv.setSelectedSlot(best);
	}
}
