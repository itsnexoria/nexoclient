package net.nexoria.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Tiny, cheap 2D toolkit. Rounded corners are pixel-stepped (a handful of fills per rect), no per-pixel work. */
public final class Draw {
	public static final int TL = 1, TR = 2, BL = 4, BR = 8;
	public static final int ALL = 15, TOP = TL | TR, BOTTOM = BL | BR, LEFT = TL | BL, RIGHT = TR | BR;

	private static final int MAX_R = 7;
	private static final int[][] INSETS = new int[MAX_R + 1][];
	private static final int[] STEPS = new int[MAX_R + 1]; // number of rows per corner that have a non-zero inset

	static {
		for (int r = 1; r <= MAX_R; r++) {
			int[] a = new int[r];
			int steps = 0;
			for (int i = 0; i < r; i++) {
				double dy = r - i - 0.5;
				a[i] = (int) Math.round(r - Math.sqrt(r * (double) r - dy * dy));
				if (a[i] > 0) steps = i + 1;
			}
			INSETS[r] = a;
			STEPS[r] = steps;
		}
	}

	private Draw() {}

	public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
		round(g, x, y, w, h, r, color, color, ALL);
	}

	public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color, int mask) {
		round(g, x, y, w, h, r, color, color, mask);
	}

	/** Rounded rect. c1 = top color, c2 = bottom color (gradient is only smooth in the straight middle part). */
	public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int c1, int c2, int mask) {
		if (w <= 0 || h <= 0) return;
		r = Math.min(r, Math.min(Math.min(w, h) / 2, MAX_R));
		if (r <= 0) {
			fillV(g, x, y, x + w, y + h, c1, c2);
			return;
		}
		int[] ins = INSETS[r];
		int steps = STEPS[r];
		int topSteps = (mask & TOP) != 0 ? steps : 0;
		int botSteps = (mask & BOTTOM) != 0 ? steps : 0;

		for (int i = 0; i < topSteps; i++) {
			int il = (mask & TL) != 0 ? ins[i] : 0;
			int ir = (mask & TR) != 0 ? ins[i] : 0;
			g.fill(x + il, y + i, x + w - ir, y + i + 1, c1 == c2 ? c1 : Theme.lerp(c1, c2, i / (float) h));
		}
		for (int i = 0; i < botSteps; i++) {
			int il = (mask & BL) != 0 ? ins[i] : 0;
			int ir = (mask & BR) != 0 ? ins[i] : 0;
			int row = h - 1 - i;
			g.fill(x + il, y + row, x + w - ir, y + row + 1, c1 == c2 ? c1 : Theme.lerp(c1, c2, row / (float) h));
		}
		int cy1 = y + topSteps;
		int cy2 = y + h - botSteps;
		if (cy2 > cy1) {
			fillV(g, x, cy1, x + w, cy2, c1 == c2 ? c1 : Theme.lerp(c1, c2, topSteps / (float) h),
				c1 == c2 ? c2 : Theme.lerp(c1, c2, (h - botSteps) / (float) h));
		}
	}

	private static void fillV(GuiGraphics g, int x1, int y1, int x2, int y2, int c1, int c2) {
		if (y2 <= y1 || x2 <= x1) return;
		if (c1 == c2) g.fill(x1, y1, x2, y2, c1);
		else g.fillGradient(x1, y1, x2, y2, c1, c2);
	}

	public static void circle(GuiGraphics g, int cx, int cy, int radius, int color) {
		round(g, cx - radius, cy - radius, radius * 2, radius * 2, radius, color);
	}

	/** Cheap soft shadow: one translucent, slightly larger rounded rect. */
	public static void shadow(GuiGraphics g, int x, int y, int w, int h, int r, int alpha) {
		round(g, x - 2, y - 1, w + 4, h + 4, r + 2, alpha << 24);
	}

	/** Horizontal gradient bar (few segments, use sparingly). */
	public static void hGradient(GuiGraphics g, int x, int y, int w, int h, int left, int right) {
		int seg = 8;
		for (int i = 0; i < w; i += seg) {
			int e = Math.min(w, i + seg);
			g.fill(x + i, y, x + e, y + h, Theme.lerp(left, right, i / (float) Math.max(1, w - 1)));
		}
	}

	public static void scaledText(GuiGraphics g, Font font, String s, int x, int y, float scale, int color) {
		g.pose().pushMatrix();
		g.pose().translate((float) x, (float) y);
		g.pose().scale(scale);
		g.drawString(font, s, 0, 0, color, true);
		g.pose().popMatrix();
	}

	/** Straight line of the given thickness (drawn as a rotated rectangle). */
	public static void line(GuiGraphics g, float x1, float y1, float x2, float y2, int color, int thickness) {
		float dx = x2 - x1;
		float dy = y2 - y1;
		float len = (float) Math.sqrt(dx * dx + dy * dy);
		if (len < 1f) return;
		g.pose().pushMatrix();
		g.pose().translate(x1, y1);
		g.pose().rotate((float) Math.atan2(dy, dx));
		g.pose().translate(0f, -thickness / 2f);
		g.fill(0, 0, (int) Math.ceil(len), thickness, color);
		g.pose().popMatrix();
	}

	/** 1px rectangle outline. */
	public static void outline(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
		g.fill(x1, y1, x2, y1 + 1, color);
		g.fill(x1, y2 - 1, x2, y2, color);
		g.fill(x1, y1 + 1, x1 + 1, y2 - 1, color);
		g.fill(x2 - 1, y1 + 1, x2, y2 - 1, color);
	}
}
