package net.nexoria.client.modules;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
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
import net.nexoria.client.gui.Theme;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class Radar extends Module implements Renderable {
	private final NumberSetting range = num("Range", 48, 16, 256, 8);
	private final NumberSetting size = num("Size", 80, 50, 200, 10);
	private final ModeSetting position = mode("Position", "Left", "Left", "Right", "Top Left", "Top Right");
	private final BoolSetting rotate = bool("Rotate With View", true);
	private final NumberSetting dot = num("Dot Size", 1, 1, 4, 1);
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);
	private final BoolSetting animals = bool("Animals", false);
	private final BoolSetting items = bool("Items", false);

	public Radar() {
		super("Radar", "Top-down radar showing nearby players and mobs.", Category.RENDER);
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		int s = size.getInt();
		boolean right = position.is("Right") || position.is("Top Right");
		boolean top = position.is("Top Left") || position.is("Top Right");
		int x = right ? Projector.width() - s - 6 : 6;
		int y = top ? 30 : Projector.height() / 2 - s / 2 + 20;
		int cx = x + s / 2;
		int cy = y + s / 2;
		double r = range.get();

		Draw.round(g, x - 1, y - 1, s + 2, s + 2, 4, Theme.withAlpha(Theme.accent(), 0x70));
		Draw.round(g, x, y, s, s, 4, 0xC00C0C14);
		g.fill(x + s / 2, y + 2, x + s / 2 + 1, y + s - 2, 0x22FFFFFF);
		g.fill(x + 2, y + s / 2, x + s - 2, y + s / 2 + 1, 0x22FFFFFF);

		// rotating: "up" is where you look. Not rotating: "up" is north (-Z).
		double yaw = Math.toRadians(mc.player.getYRot());
		double rx = rotate.get() ? -Math.cos(yaw) : 1.0;
		double rz = rotate.get() ? -Math.sin(yaw) : 0.0;
		double fx = rotate.get() ? -Math.sin(yaw) : 0.0;
		double fz = rotate.get() ? Math.cos(yaw) : -1.0;
		double scale = (s / 2.0 - 3) / r;
		int d = dot.getInt();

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
			g.fill(dotX - d, dotY - d, dotX + d + 1, dotY + d + 1, 0xC0000000);
			g.fill(dotX - d + 1, dotY - d + 1, dotX + d, dotY + d, color);
		}
		// you
		g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFFFFF);
	}

	private boolean wanted(Entity e) {
		if (e == mc.player || !e.isAlive()) return false;
		if (e instanceof ItemEntity) return items.get();
		if (e instanceof Player) return players.get();
		if (e instanceof Animal) return animals.get();
		return mobs.get() && e instanceof LivingEntity;
	}
}
