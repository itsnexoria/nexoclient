package net.nexoria.client.modules;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;

/** Saves all chat to .minecraft/logs/nexoclient-chat.log while enabled. */
public class ChatLogger extends Module {
	private static ChatLogger instance;
	private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	private final BoolSetting timestamps = bool("Timestamps", true);
	private final BoolSetting dailyFiles = bool("One File Per Day", false);
	private final BoolSetting skipEmpty = bool("Skip Empty Lines", true);
	private final BoolSetting onlyMentions = bool("Only Lines With My Name", false);

	public ChatLogger() {
		super("ChatLogger", "Writes every chat message to logs/nexoclient-chat.log.", Category.CLIENT);
		instance = this;
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (!overlay) log(message.getString());
		});
		ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, time) -> log(message.getString()));
	}

	private static void log(String text) {
		if (instance == null || !instance.isEnabled()) return;
		if (instance.skipEmpty.get() && text.isBlank()) return;
		if (instance.onlyMentions.get()) {
			String me = net.minecraft.client.Minecraft.getInstance().getUser().getName();
			if (!text.toLowerCase().contains(me.toLowerCase())) return;
		}
		String name = instance.dailyFiles.get() ? "nexoclient-chat-" + java.time.LocalDate.now() + ".log" : "nexoclient-chat.log";
		Path file = FabricLoader.getInstance().getGameDir().resolve("logs").resolve(name);
		String prefix = instance.timestamps.get() ? "[" + LocalDateTime.now().format(FMT) + "] " : "";
		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, prefix + text + System.lineSeparator(),
				StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException ignored) {
			// logging must never crash the game
		}
	}
}
