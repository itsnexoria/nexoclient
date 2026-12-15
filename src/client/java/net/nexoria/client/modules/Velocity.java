package net.nexoria.client.modules;

import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class Velocity extends Module {
	public static Velocity INSTANCE;

	private final NumberSetting horizontal = num("Horizontal %", 0, 0, 100, 5);
	private final NumberSetting vertical = num("Vertical %", 0, 0, 100, 5);
	private final NumberSetting chance = num("Chance %", 100, 0, 100, 5);

	public Velocity() {
		super("Velocity", "Take less (or no) knockback.", Category.COMBAT);
		INSTANCE = this;
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}

	public Vec3 scale(Vec3 v) {
		// only reduce knockback some of the time, so every hit doesn't look identical
		if (chance.get() < 100 && ThreadLocalRandom.current().nextDouble() * 100.0 >= chance.get()) return v;
		double h = horizontal.get() / 100.0;
		double y = vertical.get() / 100.0;
		return new Vec3(v.x * h, v.y * y, v.z * h);
	}
}
