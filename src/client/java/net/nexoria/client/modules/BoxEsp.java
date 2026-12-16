package net.nexoria.client.modules;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.gui.Theme;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class BoxEsp extends Module implements Renderable {
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);
	private final BoolSetting animals = bool("Animals", false);
	private final BoolSetting items = bool("Items", false);
	private final BoolSetting invisible = bool("Invisible", true);
	private final BoolSetting teams = bool("Ignore Teammates", false);
	private final ModeSetting style = mode("Style", "Outline", "Outline", "Filled", "Corners");
	private final NumberSetting fill = num("Fill Opacity %", 20, 0, 80, 5);
	private final BoolSetting health = bool("Health Bar", true);
	private final BoolSetting healthText = bool("Health Text", false);
	private final NumberSetting range = num("Range", 96, 16, 512, 16);

	private final double[] rect = new double[4];

	public BoxEsp() {
		super("BoxEsp", "Draws boxes with health bars around entities, through walls.", Category.RENDER);
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		double r = range.get();
		List<Entity> list = mc.level.getEntities((Entity) null, mc.player.getBoundingBox().inflate(r), e -> wanted(e));
		for (Entity e : list) {
			double x = Mth.lerp(pt, e.xo, e.getX());
			double y = Mth.lerp(pt, e.yo, e.getY());
			double z = Mth.lerp(pt, e.zo, e.getZ());
			double w = e.getBbWidth() / 2.0;
			double h = e.getBbHeight();
			if (!Projector.projectBox(new AABB(x - w, y, z - w, x + w, y + h, z + w), rect)) continue;

			int x1 = (int) rect[0];
			int y1 = (int) rect[1];
			int x2 = (int) rect[2];
			int y2 = (int) rect[3];
			if (x2 - x1 < 2 || y2 - y1 < 2) continue;

			int rgb = Esp.colorFor(e);
			int color = 0xFF000000 | rgb;
			if (style.is("Filled") || fill.getInt() > 0 && !style.is("Corners")) {
				int a = Math.round(255 * fill.getInt() / 100f);
				if (a > 0) g.fill(x1, y1, x2, y2, (a << 24) | rgb);
			}
			if (style.is("Corners")) {
				corners(g, x1, y1, x2, y2, color);
			} else {
				Draw.outline(g, x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xC0000000);
				Draw.outline(g, x1, y1, x2, y2, color);
			}

			if ((health.get() || healthText.get()) && e instanceof LivingEntity le && le.getMaxHealth() > 0) {
				float frac = Math.max(0f, Math.min(1f, le.getHealth() / le.getMaxHealth()));
				if (health.get()) {
					int bh = y2 - y1;
					int fillH = Math.round(bh * frac);
					g.fill(x1 - 5, y1 - 1, x1 - 2, y2 + 1, 0xC0000000);
					g.fill(x1 - 4, y2 - fillH, x1 - 3, y2, Theme.lerp(0xFFFF4444, 0xFF44FF66, frac));
				}
				if (healthText.get()) {
					String t = String.format("%.0f", le.getHealth() + le.getAbsorptionAmount());
					g.drawString(mc.font, t, x1 - 7 - mc.font.width(t), y1, 0xFFFFFFFF, true);
				}
			}
		}
	}

	private static void corners(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
		int len = Math.max(3, Math.min(x2 - x1, y2 - y1) / 4);
		g.fill(x1, y1, x1 + len, y1 + 1, color);
		g.fill(x1, y1, x1 + 1, y1 + len, color);
		g.fill(x2 - len, y1, x2, y1 + 1, color);
		g.fill(x2 - 1, y1, x2, y1 + len, color);
		g.fill(x1, y2 - 1, x1 + len, y2, color);
		g.fill(x1, y2 - len, x1 + 1, y2, color);
		g.fill(x2 - len, y2 - 1, x2, y2, color);
		g.fill(x2 - 1, y2 - len, x2, y2, color);
	}

	private boolean wanted(Entity e) {
		if (e == mc.player || !e.isAlive()) return false;
		if (!invisible.get() && e.isInvisible()) return false;
		if (teams.get() && mc.player.isAlliedTo(e)) return false;
		if (e instanceof ItemEntity) return items.get();
		if (e instanceof Player) return players.get();
		if (e instanceof Animal) return animals.get();
		if (e instanceof LivingEntity) return mobs.get();
		return false;
	}
}
