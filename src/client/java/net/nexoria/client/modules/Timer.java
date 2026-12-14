package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class Timer extends Module {
	public static Timer INSTANCE;

	private final NumberSetting speed = num("Speed", 1.5, 0.1, 5.0, 0.1);

	public Timer() {
		super("Timer", "Speeds up (or slows down) the whole game clock. Servers may rubber-band you.", Category.MOVEMENT);
		INSTANCE = this;
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}

	public float speed() {
		return speed.getFloat();
	}
}
