package net.nexoria.client.modules;

import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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

/** Lines from the screen to entities. */
public class Tracers extends Module implements Renderable {
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);
	private final BoolSetting items = bool("Items", false);
	private final ModeSetting from = mode("From", "Bottom", "Bottom", "Center");
	private final NumberSetting range = num("Range", 128, 16, 256, 16);

	private final double[] out = new double[3];

	public Tracers() {
		super("Tracers", "Draws lines to entities so you can find them through walls.", Category.RENDER);
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		double r = range.get();
		List<Entity> list = mc.level.getEntities((Entity) null, mc.player.getBoundingBox().inflate(r), e -> wanted(e));
		float sx = Projector.width() / 2f;
		float sy = from.is("Center") ? Projector.height() / 2f : Projector.height();

		for (Entity e : list) {
			double x = Mth.lerp(pt, e.xo, e.getX());
			double y = Mth.lerp(pt, e.yo, e.getY()) + e.getBbHeight() / 2.0;
			double z = Mth.lerp(pt, e.zo, e.getZ());
			if (!Projector.project(x, y, z, out)) continue;
			int color = 0xFF000000 | Esp.colorFor(e);
			Draw.line(g, sx, sy, (float) out[0], (float) out[1], color, 1);
		}
	}

	private boolean wanted(Entity e) {
		if (e == mc.player || !e.isAlive()) return false;
		if (e instanceof ItemEntity) return items.get();
		if (e instanceof Player) return players.get();
		if (e instanceof LivingEntity) return mobs.get();
		return false;
	}
}
