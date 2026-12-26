package net.nexoria.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ModeSetting extends Setting {
	public final String[] modes;
	private int index;
	private int defIndex;

	public ModeSetting(String name, String def, String... modes) {
		super(name);
		this.modes = modes;
		for (int i = 0; i < modes.length; i++) {
			if (modes[i].equalsIgnoreCase(def)) index = i;
		}
		defIndex = index;
	}

	@Override
	public void reset() {
		index = defIndex;
	}

	public String get() {
		return modes[index];
	}

	public boolean is(String mode) {
		return modes[index].equalsIgnoreCase(mode);
	}

	/** Picks a mode by name; unknown names are ignored. */
	public void set(String mode) {
		for (int i = 0; i < modes.length; i++) {
			if (modes[i].equalsIgnoreCase(mode)) index = i;
		}
	}

	public void next() {
		index = (index + 1) % modes.length;
	}

	public void prev() {
		index = (index - 1 + modes.length) % modes.length;
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
			String s = element.getAsString();
			for (int i = 0; i < modes.length; i++) {
				if (modes[i].equalsIgnoreCase(s)) index = i;
			}
		}
	}
}
