package net.nexoria.client.modules;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Commands;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/** Tells you when players come into (or leave) range, and when valuable items drop nearby. Can also write a log file. */
public class EntityLogger extends Module {
	private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	private final BoolSetting players = bool("Players", true);
	private final BoolSetting leaving = bool("Report Players Leaving", true);
	private final BoolSetting friends = bool("Include Friends", false);
	private final BoolSetting items = bool("Valuable Items", true);
	private final NumberSetting range = num("Range", 128, 16, 512, 16);
	private final NumberSetting every = num("Check Every (ticks)", 10, 1, 40, 1);
	private final ModeSetting output = mode("Output", "Chat", "Chat", "File", "Both");

	private final Map<UUID, String> nearPlayers = new HashMap<>();
	private final Set<Integer> seenItems = new HashSet<>();
	private int timer;

	public EntityLogger() {
		super("EntityLogger", "Alerts when players enter or leave range and when valuable items drop nearby.", Category.CLIENT);
	}

	@Override
	public void onTick() {
		if (timer-- > 0) return;
		timer = every.getInt();
		double r = range.get();

		if (players.get()) {
			Set<UUID> now = new HashSet<>();
			for (Player o : mc.level.players()) {
				if (o == mc.player || (!friends.get() && Friends.is(o))) continue;
				if (o.distanceToSqr(mc.player) > r * r) continue;
				now.add(o.getUUID());
				if (nearPlayers.put(o.getUUID(), o.getName().getString()) == null) {
					report("\u00a7e" + o.getName().getString() + "\u00a7f came into range \u00a77(" + Math.round(o.distanceTo(mc.player)) + "m at "
						+ (int) o.getX() + " " + (int) o.getY() + " " + (int) o.getZ() + ")");
				}
			}
			nearPlayers.entrySet().removeIf(e -> {
				if (now.contains(e.getKey())) return false;
				if (leaving.get()) report("\u00a77" + e.getValue() + " left range");
				return true;
			});
		}

		if (items.get()) {
			Set<Integer> now = new HashSet<>();
			for (Entity e : mc.level.getEntities(mc.player, mc.player.getBoundingBox().inflate(Math.min(r, 128)), x -> x instanceof ItemEntity)) {
				ItemEntity ie = (ItemEntity) e;
				if (!valuable(BuiltInRegistries.ITEM.getKey(ie.getItem().getItem()).getPath()) && !ie.getItem().isEnchanted()) continue;
				now.add(e.getId());
				if (seenItems.add(e.getId())) {
					report("\u00a76" + ie.getItem().getCount() + "x " + ie.getItem().getHoverName().getString() + "\u00a7f dropped \u00a77(" + Math.round(e.distanceTo(mc.player)) + "m at "
						+ (int) e.getX() + " " + (int) e.getY() + " " + (int) e.getZ() + ")");
				}
			}
			seenItems.retainAll(now);
		}
	}

	private static boolean valuable(String id) {
		return id.contains("diamond") || id.contains("netherite") || id.contains("totem") || id.equals("elytra") || id.contains("enchanted_golden_apple")
			|| id.contains("ancient_debris") || id.contains("shulker_box") || id.equals("beacon") || id.equals("nether_star") || id.contains("emerald_block");
	}

	private void report(String line) {
		if (!output.is("File")) Commands.say(line);
		if (!output.is("Chat")) write(line.replaceAll("\u00a7.", ""));
	}

	private static void write(String line) {
		Path file = FabricLoader.getInstance().getGameDir().resolve("logs").resolve("nexoclient-entities.log");
		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, "[" + LocalDateTime.now().format(FMT) + "] " + line + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException ignored) {
			// logging must never break the game
		}
	}

	@Override
	protected void onDisable() {
		nearPlayers.clear();
		seenItems.clear();
	}

	@Override
	public void onWorldLeave() {
		nearPlayers.clear();
		seenItems.clear();
	}
}
