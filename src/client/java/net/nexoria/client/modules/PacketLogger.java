package net.nexoria.client.modules;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.List;
import java.util.ArrayList;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.protocol.Packet;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Commands;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.PacketListener;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/** Logs the names of packets going to and from the server, for debugging. Doesn't change any packet. */
public class PacketLogger extends Module implements PacketListener {
	private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

	private final BoolSetting incoming = bool("Incoming", true);
	private final BoolSetting outgoing = bool("Outgoing", true);
	private final ModeSetting filter = mode("Filter", "All", "All", "Chat", "Movement", "Inventory", "Entity", "World");
	private final BoolSetting hideMovement = bool("Hide Movement Spam", true);
	private final ModeSetting output = mode("Output", "File", "File", "Chat", "Both");
	private final NumberSetting chatPerSecond = num("Chat Lines Per Second", 20, 1, 200, 1);

	private volatile long second;
	private final AtomicInteger sent = new AtomicInteger();

	public PacketLogger() {
		super("PacketLogger", "Writes packet names to logs/nexoclient-packets.log (and optionally chat).", Category.CLIENT);
	}

	@Override
	public boolean onSend(Packet<?> packet) {
		if (outgoing.get()) log("OUT", packet);
		return true;
	}

	@Override
	public boolean onReceive(Packet<?> packet) {
		if (incoming.get()) log("IN ", packet);
		return true;
	}

	private void log(String dir, Packet<?> packet) {
		String n = packet.getClass().getSimpleName();
		if (!accept(n)) return;
		String line = dir + " " + n;
		if (!output.is("Chat")) write(LocalTime.now().format(FMT) + " " + line);
		if (!output.is("File")) {
			long now = System.currentTimeMillis() / 1000;
			if (now != second) {
				second = now;
				sent.set(0);
			}
			if (sent.getAndIncrement() < chatPerSecond.getInt()) mc.execute(() -> Commands.say("\u00a77" + line));
		}
	}

	private boolean accept(String n) {
		boolean movement = n.contains("MovePlayer") || n.contains("PlayerPosition") || n.contains("PlayerRotation") || n.contains("PlayerInput");
		if (hideMovement.get() && movement && !filter.is("Movement")) return false;
		switch (filter.get()) {
			case "Chat": return n.contains("Chat") || n.contains("Command") || n.contains("Message") || n.contains("SystemChat");
			case "Movement": return movement || n.contains("Teleport") || n.contains("Motion");
			case "Inventory": return n.contains("Container") || n.contains("SetCarried") || n.contains("SetCreative") || n.contains("PickItem") || n.contains("PlayerAction");
			case "Entity": return n.contains("Entity") || n.contains("Animate") || n.contains("Interact") || n.contains("Attack");
			case "World": return n.contains("Block") || n.contains("Chunk") || n.contains("Level") || n.contains("Section") || n.contains("Light") || n.contains("Explode");
			default: return true;
		}
	}

	// Packets arrive on the network thread, so they're only queued there; a background thread does the disk writing.
	private static final BlockingQueue<String> QUEUE = new ArrayBlockingQueue<>(20_000);
	private static Thread writer;

	private static synchronized void write(String line) {
		if (writer == null) {
			writer = new Thread(PacketLogger::drain, "nexo-packet-log");
			writer.setDaemon(true);
			writer.start();
		}
		QUEUE.offer(line); // if the disk can't keep up, lines are dropped rather than stalling the connection
	}

	private static void drain() {
		Path file = FabricLoader.getInstance().getGameDir().resolve("logs").resolve("nexoclient-packets.log");
		List<String> batch = new ArrayList<>();
		while (true) {
			try {
				batch.add(QUEUE.take());
				QUEUE.drainTo(batch, 999);
				Files.createDirectories(file.getParent());
				Files.write(file, batch, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
			} catch (InterruptedException e) {
				return;
			} catch (IOException ignored) {
				// logging must never break the game
			}
			batch.clear();
		}
	}
}
