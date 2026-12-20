package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/** Open an enchanting table and it loads lapis and an item, picks the option, and takes the result. */
public class AutoEnchant extends Module {
	private final ModeSetting option = mode("Enchant Option", "Best Affordable", "Best Affordable", "Top (Level 1)", "Middle (Level 2)", "Bottom (Level 3)");
	private final NumberSetting delay = num("Delay (ticks)", 3, 1, 40, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final BoolSetting repeat = bool("Keep Going With More Items", true);
	private int timer;

	public AutoEnchant() {
		super("AutoEnchant", "Handles the enchanting table: loads lapis and an item, picks an option, takes the result.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || !(p.containerMenu instanceof EnchantmentMenu menu)) return;
		if (timer-- > 0) return;
		timer = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);

		ItemStack item = menu.getSlot(0).getItem();
		ItemStack lapis = menu.getSlot(1).getItem();

		// the enchanted item is ready: take it out, and optionally load the next one
		if (!item.isEmpty() && item.isEnchanted()) {
			mc.gameMode.handleInventoryMouseClick(menu.containerId, 0, 0, ClickType.QUICK_MOVE, p);
			if (!repeat.get()) setEnabled(false);
			return;
		}
		if (item.isEmpty()) {
			for (int i = 2; i < menu.slots.size(); i++) {
				ItemStack s = menu.getSlot(i).getItem();
				if (!s.isEmpty() && s.isEnchantable() && !s.isEnchanted()) {
					mc.gameMode.handleInventoryMouseClick(menu.containerId, i, 0, ClickType.QUICK_MOVE, p);
					return;
				}
			}
			return;
		}
		if (lapis.isEmpty()) {
			for (int i = 2; i < menu.slots.size(); i++) {
				if (menu.getSlot(i).getItem().is(Items.LAPIS_LAZULI)) {
					mc.gameMode.handleInventoryMouseClick(menu.containerId, i, 0, ClickType.QUICK_MOVE, p);
					return;
				}
			}
			return;
		}

		int pick = -1;
		int levels = p.experienceLevel;
		boolean creative = p.getAbilities().instabuild;
		for (int i = 2; i >= 0; i--) {
			if (option.is("Top (Level 1)") && i != 0) continue;
			if (option.is("Middle (Level 2)") && i != 1) continue;
			if (option.is("Bottom (Level 3)") && i != 2) continue;
			int cost = menu.costs[i];
			boolean enoughLapis = creative || lapis.getCount() >= i + 1;
			boolean enoughLevels = creative || levels >= Math.max(cost, i + 1);
			if (cost > 0 && enoughLapis && enoughLevels) {
				pick = i;
				break; // highest first, so "Best Affordable" gets the strongest one you can pay for
			}
		}
		if (pick >= 0) mc.gameMode.handleInventoryButtonClick(menu.containerId, pick);
	}
}
