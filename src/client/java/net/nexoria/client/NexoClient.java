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
import net.nexoria.client.core.ModuleManager;
import net.nexoria.client.gui.ClickGuiScreen;
import net.nexoria.client.gui.Hud;
import net.nexoria.client.network.HelloPayload;

public class NexoClient implements ClientModInitializer {
	public static final String MOD_ID = "nexoclient";
	public static final String NAME = "Nexo Client";

	private static KeyMapping openGui;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		openGui = KeyBindingHelper.registerKeyBinding(
			new KeyMapping("key.nexoclient.gui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

		ModuleManager.init();
		Config.load();
		Hud.register();

		// license handshake (only sent to servers running the CheatSMP license mod)
		PayloadTypeRegistry.playC2S().register(HelloPayload.ID, HelloPayload.CODEC);
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			License.check();
			ClientModule cm = ClientModule.INSTANCE;
			if (cm != null && cm.autoProfile.get() && client.getCurrentServer() != null) {
				Config.loadProfile(client.getCurrentServer().ip); // does nothing if there is no profile for this server
			}
			if (!License.getKey().isEmpty() && ClientPlayNetworking.canSend(HelloPayload.ID)) {
				ClientPlayNetworking.send(new HelloPayload(License.getKey(), License.version()));
			}
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ModuleManager.onDisconnect());
		License.check();
		ClientSendMessageEvents.ALLOW_CHAT.register(Commands::allowChat);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openGui.consumeClick()) {
				client.setScreen(new ClickGuiScreen());
			}
			ModuleManager.tick();
		});
	}
}
