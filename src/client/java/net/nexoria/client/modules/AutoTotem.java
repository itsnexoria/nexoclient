package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class AutoTotem extends Module {
	private final ModeSetting mode = mode("Mode", "Offhand", "Offhand", "Hotbar");
	private final NumberSetting hotbarSlot = num("Hotbar Slot", 9, 1, 9, 1);
	private final NumberSetting health = num("Equip Below Health", 20, 1, 20, 1);
	private final NumberSetting delay = num("Delay (ticks)", 1, 0, 10, 1);
	private int timer;

	public AutoTotem() {
		super("AutoTotem", "Keeps a Totem of Undying in your offhand (or a hotbar slot).", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || p.containerMenu != p.inventoryMenu) return;

		if (mode.is("Hotbar")) {
			int target = hotbarSlot.getInt() - 1;
			Inventory inv = p.getInventory();
			if (inv.getItem(target).is(Items.TOTEM_OF_UNDYING)) return;
			if (!ready()) return;
			for (int i = 9; i <= 44; i++) {
				if (i == 36 + target) continue;
				if (p.inventoryMenu.slots.get(i).getItem().is(Items.TOTEM_OF_UNDYING)) {
					// SWAP with button = hotbar index puts it into that hotbar slot
					mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, i, target, ClickType.SWAP, p);
					timer = 0;
					return;
				}
			}
			return;
		}

		if (p.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
			timer = 0;
			return;
		}
		if (p.getHealth() + p.getAbsorptionAmount() > health.get()) return;
		if (!ready()) return;

		for (int i = 9; i <= 44; i++) { // 9-35 main inventory, 36-44 hotbar
			if (p.inventoryMenu.slots.get(i).getItem().is(Items.TOTEM_OF_UNDYING)) {
				mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, i, 40, ClickType.SWAP, p); // 40 = offhand
				timer = 0;
				return;
			}
		}
	}

	private boolean ready() {
		if (timer < delay.getInt()) {
			timer++;
			return false;
		}
		return true;
	}
}
