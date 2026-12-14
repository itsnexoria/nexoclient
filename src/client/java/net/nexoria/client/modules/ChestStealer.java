package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class ChestStealer extends Module {
	private final NumberSetting perTick = num("Items/Tick", 2, 1, 9, 1);
	private final NumberSetting delay = num("Delay (ticks)", 0, 0, 10, 1);
	private int timer;

	public ChestStealer() {
		super("ChestStealer", "Grabs everything from an opened chest.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || !(p.containerMenu instanceof ChestMenu menu)) {
			timer = 0;
			return;
		}
		if (timer < delay.getInt()) {
			timer++;
			return;
		}
		timer = 0;

		int size = menu.getRowCount() * 9;
		int moved = 0;
		for (int i = 0; i < size && moved < perTick.getInt(); i++) {
			if (menu.getSlot(i).hasItem()) {
				mc.gameMode.handleInventoryMouseClick(menu.containerId, i, 0, ClickType.QUICK_MOVE, p);
				moved++;
			}
		}
	}
}
