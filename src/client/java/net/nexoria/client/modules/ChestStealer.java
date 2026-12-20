package net.nexoria.client.modules;

import net.nexoria.client.core.UserLists;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class ChestStealer extends Module {
	private final ModeSetting filter = mode("Filter", "All", "All", "Valuables", "Gear", "No Junk", "My List");
	private final NumberSetting perTick = num("Items/Tick", 2, 1, 27, 1);
	private final NumberSetting delay = num("Delay (ticks)", 0, 0, 20, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final BoolSetting randomOrder = bool("Random Order", false);
	private final BoolSetting autoClose = bool("Auto Close", false);
	private final NumberSetting closeDelay = num("Close Delay (ticks)", 3, 0, 20, 1);
	private int timer;
	private int backoff;
	private int extra;
	private int closing = -1;

	public ChestStealer() {
		super("ChestStealer", "Grabs everything (or just what you want) from an opened chest.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		AbstractContainerMenu menu = p.containerMenu;
		if (mc.gameMode == null || !(menu instanceof ChestMenu || menu instanceof ShulkerBoxMenu)) {
			timer = 0;
			backoff = 0;
			closing = -1;
			return;
		}
		if (closing >= 0) {
			if (closing-- == 0) {
				p.closeContainer();
				closing = -1;
			}
			return;
		}
		if (backoff > 0) {
			backoff--;
			return;
		}
		if (timer < delay.getInt() + extra) {
			timer++;
			return;
		}
		timer = 0;
		extra = delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0;

		int size = menu.slots.size() - 36; // everything before the player's own 36 slots
		List<Integer> slots = new ArrayList<>();
		for (int i = 0; i < size; i++) {
			ItemStack st = menu.getSlot(i).getItem();
			if (!st.isEmpty() && wanted(st)) slots.add(i);
		}
		if (slots.isEmpty()) {
			if (autoClose.get()) closing = closeDelay.getInt();
			return;
		}
		if (randomOrder.get()) Collections.shuffle(slots);

		int moved = 0;
		for (int i : slots) {
			if (moved >= perTick.getInt()) break;
			ItemStack before = menu.getSlot(i).getItem().copy();
			mc.gameMode.handleInventoryMouseClick(menu.containerId, i, 0, ClickType.QUICK_MOVE, p);
			if (ItemStack.matches(before, menu.getSlot(i).getItem())) {
				// nothing moved: inventory is full. Stop and retry later instead of spamming click packets every tick.
				backoff = 40;
				if (autoClose.get()) closing = closeDelay.getInt();
				return;
			}
			moved++;
		}
	}

	private boolean wanted(ItemStack st) {
		if (filter.is("All")) return true;
		if (filter.is("My List")) return UserLists.hasItem(UserLists.LOOT, st);
		String id = BuiltInRegistries.ITEM.getKey(st.getItem()).getPath();
		boolean junk = id.equals("rotten_flesh") || id.equals("spider_eye") || id.equals("poisonous_potato") || id.equals("dirt")
			|| id.equals("cobblestone") || id.equals("gravel") || id.equals("sand") || id.equals("netherrack") || id.equals("stick") || id.equals("string");
		if (filter.is("No Junk")) return !junk;
		if (filter.is("Valuables")) {
			return id.contains("diamond") || id.contains("netherite") || id.contains("emerald") || id.contains("gold") || id.contains("totem")
				|| id.contains("elytra") || id.contains("ancient_debris") || id.contains("shulker") || id.contains("beacon") || id.contains("nether_star")
				|| id.contains("enchanted") || id.contains("trident") || id.contains("mace") || id.contains("heart_of_the_sea") || st.isEnchanted();
		}
		// Gear
		return id.endsWith("_sword") || id.endsWith("_axe") || id.endsWith("_pickaxe") || id.endsWith("_shovel") || id.endsWith("_hoe")
			|| id.endsWith("_helmet") || id.endsWith("_chestplate") || id.endsWith("_leggings") || id.endsWith("_boots")
			|| id.equals("bow") || id.equals("crossbow") || id.equals("shield") || id.equals("trident") || id.equals("elytra") || id.equals("mace");
	}

	@Override
	public void onWorldLeave() {
		closing = -1;
		backoff = 0;
	}
}
