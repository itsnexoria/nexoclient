package net.nexoria.client.modules;

import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/** Turn it on and your inventory sorts itself, one swap at a time, then it turns itself off. */
public class InvSort extends Module {
	private final ModeSetting by = mode("Sort By", "Category", "Category", "Name", "Count");
	private final BoolSetting includeHotbar = bool("Include Hotbar", false);
	private final BoolSetting sortContainer = bool("Sort Open Chest Instead", true);
	private final NumberSetting delay = num("Delay (ticks)", 2, 1, 20, 1);
	private final NumberSetting jitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final BoolSetting autoDisable = bool("Turn Off When Done", true);
	private int timer;
	private int swaps;

	public InvSort() {
		super("InvSort", "Sorts your inventory (by type, name or amount), then turns itself off.", Category.PLAYER);
	}

	@Override
	protected void onEnable() {
		timer = 0;
		swaps = 0;
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		AbstractContainerMenu menu = p.containerMenu;
		boolean container = sortContainer.get() && (menu instanceof ChestMenu || menu instanceof ShulkerBoxMenu);
		if (mc.gameMode == null || (menu != p.inventoryMenu && !container)) return;
		if (timer-- > 0) return;

		List<Integer> slots = new ArrayList<>(); // menu slot numbers being sorted
		if (container) {
			for (int i = 0; i < menu.slots.size() - 36; i++) slots.add(i);
		} else {
			for (int i = 9; i < 36; i++) slots.add(i);
			if (includeHotbar.get()) for (int i = 36; i < 45; i++) slots.add(i);
		}

		List<ItemStack> want = new ArrayList<>();
		for (int s : slots) {
			ItemStack st = menu.getSlot(s).getItem();
			if (!st.isEmpty()) want.add(st);
		}
		want.sort(comparator());

		// the target layout: sorted stacks first, empty slots at the end
		for (int i = 0; i < slots.size(); i++) {
			ItemStack target = i < want.size() ? want.get(i) : ItemStack.EMPTY;
			ItemStack have = menu.getSlot(slots.get(i)).getItem();
			if (same(have, target)) continue;
			for (int j = i + 1; j < slots.size(); j++) {
				ItemStack other = menu.getSlot(slots.get(j)).getItem();
				if (!same(other, target)) continue;
				swap(p, menu, slots.get(i), slots.get(j));
				timer = delay.getInt() + (jitter.getInt() > 0 ? Humanize.between(0, jitter.getInt()) : 0);
				swaps++;
				return;
			}
		}
		// nothing left to swap
		if (autoDisable.get()) setEnabled(false);
	}

	/** Two stacks count as the same if they hold the same item (amounts don't matter for the order). */
	private boolean same(ItemStack a, ItemStack b) {
		if (a.isEmpty() || b.isEmpty()) return a.isEmpty() && b.isEmpty();
		if (by.is("Count")) return ItemStack.matches(a, b); // here the amounts matter too
		return ItemStack.isSameItemSameComponents(a, b);
	}

	private void swap(LocalPlayer p, AbstractContainerMenu menu, int a, int b) {
		int id = menu.containerId;
		mc.gameMode.handleInventoryMouseClick(id, b, 0, ClickType.PICKUP, p);
		mc.gameMode.handleInventoryMouseClick(id, a, 0, ClickType.PICKUP, p);
		mc.gameMode.handleInventoryMouseClick(id, b, 0, ClickType.PICKUP, p);
	}

	private Comparator<ItemStack> comparator() {
		Comparator<ItemStack> byName = Comparator.comparing((ItemStack s) -> BuiltInRegistries.ITEM.getKey(s.getItem()).getPath());
		if (by.is("Name")) return byName;
		if (by.is("Count")) return Comparator.comparingInt((ItemStack s) -> -s.getCount()).thenComparing(byName);
		return Comparator.comparingInt(InvSort::categoryOf).thenComparing(byName);
	}

	/** Rough grouping: weapons, tools, armor, food, blocks, everything else. */
	private static int categoryOf(ItemStack s) {
		String id = BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();
		if (id.endsWith("_sword") || id.endsWith("_axe") || id.equals("bow") || id.equals("crossbow") || id.equals("trident") || id.equals("mace")) return 0;
		if (id.endsWith("_pickaxe") || id.endsWith("_shovel") || id.endsWith("_hoe") || id.equals("shears") || id.equals("fishing_rod")) return 1;
		if (id.endsWith("_helmet") || id.endsWith("_chestplate") || id.endsWith("_leggings") || id.endsWith("_boots") || id.equals("shield") || id.equals("elytra")) return 2;
		if (s.has(net.minecraft.core.component.DataComponents.FOOD)) return 3;
		if (s.getItem() instanceof BlockItem) return 4;
		return 5;
	}
}
