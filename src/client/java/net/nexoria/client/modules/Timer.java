package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class Timer extends Module {
	public static Timer INSTANCE;

	private final NumberSetting speed = num("Speed", 1.5, 0.1, 5.0, 0.1);
	private final BoolSetting onlyMoving = bool("Only While Moving", false);
	private final BoolSetting sneakNormal = bool("Normal While Sneaking", false);

	public Timer() {
		super("Timer", "Speeds up (or slows down) the whole game clock. Servers may rubber-band you.", Category.MOVEMENT);
		INSTANCE = this;
	}

	private static boolean moving() {
		return mc.options.keyUp.isDown() || mc.options.keyDown.isDown() || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown();
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}

	public float speed() {
		if (onlyMoving.get() && !moving()) return 1f;
		if (sneakNormal.get() && mc.player != null && mc.player.isShiftKeyDown()) return 1f;
		return speed.getFloat();
	}
}
