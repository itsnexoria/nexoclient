package net.nexoria.client.modules;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ColorSetting;
import net.nexoria.client.setting.NumberSetting;

/** Marks one-block holes whose floor and four walls are bedrock or obsidian: safe spots against crystals. */
public class HoleEsp extends Module implements Renderable {
	private record Hole(BlockPos pos, boolean bedrock) {}

	private final NumberSetting range = num("Range", 10, 4, 24, 1);
	private final NumberSetting yRange = num("Up/Down Range", 4, 1, 10, 1);
	private final BoolSetting showBedrock = bool("Bedrock Holes", true);
	private final BoolSetting showObsidian = bool("Obsidian Holes", true);
	private final ColorSetting bedrockColor = color("Bedrock Color", 0x44FF66);
	private final ColorSetting obsidianColor = color("Obsidian Color", 0xFFB030);
	private final BoolSetting filled = bool("Filled", true);
	private final NumberSetting maxHoles = num("Max Holes", 150, 20, 600, 10);

	private volatile List<Hole> holes = new ArrayList<>();
	private List<Hole> building = new ArrayList<>();
	private int scanX = Integer.MAX_VALUE; // next column to scan, spread over many ticks
	private BlockPos sweepOrigin = BlockPos.ZERO;
	private final double[] rect = new double[4];

	public HoleEsp() {
		super("HoleEsp", "Shows safe holes (bedrock/obsidian on every side) around you. Green = bedrock, orange = obsidian.", Category.RENDER);
	}

	@Override
	public void onTick() {
		int r = range.getInt();
		if (scanX > r) { // start a new sweep
			scanX = -r;
			building = new ArrayList<>();
			sweepOrigin = mc.player.blockPosition(); // fixed for the whole sweep, even while you walk
		}
		// one x-slab per tick: the whole area is refreshed every 2r+1 ticks without a single heavy tick
		int yr = yRange.getInt();
		for (int z = -r; z <= r; z++) {
			for (int y = -yr; y <= yr; y++) {
				BlockPos pos = sweepOrigin.offset(scanX, y, z);
				Hole h = check(pos);
				if (h != null && building.size() < maxHoles.getInt()) building.add(h);
			}
		}
		scanX++;
		if (scanX > r) holes = building;
	}

	private Hole check(BlockPos pos) {
		if (!mc.level.getBlockState(pos).isAir() || !mc.level.getBlockState(pos.above()).isAir()) return null;
		boolean allBedrock = true;
		Block floor = mc.level.getBlockState(pos.below()).getBlock();
		if (!safe(floor)) return null;
		allBedrock &= floor == Blocks.BEDROCK;
		for (Direction d : Direction.Plane.HORIZONTAL) {
			Block b = mc.level.getBlockState(pos.relative(d)).getBlock();
			if (!safe(b)) return null;
			allBedrock &= b == Blocks.BEDROCK;
		}
		if (allBedrock ? !showBedrock.get() : !showObsidian.get()) return null;
		return new Hole(pos, allBedrock);
	}

	private static boolean safe(Block b) {
		return b == Blocks.BEDROCK || b == Blocks.OBSIDIAN || b == Blocks.CRYING_OBSIDIAN;
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		for (Hole h : holes) {
			BlockPos p = h.pos();
			if (!Projector.projectBox(new AABB(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 0.06, p.getZ() + 1), rect)) continue;
			int x1 = (int) rect[0];
			int y1 = (int) rect[1];
			int x2 = Math.max(x1 + 2, (int) rect[2]);
			int y2 = Math.max(y1 + 2, (int) rect[3]);
			int color = h.bedrock() ? bedrockColor.argb() : obsidianColor.argb();
			if (filled.get()) g.fill(x1, y1, x2, y2, (0x50 << 24) | (color & 0xFFFFFF));
			Draw.outline(g, x1, y1, x2, y2, color);
		}
	}

	@Override
	protected void onDisable() {
		holes = new ArrayList<>();
		scanX = Integer.MAX_VALUE;
	}

	@Override
	public void onWorldLeave() {
		holes = new ArrayList<>();
		scanX = Integer.MAX_VALUE;
	}
}
