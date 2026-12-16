package net.nexoria.client.modules;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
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

public class Nametags extends Module implements Renderable {
	private final BoolSetting mobs = bool("Mobs", false);
	private final BoolSetting animals = bool("Animals", false);
	private final BoolSetting invisible = bool("Invisible", true);
	private final BoolSetting health = bool("Health", true);
	private final BoolSetting distance = bool("Distance", true);
	private final BoolSetting ping = bool("Ping", false);
	private final BoolSetting heldItem = bool("Held Item", false);
	private final NumberSetting bgAlpha = num("Background Opacity %", 70, 0, 100, 5);
	private final NumberSetting range = num("Range", 96, 16, 512, 16);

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
			StringBuilder sb = new StringBuilder(e.getName().getString());
			if (health.get()) sb.append("  ").append(String.format("%.0f", le.getHealth() + le.getAbsorptionAmount()));
			if (distance.get()) sb.append(" ").append(Math.round(mc.player.distanceTo(e))).append("m");
			if (ping.get() && e instanceof Player && mc.getConnection() != null) {
				PlayerInfo info = mc.getConnection().getPlayerInfo(e.getUUID());
				if (info != null) sb.append(" ").append(info.getLatency()).append("ms");
			}
			if (heldItem.get() && !le.getMainHandItem().isEmpty()) sb.append("  [").append(le.getMainHandItem().getHoverName().getString()).append("]");
			String text = sb.toString();

			int w = font.width(text) + 8;
			int px = (int) out[0] - w / 2;
			int py = (int) out[1] - 12;
			float frac = le.getMaxHealth() <= 0 ? 1f : Math.max(0f, Math.min(1f, le.getHealth() / le.getMaxHealth()));

			int bg = (Math.round(255 * bgAlpha.getInt() / 100f) << 24) | 0x101018;
			Draw.round(g, px, py, w, 12, 3, bg);
			if (health.get()) g.fill(px + 2, py + 11, px + 2 + Math.round((w - 4) * frac), py + 12, Theme.lerp(0xFFFF4444, 0xFF44FF66, frac));
			int color = Friends.is(e) ? 0xFF55FF55 : 0xFFFFFFFF;
			g.drawString(font, text, px + 4, py + 2, color, true);
		}
	}

	private boolean wanted(Entity e) {
		if (e == mc.player || !e.isAlive()) return false;
		if (!invisible.get() && e.isInvisible()) return false;
		if (e instanceof Player) return true;
		if (e instanceof Animal) return animals.get();
		return mobs.get() && e instanceof LivingEntity;
	}
}
