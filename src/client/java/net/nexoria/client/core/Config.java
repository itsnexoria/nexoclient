package net.nexoria.client.core;

import net.nexoria.client.setting.ActionSetting;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.loader.api.FabricLoader;
import net.nexoria.client.setting.Setting;

public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static boolean loading;
	private static String lastSeenVersion = "";

	public static String lastSeenVersion() {
		return lastSeenVersion;
	}

	public static void setLastSeenVersion(String v) {
		lastSeenVersion = v;
		save();
	}

	private Config() {}

	public static boolean isLoading() {
		return loading;
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("nexoclient.json");
	}

	private static Path profileDir() {
		return FabricLoader.getInstance().getConfigDir().resolve("nexoclient-profiles");
	}

	// ------------------------------------------------------------ main config

	public static void load() {
		Path p = path();
		if (!Files.exists(p)) return;
		loading = true;
		try (Reader r = Files.newBufferedReader(p)) {
			apply(JsonParser.parseReader(r).getAsJsonObject(), false, true);
		} catch (Exception e) {
			ModuleManager.LOGGER.error("Could not load config - keeping a backup and starting fresh", e);
			try {
				Files.copy(p, p.resolveSibling("nexoclient.json.bak"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ignored) {
				// nothing else we can do
			}
		} finally {
			loading = false;
		}
	}

	public static void save() {
		if (loading) return;
		write(path(), build(true));
	}

	// ------------------------------------------------------------ profiles

	public static boolean saveProfile(String name) {
		try {
			Files.createDirectories(profileDir());
		} catch (IOException e) {
			return false;
		}
		return write(profileDir().resolve(safe(name) + ".json"), build(false));
	}

	/** Loads a profile and actually toggles modules on/off to match it. */
	public static boolean loadProfile(String name) {
		Path p = profileDir().resolve(safe(name) + ".json");
		if (!Files.exists(p)) return false;
		loading = true;
		try (Reader r = Files.newBufferedReader(p)) {
			apply(JsonParser.parseReader(r).getAsJsonObject(), true, false);
		} catch (Exception e) {
			ModuleManager.LOGGER.error("Could not load profile", e);
			return false;
		} finally {
			loading = false;
		}
		save();
		return true;
	}

	public static List<String> profiles() {
		List<String> out = new ArrayList<>();
		if (!Files.isDirectory(profileDir())) return out;
		try (Stream<Path> s = Files.list(profileDir())) {
			s.forEach(f -> {
				String n = f.getFileName().toString();
				if (n.endsWith(".json")) out.add(n.substring(0, n.length() - 5));
			});
		} catch (IOException ignored) {
			// no profiles
		}
		return out;
	}

	private static String safe(String name) {
		return name.replaceAll("[^a-zA-Z0-9_-]", "_");
	}

	// ------------------------------------------------------------ json

	private static JsonObject build(boolean extras) {
		JsonObject root = new JsonObject();
		root.addProperty("_version", Migrations.CURRENT);
		for (Module m : ModuleManager.MODULES) {
			JsonObject o = new JsonObject();
			o.addProperty("enabled", m.isEnabled());
			o.addProperty("key", m.getKey());
			JsonObject so = new JsonObject();
			for (Setting s : m.settings) {
				if (!(s instanceof ActionSetting)) so.add(s.name, s.toJson()); // buttons hold no value
			}
			o.add("settings", so);
			root.add(m.name, o);
		}
		if (!extras) return root;

		root.addProperty("_lastSeenVersion", lastSeenVersion);

		JsonObject go = new JsonObject();
		for (Category c : Category.values()) {
			GuiState.Panel st = GuiState.get(c);
			if (st.x < 0) continue;
			JsonObject po = new JsonObject();
			po.addProperty("x", st.x);
			po.addProperty("y", st.y);
			po.addProperty("collapsed", st.collapsed);
			go.add(c.name(), po);
		}
		root.add("_gui", go);

		JsonArray fa = new JsonArray();
		for (String n : Friends.all()) fa.add(n);
		root.add("_friends", fa);

		JsonArray wa = new JsonArray();
		for (Waypoints.Point p : Waypoints.all()) {
			JsonObject o = new JsonObject();
			o.addProperty("name", p.name());
			o.addProperty("x", p.x());
			o.addProperty("y", p.y());
			o.addProperty("z", p.z());
			o.addProperty("dim", p.dim());
			wa.add(o);
		}
		root.add("_waypoints", wa);

		JsonObject bl = new JsonObject();
		for (String list : new String[] {BlockLists.XRAY, BlockLists.SEARCH, BlockLists.NUKER}) {
			JsonArray arr = new JsonArray();
			for (String id : BlockLists.ids(list)) arr.add(id);
			bl.add(list, arr);
		}
		root.add("_blocklists", bl);

		JsonObject ul = new JsonObject();
		for (String list : UserLists.names()) {
			JsonArray arr = new JsonArray();
			for (String v : UserLists.get(list)) arr.add(v);
			ul.add(list, arr);
		}
		root.add("_lists", ul);

		JsonObject lo = new JsonObject();
		lo.addProperty("key", License.getKey());
		lo.addProperty("lastOk", License.getLastOk());
		root.add("_license", lo);
		return root;
	}

	private static void apply(JsonObject root, boolean fireToggles, boolean extras) {
		Migrations.run(root);
		// Every section is applied on its own, so one malformed entry can't throw away the rest of the config
		// (the next save would then overwrite the user's file with defaults).
		if (extras) {
			section("last seen version", () -> {
				if (root.has("_lastSeenVersion")) lastSeenVersion = root.get("_lastSeenVersion").getAsString();
			});
			section("license", () -> {
				if (root.has("_license")) {
					JsonObject lo = root.getAsJsonObject("_license");
					License.loadFromConfig(lo.has("key") ? lo.get("key").getAsString() : "", lo.has("lastOk") ? lo.get("lastOk").getAsLong() : 0L);
				}
			});
			section("friends", () -> {
				if (root.has("_friends")) {
					List<String> names = new ArrayList<>();
					for (JsonElement e : root.getAsJsonArray("_friends")) names.add(e.getAsString());
					Friends.loadRaw(names);
				}
			});
			section("waypoints", () -> {
				if (root.has("_waypoints")) {
					List<Waypoints.Point> pts = new ArrayList<>();
					for (JsonElement e : root.getAsJsonArray("_waypoints")) {
						try {
							JsonObject o = e.getAsJsonObject();
							pts.add(new Waypoints.Point(o.get("name").getAsString(), o.get("x").getAsDouble(),
								o.get("y").getAsDouble(), o.get("z").getAsDouble(), o.get("dim").getAsString()));
						} catch (RuntimeException bad) {
							ModuleManager.LOGGER.warn("Skipping a broken waypoint in the config", bad);
						}
					}
					Waypoints.loadRaw(pts);
				}
			});
			section("block lists", () -> {
				if (root.has("_blocklists")) {
					JsonObject bo = root.getAsJsonObject("_blocklists");
					for (String list : new String[] {BlockLists.XRAY, BlockLists.SEARCH, BlockLists.NUKER}) {
						if (!bo.has(list)) continue;
						List<String> ids = new ArrayList<>();
						for (JsonElement e : bo.getAsJsonArray(list)) ids.add(e.getAsString());
						BlockLists.load(list, ids);
					}
				}
			});
			section("user lists", () -> {
				if (root.has("_lists")) {
					JsonObject uo = root.getAsJsonObject("_lists");
					for (String list : uo.keySet()) {
						List<String> vals = new ArrayList<>();
						for (JsonElement e : uo.getAsJsonArray(list)) vals.add(e.getAsString());
						UserLists.load(list, vals);
					}
				}
			});
			section("gui", () -> {
				if (root.has("_gui")) {
					JsonObject go = root.getAsJsonObject("_gui");
					for (Category c : Category.values()) {
						if (!go.has(c.name())) continue;
						JsonObject po = go.getAsJsonObject(c.name());
						GuiState.Panel st = GuiState.get(c);
						if (po.has("x")) st.x = po.get("x").getAsInt();
						if (po.has("y")) st.y = po.get("y").getAsInt();
						if (po.has("collapsed")) {
							st.collapsed = po.get("collapsed").getAsBoolean();
							st.anim = st.collapsed ? 0f : 1f;
						}
					}
				}
			});
		}

		for (Module m : ModuleManager.MODULES) {
			section("module " + m.name, () -> applyModule(root, m, fireToggles));
		}
	}

	private static void applyModule(JsonObject root, Module m, boolean fireToggles) {
		if (!root.has(m.name)) return;
		JsonObject o = root.getAsJsonObject(m.name);
		if (o.has("key")) m.setKey(o.get("key").getAsInt());
		if (o.has("settings")) {
			JsonObject so = o.getAsJsonObject("settings");
			for (Setting s : m.settings) {
				if (so.has(s.name)) s.fromJson(so.get(s.name));
			}
		}
		if (o.has("enabled")) {
			boolean en = o.get("enabled").getAsBoolean();
			if (fireToggles) m.setEnabled(en);
			else m.loadState(en);
		}
	}

	private static void section(String what, Runnable r) {
		try {
			r.run();
		} catch (RuntimeException e) {
			ModuleManager.LOGGER.warn("Config: could not read {} - using defaults for it", what, e);
		}
	}

	/** Writes to a temp file first, then moves it over the real one, so a crash mid-write can't leave a half-written config. */
	private static boolean write(Path p, JsonObject root) {
		Path tmp = p.resolveSibling(p.getFileName() + ".tmp");
		try {
			try (Writer w = Files.newBufferedWriter(tmp)) {
				GSON.toJson(root, w);
			}
			try {
				Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING);
			}
			return true;
		} catch (IOException e) {
			ModuleManager.LOGGER.error("Could not save config", e);
			return false;
		}
	}
}
