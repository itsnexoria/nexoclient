package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class AutoEat extends Module {
	private final NumberSetting hunger = num("Eat Below", 14, 1, 19, 1);
	private boolean eating;
	private int prevSlot = -1;

	public AutoEat() {
		super("AutoEat", "Eats food from your hotbar when hungry.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		Inventory inv = p.getInventory();
		int food = p.getFoodData().getFoodLevel();

		if (eating) {
			if (food >= 20 || !isFood(inv.getItem(inv.getSelectedSlot())) || mc.screen != null) {
				stop();
			} else {
				mc.options.keyUse.setDown(true);
			}
			return;
		}

		if (food > hunger.getInt() || mc.screen != null) return;
		for (int i = 0; i < 9; i++) {
			if (isFood(inv.getItem(i))) {
				prevSlot = inv.getSelectedSlot();
				inv.setSelectedSlot(i);
				eating = true;
				mc.options.keyUse.setDown(true);
				return;
			}
		}
	}

	private void stop() {
		mc.options.keyUse.setDown(false);
		if (mc.player != null && prevSlot >= 0) mc.player.getInventory().setSelectedSlot(prevSlot);
		prevSlot = -1;
		eating = false;
	}

	@Override
	protected void onDisable() {
		if (eating) stop();
	}

	private static boolean isFood(ItemStack s) {
		if (s.isEmpty() || !s.has(DataComponents.FOOD)) return false;
		return !(s.is(Items.ROTTEN_FLESH) || s.is(Items.SPIDER_EYE) || s.is(Items.POISONOUS_POTATO)
			|| s.is(Items.PUFFERFISH) || s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE));
	}
}
