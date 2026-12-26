package net.nexoria.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Small toast notifications in the bottom-right corner. */
public final class Notifications {
	private static final long LIFE = 2400;
	private static final List<Note> NOTES = new ArrayList<>();

	private record Note(String text, int color, long start) {}

	private Notifications() {}

	public static void push(String text, int color) {
		NOTES.add(new Note(text, color, System.currentTimeMillis()));
		while (NOTES.size() > 6) NOTES.remove(0);
	}

	public static void render(GuiGraphics g, Minecraft mc) {
		if (NOTES.isEmpty()) return;
		Font font = mc.font;
		long now = System.currentTimeMillis();
		int sw = mc.getWindow().getGuiScaledWidth();
		int sh = mc.getWindow().getGuiScaledHeight();

		int y = sh - 44;
		for (int i = NOTES.size() - 1; i >= 0; i--) {
			Note n = NOTES.get(i);
			long age = now - n.start();
			if (age > LIFE) {
				NOTES.remove(i);
				continue;
			}
			float in = Math.min(1f, age / 220f);
			float out = Math.min(1f, (LIFE - age) / 300f);
			float a = Math.min(in, out);
			int w = font.width(n.text()) + 28;
			int x = sw - Math.round(w * (1f - (1f - in) * (1f - in))) - 6; // eases in from the right
			Draw.shadow(g, x, y, w, 22, 6, Math.round(80 * a));
			Draw.round(g, x, y, w, 22, 6, Theme.mulAlpha(0xF0151526, a), Theme.mulAlpha(0xF00D0D18, a), Draw.ALL);
			Draw.circle(g, x + 11, y + 10, 3, Theme.mulAlpha(n.color(), a));
			if (a > 0.15f) g.drawString(font, n.text(), x + 19, y + 6, Theme.mulAlpha(0xFFFFFFFF, a), true);
			float left = Math.max(0f, 1f - age / (float) LIFE); // time remaining
			g.fill(x + 6, y + 19, x + 6 + Math.round((w - 12) * left), y + 20, Theme.mulAlpha(n.color(), a));
			y -= 26;
		}
	}
}
