package net.nexoria.client.core;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.nexoria.client.NexoClient;
import net.nexoria.client.gui.Notifications;

/**
 * Shows what changed the first time you load a build newer than the one you last saw. Entries are read
 * oldest-declared to newest; every version between your last-seen one and the current one gets listed, so
 * skipping an update (closed the game for a week) doesn't hide what happened in between.
 */
public final class Changelog {
	private static final Map<String, String[]> ENTRIES = new LinkedHashMap<>();
	static {
		ENTRIES.put("1.6.0", new String[] {"Silent Rotations (KillAura/Aimbot/AutoCrystal)", "Backtrack targeting"});
		ENTRIES.put("1.7.0", new String[] {"Predictive aim + Expand Hitbox", "AutoTotem Pre-Stage"});
		ENTRIES.put("1.8.0", new String[] {"Smarter AutoCrystal slot holding", "Loot value on StorageEsp/BaseFinder",
			"Per-server profiles now save back automatically", "In-game changelog (this message)"});
	}

	private Changelog() {}

	public static void showIfNew() {
		String last = Config.lastSeenVersion();
		String current = NexoClient.VERSION;
		if (current.equals(last) || "dev".equals(current)) return;
		boolean any = false;
		for (var e : ENTRIES.entrySet()) {
			if (isNewer(e.getKey(), last)) {
				for (String line : e.getValue()) {
					Minecraft.getInstance().execute(() -> Notifications.push(e.getKey() + ": " + line, 0xFF9A9AB4));
					any = true;
				}
			}
		}
		if (any) Minecraft.getInstance().execute(() -> Notifications.push("Updated to " + current, 0xFFFFD24D));
		Config.setLastSeenVersion(current);
	}

	/** Simple dotted-numeric compare; good enough for our own x.y.z scheme. */
	private static boolean isNewer(String version, String than) {
		if (than == null || than.isEmpty()) return true;
		String[] a = version.split("\\."), b = than.split("\\.");
		for (int i = 0; i < Math.max(a.length, b.length); i++) {
			int x = i < a.length ? Integer.parseInt(a[i]) : 0;
			int y = i < b.length ? Integer.parseInt(b[i]) : 0;
			if (x != y) return x > y;
		}
		return false;
	}
}
