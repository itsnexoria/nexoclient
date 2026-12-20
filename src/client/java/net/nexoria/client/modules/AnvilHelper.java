package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Commands;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/** Open an anvil and it combines items for you: two of the same item, or an item plus an enchanted book. */
public class AnvilHelper extends Module {
	private final ModeSetting mode = mode("Combine", "Item + Enchanted Book", "Item + Enchanted Book", "Two Of The Same Item");
	private final NumberSetting maxCost = num("Max Level Cost", 30, 1, 39, 1);
	private final NumberSetting delay = num("Delay (ticks)", 3, 1, 40, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final BoolSetting stopWhenDone = bool("Turn Off When Nothing Left", false);
	private int timer;
	private boolean warned;

	public AnvilHelper() {
		super("AnvilHelper", "Combines items in an anvil for you (item + book, or two of the same).", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || !(p.containerMenu instanceof AnvilMenu menu)) {
			warned = false;
			return;
		}
		if (timer-- > 0) return;
		timer = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);

		ItemStack out = menu.getSlot(2).getItem();
		if (!out.isEmpty()) {
			int cost = menu.getCost();
			boolean affordable = p.getAbilities().instabuild || (cost <= maxCost.getInt() && cost <= p.experienceLevel);
			if (affordable) {
				mc.gameMode.handleInventoryMouseClick(menu.containerId, 2, 0, ClickType.QUICK_MOVE, p);
				warned = false;
			} else if (!warned) {
				warned = true;
				Commands.say("AnvilHelper: this costs " + cost + " levels (your limit is " + maxCost.getInt() + ", you have " + p.experienceLevel + ").");
			}
			return;
		}
		if (!menu.getSlot(0).getItem().isEmpty() || !menu.getSlot(1).getItem().isEmpty()) return; // inputs loaded, waiting for the result

		int first = -1;
		int second = -1;
		if (mode.is("Two Of The Same Item")) {
			outer:
			for (int i = 3; i < menu.slots.size(); i++) {
				ItemStack a = menu.getSlot(i).getItem();
				if (a.isEmpty() || a.getMaxStackSize() != 1) continue;
				for (int j = i + 1; j < menu.slots.size(); j++) {
					ItemStack b = menu.getSlot(j).getItem();
					if (ItemStack.isSameItem(a, b)) {
						first = i;
						second = j;
						break outer;
					}
				}
			}
		} else {
			for (int i = 3; i < menu.slots.size(); i++) {
				ItemStack s = menu.getSlot(i).getItem();
				if (first < 0 && !s.is(Items.ENCHANTED_BOOK) && !s.isEmpty() && (s.isEnchantable() || s.isDamageableItem())) first = i;
				if (second < 0 && s.is(Items.ENCHANTED_BOOK)) second = i;
			}
		}
		if (first < 0 || second < 0) {
			if (stopWhenDone.get()) setEnabled(false);
			return;
		}
		// shift-click fills the first free input: the first item goes to slot 0, the next to slot 1
		mc.gameMode.handleInventoryMouseClick(menu.containerId, first, 0, ClickType.QUICK_MOVE, p);
		mc.gameMode.handleInventoryMouseClick(menu.containerId, second, 0, ClickType.QUICK_MOVE, p);
	}
}
