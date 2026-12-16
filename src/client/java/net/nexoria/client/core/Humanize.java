package net.nexoria.client.core;

import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.client.Minecraft;

/**
 * Small helpers that make automated actions look like a person did them: uneven timing,
 * a little aim wobble, and rotations that line up with what a real mouse can produce.
 */
public final class Humanize {
	private Humanize() {}

	public static double gauss() {
		return ThreadLocalRandom.current().nextGaussian();
	}

	/** True roughly {@code percent} % of the time (0-100). */
	public static boolean chance(double percent) {
		if (percent >= 100.0) return true;
		if (percent <= 0.0) return false;
		return ThreadLocalRandom.current().nextDouble() * 100.0 < percent;
	}

	/** Random whole number of ticks in [min, max] (swaps them if given the wrong way round). */
	public static int between(int min, int max) {
		if (max < min) {
			int t = min;
			min = max;
			max = t;
		}
		return min == max ? min : ThreadLocalRandom.current().nextInt(min, max + 1);
	}

	/** Random value in [min, max]. */
	public static double between(double min, double max) {
		if (max < min) {
			double t = min;
			min = max;
			max = t;
		}
		return min == max ? min : ThreadLocalRandom.current().nextDouble(min, max);
	}

	/**
	 * Real mouse movement comes in steps of a fixed size that depends on your sensitivity setting.
	 * Snapping a rotation change to that step size removes the "too perfect" angles a script would produce.
	 */
	public static float gcdSnap(float from, float to) {
		double sens = Minecraft.getInstance().options.sensitivity().get();
		double f = sens * 0.6 + 0.2;
		double step = f * f * f * 8.0 * 0.15;
		if (step <= 1.0E-6) return to;
		return from + (float) (Math.round((to - from) / step) * step);
	}
}
