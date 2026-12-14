package net.nexoria.client.modules;

import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.gui.Theme;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Name + health + distance above entities, readable through walls. */
public class Nametags extends Module implements Renderable {
	private final BoolSetting mobs = bool("Mobs", false);
	private final BoolSetting distance = bool("Distance", true);
	private final NumberSetting range = num("Range", 96, 16, 256, 16);

	private final double[] out = new double[3];

	public Nametags() {
		super("Nametags", "Shows name, health and distance above players.", Category.RENDER);
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		Font font = mc.font;
		double r = range.get();
		List<Entity> list = mc.level.getEntities((Entity) null, mc.player.getBoundingBox().inflate(r), e -> wanted(e));
		for (Entity e : list) {
			double x = Mth.lerp(pt, e.xo, e.getX());
			double y = Mth.lerp(pt, e.yo, e.getY()) + e.getBbHeight() + 0.35;
			double z = Mth.lerp(pt, e.zo, e.getZ());
			if (!Projector.project(x, y, z, out)) continue;

			LivingEntity le = (LivingEntity) e;
			String name = e.getName().getString();
			String hp = String.format("%.0f", le.getHealth() + le.getAbsorptionAmount());
			String dist = distance.get() ? " " + Math.round(mc.player.distanceTo(e)) + "m" : "";
			String text = name + "  " + hp + dist;

			int w = font.width(text) + 8;
			int px = (int) out[0] - w / 2;
			int py = (int) out[1] - 12;
			float frac = le.getMaxHealth() <= 0 ? 1f : Math.max(0f, Math.min(1f, le.getHealth() / le.getMaxHealth()));

			Draw.round(g, px, py, w, 12, 3, 0xB0101018);
			g.fill(px + 2, py + 11, px + 2 + Math.round((w - 4) * frac), py + 12, Theme.lerp(0xFFFF4444, 0xFF44FF66, frac));
			int color = Friends.is(e) ? 0xFF55FF55 : 0xFFFFFFFF;
			g.drawString(font, text, px + 4, py + 2, color, true);
		}
	}

	private boolean wanted(Entity e) {
		if (e == mc.player || !e.isAlive()) return false;
		if (e instanceof Player) return true;
		return mobs.get() && e instanceof LivingEntity;
	}
}
