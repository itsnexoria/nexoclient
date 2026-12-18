package net.nexoria.client.modules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Commands;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Placer;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/** Builds a simple shape around you from the blocks in your hotbar: platform, wall, box, pillar or bridge. */
public class AutoBuild extends Module {
	private final ModeSetting shape = mode("Shape", "Platform", "Platform", "Wall", "Box", "Pillar", "Bridge");
	private final NumberSetting size = num("Size", 5, 1, 15, 1);
	private final NumberSetting height = num("Height", 3, 1, 15, 1);
	private final BoolSetting hollow = bool("Hollow (Box)", true);
	private final ModeSetting blocks = mode("Blocks", "Any Block", "Any Block", "Selected Only", "Obsidian Only");
	private final NumberSetting perTick = num("Blocks/Tick", 2, 1, 8, 1);
	private final NumberSetting delay = num("Delay (ticks)", 0, 0, 10, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final NumberSetting reach = num("Reach", 4.5, 2.0, 6.0, 0.5);
	private final BoolSetting autoDisable = bool("Turn Off When Done", true);

	private final List<BlockPos> plan = new ArrayList<>();
	private int wait;
	private int stuck;

	public AutoBuild() {
		super("AutoBuild", "Builds a platform, wall, box, pillar or bridge from your hotbar blocks. Turn it on where you want it.", Category.PLAYER);
	}

	@Override
	protected void onEnable() {
		plan.clear();
		stuck = 0;
		wait = 0;
		if (mc.player == null) return;
		LocalPlayer p = mc.player;
		BlockPos base = p.blockPosition();
		Direction f = p.getDirection();
		Direction right = f.getClockWise();
		int n = size.getInt();
		int h = height.getInt();
		int half = n / 2;

		switch (shape.get()) {
			case "Wall":
				for (int s = -half; s <= half; s++) for (int y = 0; y < h; y++) plan.add(base.relative(f, 2).relative(right, s).above(y));
				break;
			case "Box":
				for (int x = -half; x <= half; x++) {
					for (int z = -half; z <= half; z++) {
						for (int y = -1; y <= h; y++) {
							boolean shell = Math.abs(x) == half || Math.abs(z) == half || y == -1 || y == h;
							if (hollow.get() && !shell) continue;
							plan.add(base.offset(x, y, z));
						}
					}
				}
				break;
			case "Pillar":
				for (int y = 0; y < h; y++) plan.add(base.relative(f, 1).above(y));
				break;
			case "Bridge":
				for (int i = 1; i <= n; i++) plan.add(base.below().relative(f, i));
				break;
			default: // Platform
				for (int fw = -half; fw <= half; fw++) for (int s = -half; s <= half; s++) plan.add(base.below().relative(f, fw).relative(right, s));
		}
		plan.removeIf(pos -> pos.equals(base) || pos.equals(base.above())); // never build inside yourself
		plan.sort(Comparator.comparingInt((BlockPos pos) -> pos.getY()).thenComparingDouble((BlockPos pos) -> Vec3.atCenterOf(pos).distanceToSqr(p.position())));
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null) return;
		if (wait > 0) {
			wait--;
			return;
		}

		int slot = pickSlot(p.getInventory());
		int placed = 0;
		Iterator<BlockPos> it = plan.iterator();
		while (it.hasNext() && placed < perTick.getInt()) {
			BlockPos pos = it.next();
			if (!mc.level.getBlockState(pos).canBeReplaced()) {
				it.remove(); // already built (or something else is there)
				continue;
			}
			if (slot == -1 || !Placer.inReach(pos, reach.get())) continue;
			if (Placer.place(pos, slot)) {
				it.remove();
				placed++;
			}
		}

		if (plan.isEmpty()) {
			Commands.say("AutoBuild finished.");
			if (autoDisable.get()) setEnabled(false);
			return;
		}
		if (placed == 0) {
			if (++stuck > 60) {
				Commands.say("AutoBuild stopped: nothing more can be placed from here (out of reach, no support, or no blocks).");
				setEnabled(false);
			}
		} else {
			stuck = 0;
			wait = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);
		}
	}

	private int pickSlot(Inventory inv) {
		if (blocks.is("Obsidian Only")) return Placer.findHotbar(s -> s.is(Items.OBSIDIAN));
		int sel = inv.getSelectedSlot();
		ItemStack held = inv.getItem(sel);
		if (held.getItem() instanceof BlockItem) return sel;
		if (blocks.is("Selected Only")) return -1;
		return Placer.findHotbar(s -> s.getItem() instanceof BlockItem);
	}

	@Override
	protected void onDisable() {
		plan.clear();
	}

	@Override
	public void onWorldLeave() {
		plan.clear();
	}
}
