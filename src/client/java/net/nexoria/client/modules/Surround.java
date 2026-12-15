package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Placer;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Places blocks on the four sides of your feet (obsidian by default). */
public class Surround extends Module {
	private final BoolSetting obsidianOnly = bool("Obsidian Only", true);
	private final NumberSetting perTick = num("Blocks/Tick", 2, 1, 4, 1);
	private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

	public Surround() {
		super("Surround", "Surrounds your feet with blocks to block crystal damage.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.screen != null || !p.onGround()) return;

		int slot = obsidianOnly.get()
			? Placer.findHotbar(s -> s.is(Items.OBSIDIAN))
			: Placer.findHotbar(s -> s.getItem() instanceof BlockItem);
		if (slot == -1) return;

		BlockPos feet = p.blockPosition();
		int placed = 0;
		for (int[] d : SIDES) {
			if (placed >= perTick.getInt()) break;
			BlockPos pos = feet.offset(d[0], 0, d[1]);
			if (Placer.place(pos, slot)) placed++;
		}
	}
}
