package net.nexoria.client.modules;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class Tracers extends Module implements Renderable {
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);
	private final BoolSetting animals = bool("Animals", false);
	private final BoolSetting items = bool("Items", false);
	private final BoolSetting invisible = bool("Invisible", true);
	private final BoolSetting teams = bool("Ignore Teammates", false);
	private final ModeSetting from = mode("From", "Bottom", "Bottom", "Center", "Top");
	private final ModeSetting target = mode("Target", "Center", "Center", "Feet", "Head");
	private final NumberSetting width = num("Line Width", 1, 1, 4, 1);
	private final BoolSetting fade = bool("Fade With Distance", false);
	private final NumberSetting range = num("Range", 128, 16, 512, 16);

	private final double[] out = new double[3];

	public Tracers() {
		super("Tracers", "Draws lines to entities so you can find them through walls.", Category.RENDER);
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		double r = range.get();
		List<Entity> list = mc.level.getEntities((Entity) null, mc.player.getBoundingBox().inflate(r), e -> wanted(e));
		float sx = Projector.width() / 2f;
		float sy = from.is("Center") ? Projector.height() / 2f : from.is("Top") ? 0f : Projector.height();

		for (Entity e : list) {
			double x = Mth.lerp(pt, e.xo, e.getX());
			double base = Mth.lerp(pt, e.yo, e.getY());
			double y = target.is("Feet") ? base + 0.1 : target.is("Head") ? base + e.getBbHeight() : base + e.getBbHeight() / 2.0;
			double z = Mth.lerp(pt, e.zo, e.getZ());
			if (!Projector.project(x, y, z, out)) continue;
			int alpha = 255;
			if (fade.get()) alpha = (int) Mth.clamp(255 - 200 * (e.distanceTo(mc.player) / r), 55, 255);
			int color = (alpha << 24) | Esp.colorFor(e);
			Draw.line(g, sx, sy, (float) out[0], (float) out[1], color, width.getInt());
		}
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
