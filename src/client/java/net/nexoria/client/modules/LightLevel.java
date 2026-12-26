package net.nexoria.client.modules;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Marks floor spots dark enough for monsters to spawn on. Red = no light at all. */
public class LightLevel extends Module implements Renderable {
	private record Mark(AABB box, int color) {}

	private final NumberSetting radius = num("Radius", 8, 3, 16, 1);
	private final NumberSetting yRange = num("Up/Down Range", 3, 1, 8, 1);
	private final NumberSetting level = num("Mark Light Up To", 0, 0, 7, 1);
	private final BoolSetting skipSky = bool("Skip Spots Open To The Sky", true);
	private final NumberSetting rescan = num("Pause Between Sweeps (ticks)", 20, 0, 100, 1);
	private final NumberSetting maxMarks = num("Max Marks", 400, 50, 2000, 50);

	private volatile List<Mark> marks = new ArrayList<>();
	private final double[] rect = new double[4];
	private int timer;
	private int scanX = Integer.MAX_VALUE;
	private List<Mark> building = new ArrayList<>();
	private BlockPos sweepOrigin = BlockPos.ZERO;

	public LightLevel() {
		super("LightLevel", "Shows where monsters can spawn: dark floor spots near you.", Category.RENDER);
	}

	@Override
	public void onTick() {
		int r = radius.getInt();
		if (scanX > r) { // between sweeps: wait, then start a new one
			if (timer-- > 0) return;
			timer = rescan.getInt();
			scanX = -r;
			building = new ArrayList<>();
			sweepOrigin = mc.player.blockPosition();
		}
		// only one x-slab per tick, so the area is refreshed without a single heavy tick
		int yr = yRange.getInt();
		for (int z = -r; z <= r && building.size() < maxMarks.getInt(); z++) {
			for (int y = -yr; y <= yr; y++) {
				BlockPos pos = sweepOrigin.offset(scanX, y, z);
				if (!mc.level.getBlockState(pos).isAir() || !mc.level.getBlockState(pos.above()).isAir()) continue;
				BlockPos below = pos.below();
				if (!mc.level.getBlockState(below).isFaceSturdy(mc.level, below, Direction.UP)) continue;
				int light = mc.level.getBrightness(LightLayer.BLOCK, pos);
				if (light > level.getInt()) continue;
				if (skipSky.get() && mc.level.canSeeSky(pos)) continue;
				AABB box = new AABB(pos.getX() + 0.12, pos.getY() + 0.02, pos.getZ() + 0.12, pos.getX() + 0.88, pos.getY() + 0.06, pos.getZ() + 0.88);
				building.add(new Mark(box, light == 0 ? 0xFFFF3333 : 0xFFFFC233));
			}
		}
		scanX++;
		if (scanX > r) marks = building;
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		for (Mark m : marks) {
			if (!Projector.projectBox(m.box(), rect)) continue;
			int x1 = (int) rect[0];
			int y1 = (int) rect[1];
			int x2 = Math.max(x1 + 2, (int) rect[2]);
			int y2 = Math.max(y1 + 2, (int) rect[3]);
			g.fill(x1, y1, x2, y2, (0x90 << 24) | (m.color() & 0xFFFFFF));
		}
	}

	@Override
	protected void onDisable() {
		marks = new ArrayList<>();
		scanX = Integer.MAX_VALUE;
	}

	@Override
	public void onWorldLeave() {
		marks = new ArrayList<>();
		scanX = Integer.MAX_VALUE;
	}
}
