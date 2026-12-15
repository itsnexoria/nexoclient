package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

/** Refills hotbar stacks (blocks, food, arrows...) from your main inventory when they run low. */
public class AutoReplenish extends Module {
	private final NumberSetting threshold = num("Refill Below", 16, 1, 63, 1);
	private final NumberSetting delay = num("Delay (ticks)", 4, 1, 20, 1);
	private int timer;

	public AutoReplenish() {
		super("AutoReplenish", "Refills low hotbar stacks from your inventory.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null || p.containerMenu != p.inventoryMenu) return;
		if (timer-- > 0) return;

		Inventory inv = p.getInventory();
		for (int h = 0; h < 9; h++) {
			ItemStack hot = inv.getItem(h);
			if (hot.isEmpty() || !hot.isStackable() || hot.getCount() > threshold.getInt() || hot.getCount() >= hot.getMaxStackSize()) continue;
			for (int i = 9; i < 36; i++) {
				ItemStack st = inv.getItem(i);
				if (!st.isEmpty() && ItemStack.isSameItemSameComponents(hot, st)) {
					// shift-click from the main inventory merges into the matching hotbar stack
					mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, i, 0, ClickType.QUICK_MOVE, p);
					timer = delay.getInt();
					return;
				}
			}
		}
	}
}
