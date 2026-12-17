package net.nexoria.client.modules;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.ChunkPos;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.gui.Theme;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Draws the edges of the chunk you're standing in (and optionally its neighbours). */
public class ChunkBorders extends Module implements Renderable {
	private final NumberSetting around = num("Extra Chunks Around", 0, 0, 3, 1);
	private final NumberSetting height = num("Height (blocks)", 48, 16, 128, 16);
	private final BoolSetting corners = bool("Corner Lines", true);
	private final BoolSetting sections = bool("Section Lines (every 16)", true);
	private final NumberSetting width = num("Line Width", 1, 1, 3, 1);

	private final double[] a = new double[3];
	private final double[] b = new double[3];

	public ChunkBorders() {
		super("ChunkBorders", "Shows chunk edges and the 16-block sections inside them.", Category.RENDER);
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		LocalPlayer p = mc.player;
		ChunkPos me = p.chunkPosition();
		int r = around.getInt();
		double py = p.getY();
		int h = height.getInt();
		int lo = (int) Math.floor((py - h) / 16.0) * 16;
		int hi = (int) Math.ceil((py + h) / 16.0) * 16;
		for (int cx = -r; cx <= r; cx++) {
			for (int cz = -r; cz <= r; cz++) {
				boolean mine = cx == 0 && cz == 0;
				int color = mine ? Theme.accent() : Theme.withAlpha(Theme.accent(), 0x70);
				int x0 = (me.x + cx) * 16;
				int z0 = (me.z + cz) * 16;
				int x1 = x0 + 16;
				int z1 = z0 + 16;
				if (corners.get()) {
					line(g, x0, lo, z0, x0, hi, z0, color);
					line(g, x1, lo, z0, x1, hi, z0, color);
					line(g, x0, lo, z1, x0, hi, z1, color);
					line(g, x1, lo, z1, x1, hi, z1, color);
				}
				for (int y = lo; y <= hi; y += sections.get() ? 16 : Math.max(16, hi - lo)) {
					line(g, x0, y, z0, x1, y, z0, color);
					line(g, x1, y, z0, x1, y, z1, color);
					line(g, x1, y, z1, x0, y, z1, color);
					line(g, x0, y, z1, x0, y, z0, color);
				}
			}
		}
	}

	private void line(GuiGraphics g, double x1, double y1, double z1, double x2, double y2, double z2, int color) {
		if (Projector.project(x1, y1, z1, a) && Projector.project(x2, y2, z2, b)) {
			Draw.line(g, (float) a[0], (float) a[1], (float) b[0], (float) b[1], color, width.getInt());
		}
	}
}
