package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Module;
import net.nexoria.client.mixin.MinecraftAccessor;
import net.nexoria.client.setting.BoolSetting;

public class FastPlace extends Module {
	private final BoolSetting blocks = bool("Blocks", true);
	private final BoolSetting throwables = bool("Throwables", true);
	private final BoolSetting other = bool("Everything Else", true);

	public FastPlace() {
		super("FastPlace", "No delay between placing/using items.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		if (mc.screen != null) return;
		ItemStack held = mc.player.getMainHandItem();
		boolean isBlock = held.getItem() instanceof BlockItem;
		boolean isThrow = held.is(Items.ENDER_PEARL) || held.is(Items.SNOWBALL) || held.is(Items.EGG)
			|| held.is(Items.EXPERIENCE_BOTTLE) || held.is(Items.SPLASH_POTION) || held.is(Items.LINGERING_POTION)
			|| held.is(Items.WIND_CHARGE);
		boolean allowed = isBlock ? blocks.get() : isThrow ? throwables.get() : other.get();
		if (allowed && mc instanceof MinecraftAccessor acc) acc.nexo$setRightClickDelay(0);
	}
}
