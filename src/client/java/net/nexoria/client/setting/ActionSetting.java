package net.nexoria.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;

/** A button row in a module's options. It holds no value: clicking it runs something (usually a .command). */
public class ActionSetting extends Setting {
	public final String tip;
	public final Runnable run;

	public ActionSetting(String name, String tip, Runnable run) {
		super(name);
		this.tip = tip;
		this.run = run;
	}

	@Override
	public JsonElement toJson() {
		return JsonNull.INSTANCE;
	}

	@Override
	public void fromJson(JsonElement element) {
		// nothing to load
	}

	@Override
	public void reset() {
		// nothing to reset
	}
}
