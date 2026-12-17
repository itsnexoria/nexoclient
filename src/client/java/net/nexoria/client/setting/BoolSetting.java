package net.nexoria.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class BoolSetting extends Setting {
	private boolean value;
	private final boolean def;

	public BoolSetting(String name, boolean value) {
		super(name);
		this.value = value;
		this.def = value;
	}

	@Override
	public void reset() {
		value = def;
	}

	public boolean get() {
		return value;
	}

	public void set(boolean value) {
		this.value = value;
	}

	public void toggle() {
		this.value = !this.value;
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(value);
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean()) {
			value = element.getAsBoolean();
		}
	}
}
