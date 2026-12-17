package net.nexoria.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class NumberSetting extends Setting {
	public final double min;
	public final double max;
	public final double step;
	private double value;
	private final double def;

	public NumberSetting(String name, double value, double min, double max, double step) {
		super(name);
		this.value = value;
		this.def = value;
		this.min = min;
		this.max = max;
		this.step = step;
	}

	@Override
	public void reset() {
		value = def;
	}

	public double get() {
		return value;
	}

	public float getFloat() {
		return (float) value;
	}

	public int getInt() {
		return (int) Math.round(value);
	}

	public void set(double v) {
		v = Math.max(min, Math.min(max, v));
		if (step > 0) {
			v = Math.round(v / step) * step;
		}
		this.value = Math.max(min, Math.min(max, v));
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(value);
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
			set(element.getAsDouble());
		}
	}
}
