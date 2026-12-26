package net.nexoria.client.gui;

import net.nexoria.client.modules.ClientModule;

public final class Theme {
	private Theme() {}

	public static final int TEXT = 0xFFFFFFFF;
	public static final int TEXT_DIM = 0xFF9A9AB0;
	public static final int ROW = 0xE8161622;
	public static final int ROW_HOVER = 0xE81F1F30;
	public static final int SETTING_ROW = 0xE80C0C16;
	public static final int PANEL_BG = 0xE8101018;

	public static int accent() {
		return accent(0);
	}

	/** Primary theme color. offset lets rows of a list get slightly different hues in Rainbow mode. */
	public static int accent(int offset) {
		switch (name()) {
			case "Ocean": return 0xFF4D9BFF;
			case "Sunset": return 0xFFFF9F43;
			case "Forest": return 0xFF3DDC84;
			case "Cherry": return 0xFFFF5566;
			case "Mono": return 0xFFE8E8F4;
			case "Rainbow": return rainbow(offset, 0);
			case "Custom": return ClientModule.INSTANCE.customColor();
			case "Midnight": return 0xFF5C6CFF;
			case "Toxic": return 0xFF9DFF3D;
			case "Lava": return 0xFFFF6A2B;
			case "Ice": return 0xFF9BE7FF;
			case "Gold": return 0xFFFFD24D;
			case "Wave": return lerp(0xFF8B6BFF, 0xFFFF6BD6, (float) (Math.sin(System.currentTimeMillis() / 600.0 + offset * 0.35) * 0.5 + 0.5));
			default: return 0xFF8B6BFF;
		}
	}

	public static int accent2() {
		return accent2(0);
	}

	/** Secondary color used for gradients. */
	public static int accent2(int offset) {
		switch (name()) {
			case "Ocean": return 0xFF3DDCC8;
			case "Sunset": return 0xFFFF5566;
			case "Forest": return 0xFFB6F24D;
			case "Cherry": return 0xFFFF6BD6;
			case "Mono": return 0xFF8A8AA0;
			case "Rainbow": return rainbow(offset, 70);
			case "Custom": return lerp(ClientModule.INSTANCE.customColor(), 0xFFFFFFFF, 0.3f);
			case "Midnight": return 0xFF9B5CFF;
			case "Toxic": return 0xFF2BFFB0;
			case "Lava": return 0xFFFF2B4E;
			case "Ice": return 0xFFD6C9FF;
			case "Gold": return 0xFFFF9B3D;
			case "Wave": return lerp(0xFFFF6BD6, 0xFF8B6BFF, (float) (Math.sin(System.currentTimeMillis() / 600.0 + offset * 0.35) * 0.5 + 0.5));
			default: return 0xFFFF6BD6;
		}
	}

	public static String name() {
		ClientModule cm = ClientModule.INSTANCE;
		return cm == null ? "Nexo" : cm.theme.get();
	}

	private static int rainbow(int offset, int shift) {
		float h = ((System.currentTimeMillis() / 18 + offset * 6L + shift) % 360) / 360f;
		return hsv(h, 0.55f, 1f);
	}

	/** Multiplies a color's alpha by f (0..1). */
	public static int mulAlpha(int color, float f) {
		int a = (int) (((color >>> 24) & 255) * Math.max(0f, Math.min(1f, f)));
		return (a << 24) | (color & 0x00FFFFFF);
	}

	public static int dark() {
		return scale(accent(), 0.5f);
	}

	public static int scale(int c, float f) {
		int r = (int) (((c >> 16) & 255) * f);
		int g = (int) (((c >> 8) & 255) * f);
		int b = (int) ((c & 255) * f);
		return 0xFF000000 | (r << 16) | (g << 8) | b;
	}

	public static int withAlpha(int c, int alpha) {
		return (alpha << 24) | (c & 0x00FFFFFF);
	}

	public static int lerp(int a, int b, float t) {
		t = Math.max(0f, Math.min(1f, t));
		int aa = (int) (((a >>> 24) & 255) * (1 - t) + ((b >>> 24) & 255) * t);
		int ar = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
		int ag = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
		int ab = (int) ((a & 255) * (1 - t) + (b & 255) * t);
		return (aa << 24) | (ar << 16) | (ag << 8) | ab;
	}

	private static int hsv(float h, float s, float v) {
		int i = (int) (h * 6);
		float f = h * 6 - i;
		float p = v * (1 - s);
		float q = v * (1 - f * s);
		float t = v * (1 - (1 - f) * s);
		float r, g, b;
		switch (i % 6) {
			case 0: r = v; g = t; b = p; break;
			case 1: r = q; g = v; b = p; break;
			case 2: r = p; g = v; b = t; break;
			case 3: r = p; g = q; b = v; break;
			case 4: r = t; g = p; b = v; break;
			default: r = v; g = p; b = q; break;
		}
		return 0xFF000000 | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
	}
}
