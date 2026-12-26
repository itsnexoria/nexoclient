package net.nexoria.client.gui;

import java.util.ArrayDeque;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.nexoria.client.modules.ClientModule;

/** Armor, potion timers and keystrokes. */
final class HudExtras {
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
	private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
	private static boolean leftWas;
	private static boolean rightWas;

	private HudExtras() {}

	static void render(GuiGraphics g, Minecraft mc, ClientModule cm) {
		LocalPlayer p = mc.player;
		Font font = mc.font;
		int sw = mc.getWindow().getGuiScaledWidth();
		int sh = mc.getWindow().getGuiScaledHeight();
		int bg = (Math.round(255 * cm.hudOpacity.getInt() / 100f) << 24) | 0x101018;

		if (cm.armorHud.get()) armor(g, p, font, sw / 2 + 98, sh - 19, bg);
		int bottom = sh - 6;
		if (cm.keystrokes.get()) {
			keystrokes(g, mc, font, sw - 68, sh - 90, bg);
			bottom = sh - 94;
		}
		if (cm.effectsHud.get()) effects(g, p, font, sw - 4, bottom, bg);
	}

	private static void armor(GuiGraphics g, LocalPlayer p, Font font, int x, int y, int bg) {
		for (EquipmentSlot slot : ARMOR) {
			ItemStack stack = p.getItemBySlot(slot);
			if (stack.isEmpty()) continue;
			Draw.round(g, x, y - 1, 18, 18, 4, bg);
			g.renderItem(stack, x + 1, y);
			if (stack.isDamageableItem()) {
				float left = 1f - stack.getDamageValue() / (float) Math.max(1, stack.getMaxDamage());
				String pct = Math.round(left * 100) + "%";
				Draw.scaledText(g, font, pct, x + 9 - Math.round(font.width(pct) * 0.3f), y - 8, 0.6f, Theme.lerp(0xFFFF4444, 0xFF44FF66, left));
			}
			x += 20;
		}
	}

	private static void effects(GuiGraphics g, LocalPlayer p, Font font, int right, int bottom, int bg) {
		int h = font.lineHeight + 5;
		int y = bottom - h;
		for (MobEffectInstance e : p.getActiveEffects()) {
			String name = e.getEffect().value().getDisplayName().getString();
			if (e.getAmplifier() > 0) name += " " + (e.getAmplifier() + 1);
			int secs = e.getDuration() / 20;
			String time = e.isInfiniteDuration() ? "**:**" : String.format("%d:%02d", secs / 60, secs % 60);
			int w = font.width(name) + font.width(time) + 18;
			int x = right - w;
			Draw.round(g, x, y, w, h, 4, bg);
			g.drawString(font, name, x + 6, y + 3, Theme.accent(), true);
			// flashes red when about to run out
			boolean low = !e.isInfiniteDuration() && secs < 10 && (System.currentTimeMillis() / 300) % 2 == 0;
			g.drawString(font, time, right - 6 - font.width(time), y + 3, low ? 0xFFFF5566 : 0xFFC8C8DC, true);
			y -= h + 2;
		}
	}

	private static void keystrokes(GuiGraphics g, Minecraft mc, Font font, int x, int y, int bg) {
		long now = System.currentTimeMillis();
		boolean l = mc.options.keyAttack.isDown();
		boolean r = mc.options.keyUse.isDown();
		if (l && !leftWas) LEFT.add(now);
		if (r && !rightWas) RIGHT.add(now);
		leftWas = l;
		rightWas = r;
		while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
		while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();

		key(g, font, "W", mc.options.keyUp, x + 22, y, 20, bg);
		key(g, font, "A", mc.options.keyLeft, x, y + 22, 20, bg);
		key(g, font, "S", mc.options.keyDown, x + 22, y + 22, 20, bg);
		key(g, font, "D", mc.options.keyRight, x + 44, y + 22, 20, bg);
		key(g, font, "L " + LEFT.size(), mc.options.keyAttack, x, y + 44, 31, bg);
		key(g, font, "R " + RIGHT.size(), mc.options.keyUse, x + 33, y + 44, 31, bg);
		key(g, font, "SPACE", mc.options.keyJump, x, y + 66, 64, bg);
	}

	private static void key(GuiGraphics g, Font font, String label, KeyMapping key, int x, int y, int w, int bg) {
		boolean down = key.isDown();
		Draw.round(g, x, y, w, 20, 4, down ? Theme.withAlpha(Theme.accent(), 0xE0) : bg);
		g.drawString(font, label, x + (w - font.width(label)) / 2, y + 6, 0xFFFFFFFF, true);
	}
}
