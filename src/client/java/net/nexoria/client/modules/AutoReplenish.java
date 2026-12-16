package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class AutoReplenish extends Module {
	private final NumberSetting threshold = num("Refill Below", 16, 1, 63, 1);
	private final NumberSetting delay = num("Delay (ticks)", 4, 1, 40, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final BoolSetting refillEmpty = bool("Refill Emptied Slots", true);
	private final BoolSetting onlyBlocks = bool("Only Blocks", false);
	private final BoolSetting pauseCombat = bool("Pause In Combat", false);
	private final ItemStack[] lastSeen = new ItemStack[9];
	private int timer;

	public AutoReplenish() {
		super("AutoReplenish", "Refills low hotbar stacks from your inventory.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		Inventory inv = p.getInventory();
		// remember what each hotbar slot held, so an emptied slot can be refilled with the same thing
		ItemStack[] before = new ItemStack[9];
		for (int h = 0; h < 9; h++) {
			before[h] = lastSeen[h];
			ItemStack now = inv.getItem(h);
			if (!now.isEmpty()) lastSeen[h] = now.copy();
		}
		if (mc.gameMode == null || mc.screen != null || p.containerMenu != p.inventoryMenu) return;
		if (pauseCombat.get() && KillAura.lastTarget != null) return;
		if (timer-- > 0) return;

		for (int h = 0; h < 9; h++) {
			ItemStack hot = inv.getItem(h);
			if (hot.isEmpty()) {
				if (refillEmpty.get() && before[h] != null && !before[h].isEmpty() && tryFill(p, inv, h, before[h])) return;
				continue;
			}
			if (onlyBlocks.get() && !(hot.getItem() instanceof BlockItem)) continue;
			if (!hot.isStackable() || hot.getCount() > threshold.getInt() || hot.getCount() >= hot.getMaxStackSize()) continue;
			for (int i = 9; i < 36; i++) {
				ItemStack st = inv.getItem(i);
				if (!st.isEmpty() && ItemStack.isSameItemSameComponents(hot, st)) {
					// shift-click from the main inventory merges into the matching hotbar stack
					mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, i, 0, ClickType.QUICK_MOVE, p);
					rearm();
					return;
				}
			}
		}
	}

	private boolean tryFill(LocalPlayer p, Inventory inv, int hotbar, ItemStack like) {
		if (onlyBlocks.get() && !(like.getItem() instanceof BlockItem)) return false;
		for (int i = 9; i < 36; i++) {
			ItemStack st = inv.getItem(i);
			if (!st.isEmpty() && ItemStack.isSameItemSameComponents(like, st)) {
				mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, i, hotbar, ClickType.SWAP, p);
				rearm();
				return true;
			}
		}
		return false;
	}

	private void rearm() {
		timer = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);
	}

	@Override
	public void onWorldLeave() {
		for (int i = 0; i < 9; i++) lastSeen[i] = null;
	}
}
