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
	private final NumberSetting randomize = num("Randomize %", 0, 0, 50, 5);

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
		double wobble = randomize.get() > 0 ? 1.0 + ThreadLocalRandom.current().nextDouble(-randomize.get(), randomize.get()) / 100.0 : 1.0;
		double h = Math.max(0, horizontal.get() / 100.0 * wobble);
		double y = Math.max(0, vertical.get() / 100.0 * wobble);
		return new Vec3(v.x * h, v.y * y, v.z * h);
	}
}
