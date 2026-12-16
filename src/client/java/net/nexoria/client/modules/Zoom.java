package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class Zoom extends Module {
	public static Zoom INSTANCE;

	private final NumberSetting factor = num("Zoom", 4.0, 1.5, 30.0, 0.5);
	private final BoolSetting smooth = bool("Smooth Zoom", true);
	private final NumberSetting smoothSpeed = num("Smooth Speed", 0.3, 0.05, 1.0, 0.05);
	private float cur = 1f;

	public Zoom() {
		super("Zoom", "Zoom in like a spyglass. Bind it to a key and toggle.", Category.RENDER);
		INSTANCE = this;
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}

	@Override
	protected void onEnable() {
		cur = smooth.get() ? 1f : factor.getFloat();
	}

	@Override
	public void onTick() {
		float target = factor.getFloat();
		cur = smooth.get() ? cur + (target - cur) * smoothSpeed.getFloat() : target;
	}

	public float factor() {
		return Math.max(1f, cur);
	}
}
