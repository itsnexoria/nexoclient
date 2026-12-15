package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class Zoom extends Module {
	public static Zoom INSTANCE;

	private final NumberSetting factor = num("Zoom", 4.0, 1.5, 30.0, 0.5);

	public Zoom() {
		super("Zoom", "Zoom in like a spyglass. Bind it to a key and toggle.", Category.RENDER);
		INSTANCE = this;
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}

	public float factor() {
		return factor.getFloat();
	}
}
