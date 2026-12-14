package net.nexoria.client.core;

import java.util.Set;
import java.util.TreeSet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Friends are skipped by KillAura, Aimbot and TriggerBot. Managed with .friend commands. */
public final class Friends {
	private static final Set<String> NAMES = new TreeSet<>();

	private Friends() {}

	public static boolean add(String name) {
		boolean added = NAMES.add(name.toLowerCase());
		if (added) Config.save();
		return added;
	}

	public static boolean remove(String name) {
		boolean removed = NAMES.remove(name.toLowerCase());
		if (removed) Config.save();
		return removed;
	}

	public static Set<String> all() {
		return NAMES;
	}

	public static boolean is(Entity e) {
		return e instanceof Player && NAMES.contains(e.getName().getString().toLowerCase());
	}

	static void loadRaw(Iterable<String> names) {
		NAMES.clear();
		for (String n : names) NAMES.add(n.toLowerCase());
	}
}
