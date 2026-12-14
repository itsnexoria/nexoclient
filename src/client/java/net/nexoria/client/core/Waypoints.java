package net.nexoria.client.core;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;

public final class Waypoints {
	public record Point(String name, double x, double y, double z, String dim) {}

	private static final List<Point> LIST = new ArrayList<>();

	private Waypoints() {}

	public static List<Point> all() {
		return LIST;
	}

	public static String currentDim() {
		Minecraft mc = Minecraft.getInstance();
		return mc.level == null ? "?" : mc.level.dimension().toString();
	}

	public static void add(String name, double x, double y, double z) {
		remove(name);
		LIST.add(new Point(name, x, y, z, currentDim()));
		Config.save();
	}

	public static boolean remove(String name) {
		boolean removed = LIST.removeIf(p -> p.name().equalsIgnoreCase(name));
		if (removed) Config.save();
		return removed;
	}

	static void loadRaw(List<Point> points) {
		LIST.clear();
		LIST.addAll(points);
	}
}
