package net.nexoria.client.modules;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Drops junk from your inventory (pick which groups below). Hotbar and armor are never touched. */
public class InventoryCleaner extends Module {
	private final BoolSetting stone = bool("Cobble/Stone/Deepslate", true);
	private final BoolSetting stoneTypes = bool("Andesite/Diorite/Granite", true);
	private final BoolSetting dirt = bool("Dirt/Gravel/Sand", false);
	private final BoolSetting rotten = bool("Rotten Flesh/Spider Eye", true);
	private final BoolSetting potato = bool("Poisonous Potato", true);
	private final BoolSetting netherrack = bool("Netherrack", false);
	private final BoolSetting seeds = bool("Seeds", false);
	private final BoolSetting mobDrops = bool("Bones/Feathers/String", false);
	private final BoolSetting pauseCombat = bool("Pause In Combat", true);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final NumberSetting delay = num("Delay (ticks)", 3, 1, 40, 1);
	private int timer;

	public InventoryCleaner() {
		super("InventoryCleaner", "Throws away junk items from your main inventory.", Category.PLAYER);
	}

	private Set<Item> junk() {
		Set<Item> s = new HashSet<>();
		if (stone.get()) {
			s.add(Items.COBBLESTONE);
			s.add(Items.COBBLED_DEEPSLATE);
			s.add(Items.STONE);
		}
		if (stoneTypes.get()) {
			s.add(Items.ANDESITE);
			s.add(Items.DIORITE);
			s.add(Items.GRANITE);
		}
		if (dirt.get()) {
			s.add(Items.DIRT);
			s.add(Items.GRAVEL);
			s.add(Items.SAND);
		}
		if (rotten.get()) {
			s.add(Items.ROTTEN_FLESH);
			s.add(Items.SPIDER_EYE);
		}
		if (potato.get()) s.add(Items.POISONOUS_POTATO);
		if (netherrack.get()) s.add(Items.NETHERRACK);
		if (seeds.get()) {
			s.add(Items.WHEAT_SEEDS);
			s.add(Items.BEETROOT_SEEDS);
			s.add(Items.MELON_SEEDS);
			s.add(Items.PUMPKIN_SEEDS);
		}
		if (mobDrops.get()) {
			s.add(Items.BONE);
			s.add(Items.FEATHER);
			s.add(Items.STRING);
		}
		return s;
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null || p.containerMenu != p.inventoryMenu) return;
		if (pauseCombat.get() && KillAura.lastTarget != null) return;
		if (timer-- > 0) return;

		Set<Item> junk = junk();
		for (int i = 9; i < 36; i++) { // main inventory only (menu slots 9..35)
			ItemStack st = p.inventoryMenu.slots.get(i).getItem();
			if (!st.isEmpty() && junk.contains(st.getItem())) {
				mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, i, 1, ClickType.THROW, p); // button 1 = whole stack
				timer = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);
				return;
			}
		}
	}
}
