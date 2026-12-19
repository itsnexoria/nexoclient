package net.nexoria.client.modules;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

/** When you get disconnected, counts down and joins the same server again. Click the button to cancel. */
public class AutoReconnect extends Module {
	private static AutoReconnect instance;
	private static ServerData last;
	private static int attempts;

	private final NumberSetting waitSeconds = num("Wait (sec)", 5, 1, 120, 1);
	private final NumberSetting maxAttempts = num("Max Attempts (0 = unlimited)", 10, 0, 50, 1);

	public AutoReconnect() {
		super("AutoReconnect", "Rejoins the server after a disconnect, with a cancel button on the screen.", Category.CLIENT);
		instance = this;
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			if (client.getCurrentServer() != null) last = client.getCurrentServer();
			attempts = 0;
		});
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			AutoReconnect m = instance;
			if (m != null && m.isEnabled() && last != null && screen instanceof DisconnectedScreen) m.attach(client, screen, width, height);
		});
	}

	private void attach(Minecraft client, Screen screen, int width, int height) {
		boolean[] cancelled = {maxAttempts.getInt() > 0 && attempts >= maxAttempts.getInt()};
		int[] ticks = {waitSeconds.getInt() * 20};
		Button button = Button.builder(Component.literal(cancelled[0] ? "Reconnect now" : "Reconnecting..."), b -> {
			if (cancelled[0]) {
				reconnect(client);
			} else {
				cancelled[0] = true;
				b.setMessage(Component.literal("Cancelled - click to reconnect now"));
			}
		}).bounds(width / 2 - 100, height - 34, 200, 20).build();
		Screens.getButtons(screen).add(button);

		ScreenEvents.afterTick(screen).register(s -> {
			if (cancelled[0]) return;
			int left = ticks[0]--;
			button.setMessage(Component.literal("Reconnecting in " + (int) Math.ceil(left / 20.0) + "s (click to cancel)"));
			if (left <= 0) {
				cancelled[0] = true;
				reconnect(client);
			}
		});
	}

	private static void reconnect(Minecraft client) {
		if (last == null) return;
		attempts++;
		ConnectScreen.startConnecting(new JoinMultiplayerScreen(new TitleScreen()), client, ServerAddress.parseString(last.ip), last, false, null);
	}
}
