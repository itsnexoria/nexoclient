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
