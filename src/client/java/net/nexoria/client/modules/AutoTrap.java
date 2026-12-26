package net.nexoria.client.modules;

import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Targets;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.AntiBot;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Placer;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Boxes in the closest enemy player with blocks. */
public class AutoTrap extends Module {
	private final BoolSetting obsidianOnly = bool("Obsidian Only", true);
	private final BoolSetting top = bool("Top", true);
	private final NumberSetting range = num("Range", 4.5, 2.0, 8.0, 0.5);
	private final NumberSetting targetRange = num("Target Range", 5.5, 2.0, 16.0, 0.5);
	private final NumberSetting perTick = num("Blocks/Tick", 2, 1, 8, 1);
	private final NumberSetting wallHeight = num("Wall Height", 2, 1, 3, 1);
	private final NumberSetting delay = num("Delay (ticks)", 0, 0, 20, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final BoolSetting disableWhenDone = bool("Disable When Done", false);
	private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
	private int wait;

	public AutoTrap() {
		super("AutoTrap", "Traps the closest enemy player in blocks.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.screen != null) return;
		if (wait > 0) {
			wait--;
			return;
		}

		Player target = Targets.nearestPlayer(targetRange.get());
		if (target == null) return;

		int slot = obsidianOnly.get()
			? Placer.findHotbar(s -> s.is(Items.OBSIDIAN))
			: Placer.findHotbar(s -> s.getItem() instanceof BlockItem);
		if (slot == -1) return;

		BlockPos base = target.blockPosition();
		int placed = 0;
		// walls from the feet up
		for (int y = 0; y < wallHeight.getInt(); y++) {
			for (int[] d : SIDES) {
				BlockPos pos = base.offset(d[0], y, d[1]);
				if (!mc.level.getBlockState(pos).canBeReplaced()) continue;
				if (placed >= perTick.getInt() || !Placer.inReach(pos, range.get())) continue;
				if (Placer.place(pos, slot)) placed++;
			}
		}
		if (top.get()) {
			BlockPos lid = base.above(wallHeight.getInt());
			if (mc.level.getBlockState(lid).canBeReplaced()) {
				if (placed < perTick.getInt() && Placer.inReach(lid, range.get())) {
					if (Placer.place(lid, slot)) {
						placed++;
					} else {
						// In open air the lid has nothing to click on (the walls only reach head height), so first put a
						// support block on top of one wall; the lid attaches to it on a following tick.
						for (int[] d : SIDES) {
							BlockPos support = base.offset(d[0], wallHeight.getInt(), d[1]);
							if (Placer.inReach(support, range.get()) && Placer.place(support, slot)) {
								placed++;
								break;
							}
						}
					}
				}
			}
		}
		if (placed > 0) wait = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);
		// judge "done" from the world as it is now, not from what was missing before this tick's placements
		if (disableWhenDone.get() && complete(base)) setEnabled(false);
	}

	private boolean complete(BlockPos base) {
		for (int y = 0; y < wallHeight.getInt(); y++) {
			for (int[] d : SIDES) {
				if (mc.level.getBlockState(base.offset(d[0], y, d[1])).canBeReplaced()) return false;
			}
		}
		return !top.get() || !mc.level.getBlockState(base.above(wallHeight.getInt())).canBeReplaced();
	}
}
