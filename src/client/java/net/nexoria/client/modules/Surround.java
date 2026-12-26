package net.nexoria.client.modules;

import net.nexoria.client.core.Humanize;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Placer;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class Surround extends Module {
	private final BoolSetting obsidianOnly = bool("Obsidian Only", true);
	private final NumberSetting perTick = num("Blocks/Tick", 2, 1, 8, 1);
	private final NumberSetting layers = num("Layers", 1, 1, 2, 1);
	private final BoolSetting diagonals = bool("Diagonals", false);
	private final BoolSetting floor = bool("Floor", false);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final NumberSetting delay = num("Delay (ticks)", 0, 0, 10, 1);
	private final BoolSetting disableWhenDone = bool("Disable When Done", false);
	private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
	private static final int[][] CORNERS = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
	private int wait;

	public Surround() {
		super("Surround", "Surrounds your feet with blocks to block crystal damage.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.screen != null || !p.onGround()) return;
		if (wait > 0) {
			wait--;
			return;
		}

		int slot = obsidianOnly.get()
			? Placer.findHotbar(s -> s.is(Items.OBSIDIAN))
			: Placer.findHotbar(s -> s.getItem() instanceof BlockItem);
		if (slot == -1) return;

		BlockPos feet = p.blockPosition();
		int placed = 0;
		boolean anyMissing = false;
		if (floor.get()) {
			BlockPos under = feet.below();
			if (mc.level.getBlockState(under).canBeReplaced()) {
				if (placed < perTick.getInt() && Placer.place(under, slot)) placed++;
			}
		}
		for (int y = 0; y < layers.getInt(); y++) {
			for (int[] d : SIDES) placed += tryPlace(feet.offset(d[0], y, d[1]), slot, placed);
			if (diagonals.get()) for (int[] d : CORNERS) placed += tryPlace(feet.offset(d[0], y, d[1]), slot, placed);
		}
		// done only when everything that was asked for is really there: floor, sides and (if on) corners
		for (int y = 0; y < layers.getInt(); y++) {
			for (int[] d : SIDES) if (mc.level.getBlockState(feet.offset(d[0], y, d[1])).canBeReplaced()) anyMissing = true;
			if (diagonals.get()) for (int[] d : CORNERS) if (mc.level.getBlockState(feet.offset(d[0], y, d[1])).canBeReplaced()) anyMissing = true;
		}
		if (floor.get() && mc.level.getBlockState(feet.below()).canBeReplaced()) anyMissing = true;
		if (placed > 0) wait = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);
		if (!anyMissing && disableWhenDone.get()) setEnabled(false);
	}

	private int tryPlace(BlockPos pos, int slot, int alreadyPlaced) {
		if (alreadyPlaced >= perTick.getInt()) return 0;
		return Placer.place(pos, slot) ? 1 : 0;
	}
}
