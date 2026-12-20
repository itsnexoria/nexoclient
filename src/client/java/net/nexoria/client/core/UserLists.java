package net.nexoria.client.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Small named lists of text that the user edits with commands (macro binds, chat filter words, auto-replies...).
 * Stored in the config. Each change swaps in a fresh list, so other threads can read without locking.
 */
public final class UserLists {
	public static final String BINDS = "binds";
	public static final String FILTER = "filter";
	public static final String AUTOREPLY = "autoreply";
	public static final String LOOT = "loot";
	public static final String STASH = "stash";
	public static final String BREW = "brew";
	public static final String TRADE = "trade";
	public static final String SIGN = "sign";

	private static final Map<String, List<String>> LISTS = new java.util.concurrent.ConcurrentHashMap<>();

	private UserLists() {}

	public static List<String> get(String list) {
		List<String> l = LISTS.get(list);
		return l == null ? Collections.emptyList() : l;
	}

	public static Collection<String> names() {
		return new ArrayList<>(LISTS.keySet());
	}

	/** Config loader. */
	static void load(String list, Collection<String> values) {
		LISTS.put(list, Collections.unmodifiableList(new ArrayList<>(values)));
	}

	public static void set(String list, List<String> values) {
		load(list, values);
		Config.save();
	}

	/** Shared ".<label> add|remove|list|clear <text>" handler. */
	public static void command(String list, String label, String[] a) {
		String cmd = "." + label;
		if (a.length < 2) {
			Commands.say("Usage: " + cmd + " add <text>, " + cmd + " remove <text>, " + cmd + " list, " + cmd + " clear");
			return;
		}
		List<String> cur = new ArrayList<>(get(list));
		String text = a.length > 2 ? String.join(" ", java.util.Arrays.copyOfRange(a, 2, a.length)) : "";
		switch (a[1].toLowerCase()) {
			case "add":
				if (text.isEmpty()) {
					Commands.say("Usage: " + cmd + " add <text>");
				} else if (cur.contains(text)) {
					Commands.say("Already in the list.");
				} else {
					cur.add(text);
					set(list, cur);
					Commands.say("Added. " + cur.size() + " in the " + label + " list.");
				}
				break;
			case "remove":
			case "del":
				if (cur.remove(text)) {
					set(list, cur);
					Commands.say("Removed. " + cur.size() + " left.");
				} else {
					Commands.say("\u00a7cThat text isn't in the list (type it exactly as shown by " + cmd + " list).");
				}
				break;
			case "list":
				if (cur.isEmpty()) Commands.say("The " + label + " list is empty.");
				else for (int i = 0; i < cur.size(); i++) Commands.say((i + 1) + ". " + cur.get(i));
				break;
			case "clear":
				set(list, new ArrayList<>());
				Commands.say("Cleared the " + label + " list.");
				break;
			default:
				Commands.say("Usage: " + cmd + " add|remove|list|clear <text>");
		}
	}

	/** Item id for a stack, like "minecraft:diamond". */
	public static String idOf(net.minecraft.world.item.ItemStack s) {
		return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
	}

	/** True if the stack's item is in the named item list. An empty list matches nothing. */
	public static boolean hasItem(String list, net.minecraft.world.item.ItemStack s) {
		if (s.isEmpty()) return false;
		return get(list).contains(idOf(s));
	}

	/** Turns "diamond" into "minecraft:diamond" and checks that such an item exists; null if not. */
	private static String itemId(String text) {
		try {
			String t = text.trim().toLowerCase();
			net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.parse(t.contains(":") ? t : "minecraft:" + t);
			return net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(id) ? id.toString() : null;
		} catch (RuntimeException e) {
			return null;
		}
	}

