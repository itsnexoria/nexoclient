package net.nexoria.client.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.nexoria.client.modules.BlockSearch;
import net.nexoria.client.modules.Xray;

/**
 * User-chosen block lists for Xray and BlockSearch, edited with ".xray ..." / ".search ..." and saved in the config.
 * The sets are replaced as a whole on every change, so render threads can read them without locking.
 */
public final class BlockLists {
	public static final String XRAY = "xray";
	public static final String SEARCH = "search";
	public static final String NUKER = "nuker";

	private static final Map<String, Set<Block>> LISTS = new java.util.concurrent.ConcurrentHashMap<>();

	private BlockLists() {}

	public static Set<Block> get(String list) {
		Set<Block> s = LISTS.get(list);
		return s == null ? Collections.emptySet() : s;
	}

	/** Registry ids ("minecraft:diamond_ore"), sorted, for saving. */
	public static List<String> ids(String list) {
		TreeSet<String> out = new TreeSet<>();
		for (Block b : get(list)) out.add(BuiltInRegistries.BLOCK.getKey(b).toString());
		return new ArrayList<>(out);
	}

	/** Replaces a list from saved ids; unknown ids are skipped. Used by the config loader. */
	static void load(String list, Collection<String> ids) {
		Set<Block> s = new LinkedHashSet<>();
		for (String id : ids) {
			Block b = parse(id);
			if (b != null) s.add(b);
		}
		LISTS.put(list, Collections.unmodifiableSet(s));
	}

	private static void set(String list, Set<Block> blocks) {
		LISTS.put(list, Collections.unmodifiableSet(blocks));
		Config.save();
		if (XRAY.equals(list)) Xray.refresh();
		else if (SEARCH.equals(list)) BlockSearch.refresh();
	}

	/** Accepts "diamond_ore" or "minecraft:diamond_ore". Returns null if there is no such block. */
	public static Block parse(String text) {
		try {
			String t = text.trim().toLowerCase(Locale.ROOT);
			Identifier id = Identifier.parse(t.contains(":") ? t : "minecraft:" + t);
			if (!BuiltInRegistries.BLOCK.containsKey(id)) return null;
			Block b = BuiltInRegistries.BLOCK.getValue(id);
			return b == Blocks.AIR ? null : b;
		} catch (RuntimeException e) {
			return null;
		}
	}

	private static String name(Block b) {
		Identifier id = BuiltInRegistries.BLOCK.getKey(b);
		return "minecraft".equals(id.getNamespace()) ? id.getPath() : id.toString();
	}

	/** Handles ".xray <args>" and ".search <args>". {@code a[0]} is the command word. */
	public static void command(String list, String[] a) {
		String cmd = "." + list;
		if (a.length < 2) {
			usage(cmd);
			return;
		}
		Set<Block> cur = new LinkedHashSet<>(get(list));
		switch (a[1].toLowerCase(Locale.ROOT)) {
			case "add": {
				List<Block> found = a.length > 2 ? parseAll(a, 2) : lookedAt();
				if (found == null) return;
				int added = 0;
				for (Block b : found) if (cur.add(b)) added++;
				set(list, cur);
				Commands.say("Added " + added + " block(s). " + cur.size() + " in the " + list + " list.");
				break;
			}
			case "remove":
			case "del": {
				List<Block> found = a.length > 2 ? parseAll(a, 2) : lookedAt();
				if (found == null) return;
				int removed = 0;
				for (Block b : found) if (cur.remove(b)) removed++;
				set(list, cur);
				Commands.say("Removed " + removed + " block(s). " + cur.size() + " left.");
				break;
			}
			case "list": {
				if (cur.isEmpty()) {
					Commands.say("The " + list + " list is empty. Add blocks with " + cmd + " add <block>");
					break;
				}
				List<String> names = new ArrayList<>();
				for (Block b : cur) names.add(name(b));
				Collections.sort(names);
				Commands.say(list + " list (" + names.size() + "): " + String.join(", ", names));
				break;
			}
			case "clear":
				set(list, new LinkedHashSet<>());
				Commands.say("Cleared the " + list + " list.");
				break;
			case "find": {
				if (a.length < 3) {
					Commands.say("Usage: " + cmd + " find <part of a block name>");
					break;
				}
				String q = a[2].toLowerCase(Locale.ROOT);
				List<String> hits = new ArrayList<>();
				for (Block b : BuiltInRegistries.BLOCK) {
					String n = name(b);
					if (n.contains(q) && b != Blocks.AIR) hits.add(n);
				}
				Collections.sort(hits);
				if (hits.isEmpty()) {
					Commands.say("No block name contains '" + a[2] + "'.");
				} else {
					int shown = Math.min(25, hits.size());
					Commands.say(hits.size() + " match(es): " + String.join(", ", hits.subList(0, shown)) + (hits.size() > shown ? " ..." : ""));
				}
				break;
			}
			case "preset": {
				if (a.length < 3) {
					Commands.say("Presets: ores, valuables, storage, redstone, nether");
					break;
				}
				Set<Block> p = preset(a[2].toLowerCase(Locale.ROOT));
				if (p == null) {
					Commands.say("Unknown preset '" + a[2] + "'. Try: ores, valuables, storage, redstone, nether");
					break;
				}
				cur.addAll(p);
				set(list, cur);
				Commands.say("Added the '" + a[2] + "' preset. " + cur.size() + " block(s) in the list.");
				break;
			}
			default:
				usage(cmd);
		}
	}

