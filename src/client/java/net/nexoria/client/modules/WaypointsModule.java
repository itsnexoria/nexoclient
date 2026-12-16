package net.nexoria.client.modules;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.core.Waypoints;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.gui.Theme;

/** Draws your saved waypoints (.waypoint add <name>) on screen with distance. */
public class WaypointsModule extends Module implements Renderable {
	private final double[] out = new double[3];
	private final NumberSetting maxDistance = num("Max Distance (0 = any)", 0, 0, 5000, 50);
	private final BoolSetting showDistance = bool("Show Distance", true);
	private final BoolSetting fade = bool("Fade With Distance", false);
	private final BoolSetting otherDims = bool("Show Other Dimensions", false);

	public WaypointsModule() {
		super("Waypoints", "Shows saved waypoints. Use .waypoint add|del|list <name>.", Category.RENDER);
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		Font font = mc.font;
		String dim = Waypoints.currentDim();
		for (Waypoints.Point p : Waypoints.all()) {
			if (!otherDims.get() && !p.dim().equals(dim)) continue;
			if (!Projector.project(p.x() + 0.5, p.y() + 1.0, p.z() + 0.5, out)) continue;

			long dist = Math.round(mc.player.position().distanceTo(new net.minecraft.world.phys.Vec3(p.x(), p.y(), p.z())));
			if (maxDistance.getInt() > 0 && dist > maxDistance.getInt()) continue;
			String text = showDistance.get() ? p.name() + "  " + dist + "m" : p.name();
			int w = font.width(text) + 10;
			int px = (int) out[0];
			int py = (int) out[1];

			int acc = Theme.accent();
			if (fade.get()) acc = Theme.withAlpha(acc, (int) Math.max(70, 255 - dist / 6));
			Draw.round(g, px - w / 2, py - 14, w, 12, 3, 0xC0101018);
			g.fill(px - w / 2, py - 14, px - w / 2 + 2, py - 2, acc);
			g.drawString(font, text, px - w / 2 + 6, py - 12, 0xFFFFFFFF, true);
			// little diamond marker
			g.fill(px - 1, py - 1, px + 2, py + 2, acc);
			g.fill(px - 2, py, px + 3, py + 1, acc);
			g.fill(px, py - 2, px + 1, py + 3, acc);
		}
	}
}