	/** ".loot|.stash|.brew|.trade add|remove|list|clear <item...>" - no name means the item in your hand. */
	public static void itemCommand(String list, String label, String[] a) {
		String cmd = "." + label;
		if (a.length < 2) {
			Commands.say("Usage: " + cmd + " add <item...>, " + cmd + " remove <item...>, " + cmd + " list, " + cmd + " clear   (no name = the item in your hand)");
			return;
		}
		List<String> cur = new ArrayList<>(get(list));
		String sub = a[1].toLowerCase();
		if (sub.equals("list")) {
			Commands.say(cur.isEmpty() ? "The " + label + " list is empty." : label + " list (" + cur.size() + "): " + String.join(", ", cur));
		} else if (sub.equals("clear")) {
			set(list, new ArrayList<>());
			Commands.say("Cleared the " + label + " list.");
		} else if (sub.equals("add") || sub.equals("remove") || sub.equals("del")) {
			List<String> ids = new ArrayList<>();
			if (a.length > 2) {
				for (int i = 2; i < a.length; i++) {
					String id = itemId(a[i]);
					if (id == null) {
						Commands.say("\u00a7cUnknown item '" + a[i] + "'.");
						return;
					}
					ids.add(id);
				}
			} else {
				var mc = net.minecraft.client.Minecraft.getInstance();
				if (mc.player == null || mc.player.getMainHandItem().isEmpty()) {
					Commands.say("\u00a7cHold an item, or give a name.");
					return;
				}
				ids.add(idOf(mc.player.getMainHandItem()));
			}
			int changed = 0;
			for (String id : ids) {
				if (sub.equals("add") ? (!cur.contains(id) && cur.add(id)) : cur.remove(id)) changed++;
			}
			set(list, cur);
			Commands.say((sub.equals("add") ? "Added " : "Removed ") + changed + " item(s). " + cur.size() + " in the " + label + " list.");
		} else {
			Commands.say("Usage: " + cmd + " add|remove|list|clear <item...>");
		}
	}

	/** ".sign <line1> | <line2> | <line3> | <line4>" sets what AutoSign writes. ".sign clear" stops it. */
	public static void sign(String[] a) {
		if (a.length < 2) {
			Commands.say("Usage: .sign <line1> | <line2> | <line3> | <line4>   or   .sign clear");
			return;
		}
		if (a[1].equalsIgnoreCase("clear")) {
			set(SIGN, new ArrayList<>());
			Commands.say("AutoSign text cleared.");
			return;
		}
		String[] parts = String.join(" ", java.util.Arrays.copyOfRange(a, 1, a.length)).split("\\|", -1);
		List<String> lines = new ArrayList<>();
		for (int i = 0; i < 4; i++) lines.add(i < parts.length ? parts[i].trim() : "");
		set(SIGN, lines);
		Commands.say("AutoSign text set (turn on the AutoSign module): " + String.join(" / ", lines));
	}

	/** ".macro <key> <text>" - pressing the key sends the text (or runs it as a command if it starts with /). */
	public static void bind(String[] a) {
		if (a.length < 3) {
			Commands.say("Usage: .macro <key> <text or /command>   e.g. .macro f4 /home");
			return;
		}
		int key = KeyUtil.parse(a[1]);
		if (key < 0) {
			Commands.say("\u00a7cUnknown key '" + a[1] + "'.");
			return;
		}
		String text = String.join(" ", java.util.Arrays.copyOfRange(a, 2, a.length));
		List<String> cur = new ArrayList<>(get(BINDS));
		cur.removeIf(e -> e.startsWith(key + "|")); // one action per key
		cur.add(key + "|" + text);
		set(BINDS, cur);
		Commands.say("Macro on " + a[1].toUpperCase() + ": " + text + "  (turn on the Macros module)");
	}

	public static void unbind(String[] a) {
		if (a.length < 2) {
			Commands.say("Usage: .unmacro <key>");
			return;
		}
		int key = KeyUtil.parse(a[1]);
		List<String> cur = new ArrayList<>(get(BINDS));
		if (key >= 0 && cur.removeIf(e -> e.startsWith(key + "|"))) {
			set(BINDS, cur);
			Commands.say("Removed the macro on " + a[1].toUpperCase());
		} else {
			Commands.say("\u00a7cNothing is bound to " + a[1]);
		}
	}

	public static void listBinds() {
		List<String> cur = get(BINDS);
		if (cur.isEmpty()) {
			Commands.say("No macros. Use .macro <key> <text>");
			return;
		}
		for (String e : cur) {
			int bar = e.indexOf('|');
			try {
				Commands.say(KeyUtil.name(Integer.parseInt(e.substring(0, bar))) + " -> " + e.substring(bar + 1));
			} catch (RuntimeException bad) {
				Commands.say("\u00a7c(broken entry in the config: " + e + ")");
			}
		}
	}
}
