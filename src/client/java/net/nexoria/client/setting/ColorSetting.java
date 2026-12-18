package net.nexoria.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import net.minecraft.util.Mth;

/** A colour picked with hue / saturation / brightness sliders in the GUI. Saved as a plain RGB number. */
public class ColorSetting extends Setting {
	private float h;
	private float s;
	private float v;
	private final int def;

	public ColorSetting(String name, int rgb) {
		super(name);
		this.def = rgb & 0xFFFFFF;
		setRgb(def);
	}

	/** RGB without alpha. */
	public int rgb() {
		return Mth.hsvToRgb(h, s, v) & 0xFFFFFF;
	}

	/** RGB with full alpha, ready to draw with. */
	public int argb() {
		return 0xFF000000 | rgb();
	}

	public float hue() {
		return h;
	}

	public float saturation() {
		return s;
	}

	public float brightness() {
		return v;
	}

	/** which: 0 = hue, 1 = saturation, 2 = brightness; value 0 to 1. */
	public void setComponent(int which, float value) {
		float f = Mth.clamp(value, 0f, 1f);
		if (which == 0) h = f;
		else if (which == 1) s = f;
		else v = f;
	}

	public void setRgb(int rgb) {
		float r = ((rgb >> 16) & 0xFF) / 255f;
		float g = ((rgb >> 8) & 0xFF) / 255f;
		float b = (rgb & 0xFF) / 255f;
		float max = Math.max(r, Math.max(g, b));
		float min = Math.min(r, Math.min(g, b));
		float d = max - min;
		v = max;
		s = max == 0f ? 0f : d / max;
		if (d == 0f) {
			h = 0f;
		} else if (max == r) {
			h = ((g - b) / d + (g < b ? 6f : 0f)) / 6f;
		} else if (max == g) {
			h = ((b - r) / d + 2f) / 6f;
		} else {
			h = ((r - g) / d + 4f) / 6f;
		}
	}

	@Override
	public void reset() {
		setRgb(def);
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(rgb());
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) setRgb(element.getAsInt());
	}
}
