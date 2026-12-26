package net.nexoria.client;

import net.nexoria.client.modules.ClientModule;
import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.nexoria.client.core.Commands;
import net.nexoria.client.core.Config;
import net.nexoria.client.core.License;
import net.nexoria.client.core.UpdateCheck;
import net.nexoria.client.core.ModuleManager;
import net.nexoria.client.gui.ClickGuiScreen;
import net.nexoria.client.gui.WindowGuiScreen;
import net.nexoria.client.gui.Hud;
import net.nexoria.client.network.HelloPayload;

public class NexoClient implements ClientModInitializer {
	public static final String VERSION = net.fabricmc.loader.api.FabricLoader.getInstance()
		.getModContainer("nexoclient").map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("dev");

	public static final String MOD_ID = "nexoclient";
	public static final String NAME = "Nexo Client";

	private static KeyMapping openGui;
	private static KeyMapping openWindows;
	private static String lastServerIp;
	private static boolean changelogShown;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		openGui = KeyBindingHelper.registerKeyBinding(
			new KeyMapping("key.nexoclient.gui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

		openWindows = KeyBindingHelper.registerKeyBinding(
			new KeyMapping("key.nexoclient.windowgui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_CONTROL, category));

		ModuleManager.init();
		Config.load();
		Hud.register();

		// license handshake (only sent to servers running the CheatSMP license mod)
		PayloadTypeRegistry.playC2S().register(HelloPayload.ID, HelloPayload.CODEC);
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			License.check();
		UpdateCheck.runOnce();
			ClientModule cm = ClientModule.INSTANCE;
			lastServerIp = client.getCurrentServer() == null ? null : client.getCurrentServer().ip;
			if (cm != null && cm.autoProfile.get() && lastServerIp != null) {
				Config.loadProfile(lastServerIp); // does nothing if there is no profile for this server yet
			}
			if (!License.getKey().isEmpty() && ClientPlayNetworking.canSend(HelloPayload.ID)) {
				ClientPlayNetworking.send(new HelloPayload(License.getKey(), License.version()));
			}
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			net.nexoria.client.core.Tps.reset();
			ModuleManager.onDisconnect();
			// so whatever you toggled this session is there again next time you join this server, without
			// a manual .profile save - previously this only ever loaded, never wrote anything back
			ClientModule cm = ClientModule.INSTANCE;
			if (cm != null && cm.autoProfile.get() && lastServerIp != null) {
				Config.saveProfile(lastServerIp);
			}
			lastServerIp = null;
		});
		License.check();
		ClientSendMessageEvents.ALLOW_CHAT.register(Commands::allowChat);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			// a tick late so the HUD/notification system is actually up and rendering before this fires,
			// instead of racing module init on the same tick
			if (!changelogShown) {
				changelogShown = true;
				net.nexoria.client.core.Changelog.showIfNew();
			}
			while (openGui.consumeClick()) {
				client.setScreen(new ClickGuiScreen());
			}
			while (openWindows.consumeClick()) {
				client.setScreen(new WindowGuiScreen());
			}
			ModuleManager.tick();
		});
	}
}
