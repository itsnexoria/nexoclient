package net.nexoria.client.core;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.google.gson.JsonParser;

import net.minecraft.client.Minecraft;
import net.nexoria.client.NexoClient;
import net.nexoria.client.gui.Notifications;

/** Pings the license server once per session for the latest version number and nudges you if you're behind. */
public final class UpdateCheck {
	private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

	private UpdateCheck() {}

	public static void runOnce() {
		if (License.API_URL.isEmpty()) return;
		Thread.ofVirtual().name("nexo-update-check").start(UpdateCheck::check);
	}

	private static void check() {
		try {
			HttpRequest req = HttpRequest.newBuilder(URI.create(License.API_URL + "/api/client/version")).timeout(Duration.ofSeconds(5)).GET().build();
			HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
			if (res.statusCode() != 200) return;
			String latest = JsonParser.parseString(res.body()).getAsJsonObject().get("version").getAsString();
			if (!latest.isEmpty() && !latest.equals(NexoClient.VERSION)) {
				Minecraft.getInstance().execute(() ->
					Notifications.push("Update available: " + latest + " (you have " + NexoClient.VERSION + ")", 0xFFFFD24D));
			}
		} catch (Exception ignored) {
			// no internet, server down, etc. - silently skip, this is a nice-to-have
		}
	}
}
