package net.nexoria.client.modules;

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
	private final NumberSetting range = num("Range", 4.5, 2.0, 5.0, 0.5);
	private final NumberSetting perTick = num("Blocks/Tick", 2, 1, 4, 1);
	private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

	public AutoTrap() {
		super("AutoTrap", "Traps the closest enemy player in blocks.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.screen != null) return;

		Player target = null;
		double bestD = Double.MAX_VALUE;
		for (Player o : mc.level.players()) {
			if (o == p || !o.isAlive() || o.isSpectator() || Friends.is(o) || AntiBot.isBot(o)) continue;
			double d = o.distanceToSqr(p);
			if (d < bestD && d <= (range.get() + 1) * (range.get() + 1)) {
				bestD = d;
				target = o;
			}
		}
		if (target == null) return;

		int slot = obsidianOnly.get()
			? Placer.findHotbar(s -> s.is(Items.OBSIDIAN))
			: Placer.findHotbar(s -> s.getItem() instanceof BlockItem);
		if (slot == -1) return;

		BlockPos base = target.blockPosition();
		int placed = 0;
		// feet level, head level, then the lid
		for (int y = 0; y <= 1 && placed < perTick.getInt(); y++) {
			for (int[] d : SIDES) {
				if (placed >= perTick.getInt()) break;
				BlockPos pos = base.offset(d[0], y, d[1]);
				if (!Placer.inReach(pos, range.get())) continue;
				if (Placer.place(pos, slot)) placed++;
			}
		}
		if (top.get() && placed < perTick.getInt()) {
			BlockPos lid = base.above(2);
			if (Placer.inReach(lid, range.get()) && mc.level.getBlockState(lid).canBeReplaced()) {
				if (Placer.place(lid, slot)) {
					placed++;
				} else {
					// In open air the lid has nothing to click on (the walls only reach head height), so first put a
					// support block on top of one wall; the lid attaches to it on a following tick.
					for (int[] d : SIDES) {
						BlockPos support = base.offset(d[0], 2, d[1]);
						if (Placer.inReach(support, range.get()) && Placer.place(support, slot)) {
							placed++;
							break;
						}
					}
				}
			}
		}
	}
}
