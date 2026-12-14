package net.nexoria.client.modules;

import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.gui.Theme;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Small top-down radar on the left side of the screen. Up = the way you're looking. */
public class Radar extends Module implements Renderable {
	private final NumberSetting range = num("Range", 48, 16, 128, 8);
	private final NumberSetting size = num("Size", 80, 50, 140, 10);
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);

	public Radar() {
		super("Radar", "Top-down radar showing nearby players and mobs.", Category.RENDER);
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		int s = size.getInt();
		int x = 6;
		int y = Projector.height() / 2 - s / 2 + 20;
		int cx = x + s / 2;
		int cy = y + s / 2;
		double r = range.get();

		Draw.round(g, x - 1, y - 1, s + 2, s + 2, 4, Theme.withAlpha(Theme.accent(), 0x70));
		Draw.round(g, x, y, s, s, 4, 0xC00C0C14);
		g.fill(x + s / 2, y + 2, x + s / 2 + 1, y + s - 2, 0x22FFFFFF);
		g.fill(x + 2, y + s / 2, x + s - 2, y + s / 2 + 1, 0x22FFFFFF);

		double yaw = Math.toRadians(mc.player.getYRot());
		double rx = -Math.cos(yaw);
		double rz = -Math.sin(yaw);
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		double scale = (s / 2.0 - 3) / r;

		List<Entity> list = mc.level.getEntities((Entity) null, mc.player.getBoundingBox().inflate(r), e -> wanted(e));
		for (Entity e : list) {
			double dx = e.getX() - mc.player.getX();
			double dz = e.getZ() - mc.player.getZ();
			double px = dx * rx + dz * rz;
			double py = dx * fx + dz * fz;
			if (Math.sqrt(px * px + py * py) > r) continue;
			int dotX = cx + (int) Math.round(px * scale);
			int dotY = cy - (int) Math.round(py * scale);
			int color = 0xFF000000 | Esp.colorFor(e);
			g.fill(dotX - 1, dotY - 1, dotX + 2, dotY + 2, 0xC0000000);
			g.fill(dotX, dotY, dotX + 1, dotY + 1, color);
		}
		// you
		g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFFFFF);
	}

	private boolean wanted(Entity e) {
		if (e == mc.player || !e.isAlive()) return false;
		if (e instanceof Player) return players.get();
		return mobs.get() && e instanceof LivingEntity;
	}
}
