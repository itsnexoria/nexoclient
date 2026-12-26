package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.ModuleManager;
import net.nexoria.client.gui.Notifications;

/** One press swaps between elytra and chestplate. Bind it to a key. */
public class ElytraSwap extends Module {
	public ElytraSwap() {
		super("ElytraSwap", "Swaps your chestplate for an elytra and back, then turns itself off.", Category.MOVEMENT);
	}

	@Override
	protected void onEnable() {
		swap();
		setEnabled(false);
	}

	private void swap() {
		LocalPlayer p = mc.player;
		if (p == null || mc.gameMode == null || p.containerMenu != p.inventoryMenu) return;
		boolean wearing = p.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA);
		for (int i = 9; i <= 44; i++) {
			ItemStack st = p.inventoryMenu.slots.get(i).getItem();
			boolean match = wearing ? BuiltInRegistries.ITEM.getKey(st.getItem()).getPath().endsWith("_chestplate") : st.is(Items.ELYTRA);
			if (!match) continue;
			// AutoArmor would put the old piece straight back on
			Module armor = ModuleManager.get("AutoArmor");
			if (armor != null) armor.setEnabled(false);
			click(p, i);
			click(p, 6); // chest armor slot
			click(p, i);
			return;
		}
		Notifications.push(wearing ? "No chestplate to swap to" : "No elytra to swap to", 0xFFFF5566);
	}

	private void click(LocalPlayer p, int slot) {
		mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, slot, 0, ClickType.PICKUP, p);
	}
}