	private static void usage(String cmd) {
		Commands.say(cmd + " add <block...>   (no name = the block you look at)");
		Commands.say(cmd + " remove <block...>, " + cmd + " list, " + cmd + " clear");
		Commands.say(cmd + " find <text>   search block names;  " + cmd + " preset <ores|valuables|storage|redstone|nether>");
	}

	/** Parses a.length-from names; reports unknown names and returns null if any are bad. */
	private static List<Block> parseAll(String[] a, int from) {
		List<Block> out = new ArrayList<>();
		for (int i = from; i < a.length; i++) {
			Block b = parse(a[i]);
			if (b == null) {
				Commands.say("\u00a7cUnknown block '" + a[i] + "'. Use find to look names up.");
				return null;
			}
			out.add(b);
		}
		return out;
	}

	private static List<Block> lookedAt() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
			Commands.say("\u00a7cLook at a block first, or give a name.");
			return null;
		}
		List<Block> out = new ArrayList<>();
		out.add(mc.level.getBlockState(hit.getBlockPos()).getBlock());
		return out;
	}

	private static Set<Block> preset(String name) {
		Set<Block> out = new LinkedHashSet<>();
		for (Block b : BuiltInRegistries.BLOCK) {
			var s = b.defaultBlockState();
			String n = name(b);
			boolean match;
			switch (name) {
				case "ores":
					match = s.is(BlockTags.COAL_ORES) || s.is(BlockTags.IRON_ORES) || s.is(BlockTags.COPPER_ORES) || s.is(BlockTags.GOLD_ORES)
						|| s.is(BlockTags.REDSTONE_ORES) || s.is(BlockTags.LAPIS_ORES) || s.is(BlockTags.DIAMOND_ORES) || s.is(BlockTags.EMERALD_ORES)
						|| b == Blocks.NETHER_QUARTZ_ORE || b == Blocks.NETHER_GOLD_ORE || b == Blocks.ANCIENT_DEBRIS;
					break;
				case "valuables":
					match = s.is(BlockTags.DIAMOND_ORES) || s.is(BlockTags.EMERALD_ORES) || b == Blocks.ANCIENT_DEBRIS
						|| n.equals("diamond_block") || n.equals("emerald_block") || n.equals("netherite_block") || n.equals("beacon");
					break;
				case "storage":
					match = n.equals("chest") || n.equals("trapped_chest") || n.equals("ender_chest") || n.equals("barrel") || n.endsWith("shulker_box");
					break;
				case "redstone":
					match = s.is(BlockTags.REDSTONE_ORES) || n.equals("redstone_block") || n.equals("observer") || n.equals("piston") || n.equals("sticky_piston")
						|| n.equals("hopper") || n.equals("dispenser") || n.equals("dropper") || n.equals("comparator") || n.equals("repeater") || n.equals("tnt");
					break;
				case "nether":
					match = b == Blocks.NETHER_QUARTZ_ORE || b == Blocks.NETHER_GOLD_ORE || b == Blocks.ANCIENT_DEBRIS || n.equals("spawner") || n.equals("nether_portal")
						|| n.equals("glowstone") || n.equals("lava");
					break;
				default:
					return null;
			}
			if (match) out.add(b);
		}
		return out;
	}
}
