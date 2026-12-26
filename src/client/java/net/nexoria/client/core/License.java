package net.nexoria.client.core;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.nexoria.client.NexoClient;
import net.nexoria.client.gui.Notifications;

/**
 * Online license check.
 *
 * API_URL empty  -> licensing is OFF and every module is unlocked (use this for your own dev builds).
 * API_URL set    -> modules (except the FREE ones) only work with a valid key. Set it before building the jar you sell.
 *
 * Be realistic: a check inside a client jar can always be removed by a determined cracker. The server mod
 * (tag + server-side perks) is the part that can't be bypassed from the client.
 */
public final class License {
	/** e.g. "https://license.yourdomain.com" (no trailing slash). Empty = licensing disabled. */
	public static final String API_URL = "";

	/** Modules that work without a license. */
	private static final Set<String> FREE = Set.of("Client", "Panic", "AutoSprint", "Fullbright", "Zoom",
		"AutoRespawn", "AutoTool", "AutoEat", "AutoArmor", "AutoReconnect", "AntiAFK", "AutoFish", "Waypoints", "ChunkBorders", "LightLevel");

	private static final long GRACE_MS = 24L * 60 * 60 * 1000;
	private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

	private static volatile boolean valid;
	private static volatile String status = "Not checked yet";
	private static volatile String tier = "";
	private static volatile long expires;
	private static volatile long lastOk;
	private static volatile boolean updateAnnounced;
	private static volatile String key = "";
	/** Bumped on every check, so a slow reply for an older request (or an older key) is ignored. */
	private static volatile long generation;

	private License() {}

	public static boolean enabled() {
		return !API_URL.isEmpty();
	}

	public static boolean isValid() {
		return !enabled() || valid;
	}

	public static boolean allowed(Module m) {
		return isValid() || FREE.contains(m.name);
	}

	public static String getKey() {
		return key;
	}

	public static long getLastOk() {
		return lastOk;
	}

	/** Used by Config when loading from disk. */
	static void loadFromConfig(String k, long ok) {
		key = k == null ? "" : k;
		lastOk = ok;
		// trust a recent successful check until the server answers, so premium modules aren't switched off at startup
		valid = !key.isEmpty() && System.currentTimeMillis() - ok < GRACE_MS;
	}

	public static void setKey(String k) {
		if (!k.trim().equals(key)) { // the offline grace period belongs to the previous key
			lastOk = 0L;
			valid = false;
		}
		key = k.trim();
		Config.save();
		check();
	}

	public static String version() {
		return FabricLoader.getInstance().getModContainer(NexoClient.MOD_ID)
			.map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("0");
	}

	public static String statusLine() {
		if (!enabled()) return "Licensing is off in this build (all modules unlocked).";
		String s = valid ? "Licensed" : "Not licensed";
		if (valid && !tier.isEmpty()) s += " (" + tier + ")";
		if (valid && expires > 0) s += ", expires " + new java.util.Date(expires);
		return s + " - " + status;
	}

	/** Asks the license API (async). Safe to call often. */
	public static void check() {
		if (!enabled()) return;
		long mine = ++generation;
		if (key.isEmpty()) {
			valid = false;
			status = "No key set. Use .license <key>";
			return;
		}

		UUID id = Minecraft.getInstance().getUser().getProfileId();
		JsonObject body = new JsonObject();
		body.addProperty("key", key);
		body.addProperty("uuid", id.toString());
		body.addProperty("version", version());

		HttpRequest req = HttpRequest.newBuilder(URI.create(API_URL + "/api/client/verify"))
			.timeout(Duration.ofSeconds(8))
			.header("Content-Type", "application/json")
			.POST(HttpRequest.BodyPublishers.ofString(body.toString()))
			.build();

		// every result is applied on the game thread, and only if no newer check has started since
		HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).whenComplete((resp, err) -> Minecraft.getInstance().execute(() -> {
			if (mine != generation) return;
			apply(resp, err);
		}));
	}

	private static void apply(HttpResponse<String> resp, Throwable err) {
		if (err != null) {
			// server unreachable: keep working for a while if it was valid recently
			boolean grace = System.currentTimeMillis() - lastOk < GRACE_MS;
			valid = grace;
			status = grace ? "License server unreachable (offline grace)" : "License server unreachable";
			return;
		}
		try {
			JsonObject o = JsonParser.parseString(resp.body()).getAsJsonObject();
			boolean ok = o.has("valid") && o.get("valid").getAsBoolean();
			boolean was = valid;
			valid = ok;
			tier = o.has("tier") && !o.get("tier").isJsonNull() ? o.get("tier").getAsString() : "";
			expires = o.has("expires") && !o.get("expires").isJsonNull() ? o.get("expires").getAsLong() : 0;
			status = ok ? "ok" : reasonText(o.has("reason") ? o.get("reason").getAsString() : "?");
			if (ok) lastOk = System.currentTimeMillis();

			String latest = o.has("latestVersion") && !o.get("latestVersion").isJsonNull() ? o.get("latestVersion").getAsString() : "";
			if (ok) Config.save();
			if (ok != was) {
				Notifications.push(ok ? "License valid" : "License: " + status, ok ? 0xFF55FF88 : 0xFFFF5566);
			}
			if (!latest.isEmpty() && !latest.equals(version()) && !updateAnnounced) {
				updateAnnounced = true;
				Notifications.push("Update available: v" + latest, 0xFFFFD24D);
			}
		} catch (Exception e) {
			status = "Bad response from license server";
		}
	}

	private static String reasonText(String r) {
		switch (r) {
			case "invalid_key": return "invalid key";
			case "revoked": return "key was revoked";
			case "expired": return "key expired";
			case "bound_to_other_account": return "key belongs to another account";
			default: return r;
		}
	}
}
