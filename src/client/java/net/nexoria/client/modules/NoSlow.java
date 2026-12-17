package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;

public class NoSlow extends Module {
	public static NoSlow INSTANCE;

	private final BoolSetting eating = bool("Eating/Drinking", true);
	private final BoolSetting blocking = bool("Blocking (Shield)", true);
	private final BoolSetting ranged = bool("Bows/Crossbows/Tridents", true);
	private final BoolSetting other = bool("Other Items", true);

	public NoSlow() {
		super("NoSlow", "No slowdown while eating, blocking or drawing a bow.", Category.MOVEMENT);
		INSTANCE = this;
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}

	/** Whether the item the player is using right now should be exempt from the slowdown. */
	public static boolean applies(LocalPlayer p) {
		NoSlow n = INSTANCE;
		if (n == null || !n.isEnabled()) return false;
		ItemStack s = p.getUseItem();
		if (s.has(DataComponents.FOOD) || s.has(DataComponents.CONSUMABLE)) return n.eating.get();
		if (s.is(Items.SHIELD)) return n.blocking.get();
		if (s.is(Items.BOW) || s.is(Items.CROSSBOW) || s.is(Items.TRIDENT)) return n.ranged.get();
		return n.other.get();
	}
}
