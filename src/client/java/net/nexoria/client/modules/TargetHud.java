package net.nexoria.client.modules;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.gui.Theme;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/** A small panel with the name, health, armor and distance of your current target. */
public class TargetHud extends Module implements Renderable {
	private final ModeSetting position = mode("Position", "Bottom Center", "Bottom Center", "Left", "Right", "Under Crosshair");
	private final BoolSetting crosshairTarget = bool("Use Crosshair Target", true);
	private final BoolSetting showArmor = bool("Show Armor", true);
	private final BoolSetting showDistance = bool("Show Distance", true);
	private final BoolSetting showStatus = bool("Show Winning/Losing", true);
	private final NumberSetting opacity = num("Opacity %", 80, 20, 100, 5);

	private float shownFrac = 1f;
	private Entity lastShown;

	public TargetHud() {
		super("TargetHud", "Shows health, armor and distance of whoever you're fighting.", Category.RENDER);
	}

	private LivingEntity target() {
		Entity e = KillAura.lastTarget;
		if (e instanceof LivingEntity le && le.isAlive()) return le;
		if (crosshairTarget.get() && mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity le && le.isAlive()) return le;
		return null;
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		LivingEntity t = target();
		if (t == null) {
			lastShown = null;
			return;
		}
		float max = Math.max(1f, t.getMaxHealth());
		float hp = t.getHealth() + t.getAbsorptionAmount();
		float frac = Mth.clamp(hp / max, 0f, 1f);
		if (lastShown != t) {
			lastShown = t;
			shownFrac = frac;
		}
		shownFrac += (frac - shownFrac) * 0.15f; // the bar slides to the new value instead of jumping

		int w = 150;
		int h = 40;
		int x;
		int y;
		if (position.is("Left")) {
			x = 8;
			y = Projector.height() / 2 - h / 2;
		} else if (position.is("Right")) {
			x = Projector.width() - w - 8;
			y = Projector.height() / 2 - h / 2;
		} else if (position.is("Under Crosshair")) {
			x = Projector.width() / 2 - w / 2;
			y = Projector.height() / 2 + 30;
		} else {
			x = Projector.width() / 2 - w / 2;
			y = Projector.height() - 90;
		}

		int acc = Theme.accent();
		int bg = (Math.round(255 * opacity.getInt() / 100f) << 24) | 0x101018;
		Draw.round(g, x - 1, y - 1, w + 2, h + 2, 5, Theme.withAlpha(acc, 0x80));
		Draw.round(g, x, y, w, h, 5, bg);
		g.drawString(mc.font, t.getName().getString(), x + 7, y + 6, 0xFFFFFFFF, true);

		String hpText = String.format("%.1f", hp);
		g.drawString(mc.font, hpText, x + w - 7 - mc.font.width(hpText), y + 6, Theme.lerp(0xFFFF4444, 0xFF44FF66, frac), true);

		int barX = x + 7;
		int barW = w - 14;
		int barY = y + 19;
		Draw.round(g, barX, barY, barW, 5, 2, 0x66000000);
		int fill = Math.max(3, Math.round(barW * Mth.clamp(shownFrac, 0f, 1f)));
		Draw.round(g, barX, barY, fill, 5, 2, Theme.lerp(0xFFFF4444, 0xFF44FF66, shownFrac));

		StringBuilder line = new StringBuilder();
		if (showArmor.get()) line.append("Armor ").append(t.getArmorValue());
		if (showDistance.get()) line.append(line.length() > 0 ? "   " : "").append(Math.round(mc.player.distanceTo(t))).append("m");
		g.drawString(mc.font, line.toString(), x + 7, y + 28, 0xFFB8B8CC, true);

		if (showStatus.get()) {
			float mine = mc.player.getHealth() + mc.player.getAbsorptionAmount();
			boolean winning = mine >= hp;
			String s = winning ? "Winning" : "Losing";
			g.drawString(mc.font, s, x + w - 7 - mc.font.width(s), y + 28, winning ? 0xFF55FF77 : 0xFFFF5566, true);
		}
	}
}
