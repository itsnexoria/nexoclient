package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class AutoTotem extends Module {
	private final NumberSetting delay = num("Delay (ticks)", 1, 0, 10, 1);
	private int timer;

	public AutoTotem() {
		super("AutoTotem", "Keeps a Totem of Undying in your offhand.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null) return;
		if (p.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
			timer = 0;
			return;
		}
		if (p.containerMenu != p.inventoryMenu) return; // another container is open

		if (timer < delay.getInt()) {
			timer++;
			return;
		}

		// inventoryMenu slots: 9-35 = main inventory, 36-44 = hotbar
		for (int i = 9; i <= 44; i++) {
			if (p.inventoryMenu.slots.get(i).getItem().is(Items.TOTEM_OF_UNDYING)) {
				// button 40 = swap with offhand
				mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, i, 40, ClickType.SWAP, p);
				timer = 0;
				return;
			}
		}
	}
}
