package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.UserLists;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Runs a brewing stand for you. Keep water bottles and blaze powder in your inventory, put the ingredient you want
 * on the list with .brew add <item>, and open the stand: it fuels it, fills the bottles and adds the ingredient,
 * then takes the finished potions out.
 */
public class AutoBrew extends Module {
	private static final int BOTTLE_0 = 0;
	private static final int INGREDIENT = 3;
	private static final int FUEL = 4;
	private static final int FIRST_INVENTORY = 5;

	private final NumberSetting delay = num("Delay (ticks)", 3, 1, 40, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final BoolSetting addFuel = bool("Add Blaze Powder", true);
	private final BoolSetting collect = bool("Take Finished Potions", true);
	private final BoolSetting turnOff = bool("Turn Off After Collecting", true);

	private int timer;
	private boolean started;

	public AutoBrew() {
		super("AutoBrew", "Fuels, fills and runs a brewing stand when you open it. Ingredient: .brew add <item>.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || !(p.containerMenu instanceof BrewingStandMenu menu)) {
			started = false;
			return;
		}
		if (timer-- > 0) return;
		timer = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);

		if (addFuel.get() && menu.getSlot(FUEL).getItem().isEmpty() && quickMove(p, menu, s -> s.is(Items.BLAZE_POWDER))) return;

		boolean bottlesFull = true;
		for (int b = 0; b < 3; b++) {
			if (menu.getSlot(BOTTLE_0 + b).getItem().isEmpty()) {
				bottlesFull = false;
				if (quickMove(p, menu, s -> s.is(Items.POTION))) return;
			}
		}

		// the ingredient is used up when a brew finishes, so an empty slot after we loaded it means it's done
		if (menu.getSlot(INGREDIENT).getItem().isEmpty()) {
			if (started && collect.get()) {
				for (int b = 0; b < 3; b++) {
					if (!menu.getSlot(BOTTLE_0 + b).getItem().isEmpty()) {
						mc.gameMode.handleInventoryMouseClick(menu.containerId, BOTTLE_0 + b, 0, ClickType.QUICK_MOVE, p);
						return;
					}
				}
				started = false;
				if (turnOff.get()) setEnabled(false);
				return;
			}
			if (bottlesFull && quickMove(p, menu, s -> UserLists.hasItem(UserLists.BREW, s))) started = true;
		}
	}

	/** Shift-clicks the first inventory stack matching the test; false if there was none. */
	private boolean quickMove(LocalPlayer p, BrewingStandMenu menu, java.util.function.Predicate<ItemStack> test) {
		for (int i = FIRST_INVENTORY; i < menu.slots.size(); i++) {
			if (test.test(menu.getSlot(i).getItem())) {
				mc.gameMode.handleInventoryMouseClick(menu.containerId, i, 0, ClickType.QUICK_MOVE, p);
				return true;
			}
		}
		return false;
	}

	@Override
	protected void onDisable() {
		started = false;
	}
}
