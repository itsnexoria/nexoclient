package net.nexoria.client.core;

import java.util.Map;

import com.google.gson.JsonObject;

/**
 * Keeps old config files working when modules/settings are renamed.
 * To rename something in a future version: bump CURRENT and add an "if (v < N)" step below.
 */
public final class Migrations {
	public static final int CURRENT = 2;

	private static final Map<String, String> THEME_RENAMES = Map.of(
		"Purple", "Nexo", "Blue", "Ocean", "Green", "Forest", "Red", "Cherry", "Orange", "Sunset", "Pink", "Cherry");

	private Migrations() {}

	public static void run(JsonObject root) {
		int v = root.has("_version") ? root.get("_version").getAsInt() : 1;

		if (v < 2) {
			// v1 -> v2: theme names changed
			String old = getString(root, "Client", "Theme");
			if (old != null && THEME_RENAMES.containsKey(old)) {
				setString(root, "Client", "Theme", THEME_RENAMES.get(old));
			}
		}
		// if (v < 3) { renameSetting(root, "Flight", "Speed", "Flight Speed"); }

		root.addProperty("_version", CURRENT);
	}

	public static void renameModule(JsonObject root, String from, String to) {
		if (root.has(from) && !root.has(to)) root.add(to, root.remove(from));
	}

	public static void renameSetting(JsonObject root, String module, String from, String to) {
		if (!root.has(module) || !root.get(module).isJsonObject()) return;
		JsonObject m = root.getAsJsonObject(module);
		if (!m.has("settings") || !m.get("settings").isJsonObject()) return;
		JsonObject s = m.getAsJsonObject("settings");
		if (s.has(from) && !s.has(to)) s.add(to, s.remove(from));
	}

	private static String getString(JsonObject root, String module, String setting) {
		try {
			return root.getAsJsonObject(module).getAsJsonObject("settings").get(setting).getAsString();
		} catch (RuntimeException e) {
			return null;
		}
	}

	private static void setString(JsonObject root, String module, String setting, String value) {
		try {
			root.getAsJsonObject(module).getAsJsonObject("settings").addProperty(setting, value);
		} catch (RuntimeException ignored) {
			// section missing
		}
	}
}
