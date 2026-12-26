package net.nexoria.client.core;

import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * A rough "is this worth raiding" score for a stack or a whole container. Not tuned to any one server's
 * economy - it is relative ranking for ESP brightness and BaseFinder/StorageEsp sorting, not a currency value.
 */
public final class ItemValue {
	private static final Map<net.minecraft.world.item.Item, Integer> WEIGHTS = Map.ofEntries(
		Map.entry(Items.NETHERITE_INGOT, 40), Map.entry(Items.NETHERITE_BLOCK, 360),
		Map.entry(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, 25),
		Map.entry(Items.DIAMOND, 10), Map.entry(Items.DIAMOND_BLOCK, 90),
		Map.entry(Items.TOTEM_OF_UNDYING, 30), Map.entry(Items.ELYTRA, 35),
		Map.entry(Items.SHULKER_SHELL, 20), Map.entry(Items.ENCHANTED_GOLDEN_APPLE, 25),
		Map.entry(Items.NETHER_STAR, 50), Map.entry(Items.DRAGON_EGG, 200), Map.entry(Items.BEACON, 45),
		Map.entry(Items.EMERALD, 4), Map.entry(Items.EMERALD_BLOCK, 36), Map.entry(Items.GOLD_INGOT, 2),
		Map.entry(Items.ANCIENT_DEBRIS, 30), Map.entry(Items.TRIDENT, 18), Map.entry(Items.END_CRYSTAL, 6),
		Map.entry(Items.EXPERIENCE_BOTTLE, 1));

	private ItemValue() {}

	public static int of(ItemStack stack) {
		if (stack.isEmpty()) return 0;
		int base = WEIGHTS.getOrDefault(stack.getItem(), 0);
		// a bare weighted item isn't why a chest is worth opening - gear is worth more once it's actually enchanted
		int ench = 0;
		var enchantments = stack.getEnchantments();
		for (var e : enchantments.entrySet()) {
			boolean treasure = e.getKey().is(net.minecraft.tags.EnchantmentTags.TREASURE) || e.getKey().is(Enchantments.MENDING);
			ench += (treasure ? 6 : 2) * e.getIntValue();
		}
		return (base + ench) * stack.getCount();
	}

	public static int of(Container c) {
		int total = 0;
		for (int i = 0; i < c.getContainerSize(); i++) total += of(c.getItem(i));
		return total;
	}
}
