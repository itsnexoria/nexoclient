package net.nexoria.client.core;

import net.nexoria.client.modules.Printer;
import net.nexoria.client.modules.ElytraBot;
import net.nexoria.client.modules.GoTo;
import net.nexoria.client.modules.Follow;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Chat commands. Type them with a leading dot, e.g. ".toggle flight". They are never sent to the server. */
public final class Commands {
	public static final String PREFIX = ".";

	private Commands() {}

	/** Fabric ALLOW_CHAT hook: return false to stop the message from being sent. */
	public static boolean allowChat(String message) {
		if (!message.startsWith(PREFIX) || message.startsWith("..")) return true;
		try {
			run(message.substring(1).trim());
		} catch (Throwable t) {
			say("\u00a7cCommand failed: " + t.getMessage());
		}
		return false;
	}

	private static volatile String lastMessage;
	private static volatile long lastMessageAt;

	/** The latest message we printed, if it's newer than {@code maxAgeMs}; used by the menu to show command results. */
	public static String recent(long maxAgeMs) {
		return System.currentTimeMillis() - lastMessageAt <= maxAgeMs ? lastMessage : null;
	}

	/** Runs a command as if you had typed it, with or without the leading dot. */
	public static void execute(String line) {
		try {
			String l = line.trim();
			run(l.startsWith(PREFIX) ? l.substring(1).trim() : l);
		} catch (Throwable t) {
			say("\u00a7cCommand failed: " + t.getMessage());
		}
	}

	public static void say(String msg) {
		lastMessage = msg.replaceAll("\u00a7.", "");
		lastMessageAt = System.currentTimeMillis();
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null) {
			mc.player.displayClientMessage(Component.literal("\u00a78[\u00a7dNexo\u00a78] \u00a7f" + msg), false);
		}
	}

	private static void run(String line) {
		if (line.isEmpty()) {
			help();
			return;
		}
		String[] a = line.split("\\s+");
		switch (a[0].toLowerCase()) {
			case "help":
			case "h":
				help();
				break;
			case "toggle":
			case "t": {
				Module m = need(a, 1);
				if (m != null) {
					m.toggle();
					say(m.name + (m.isEnabled() ? " \u00a7aON" : " \u00a7cOFF"));
				}
				break;
			}
			case "bind": {
				Module m = need(a, 1);
				if (m == null) break;
				if (a.length < 3) {
					say("Usage: .bind <module> <key|none>");
					break;
				}
				int key = KeyUtil.parse(a[2]);
				if (key == KeyUtil.INVALID) {
					say("\u00a7cUnknown key '" + a[2] + "'. Try a letter, F1-F12, rshift, space, end, none...");
					break;
				}
				m.setKey(key);
				Config.save();
				say(m.name + (key < 0 ? " unbound" : " bound to " + a[2].toUpperCase()));
				break;
			}
			case "modules":
			case "list": {
				for (Category c : Category.values()) {
					if (c == Category.FAVORITES) continue; // a view of other modules, not a category of its own
					StringBuilder sb = new StringBuilder("\u00a7d" + c.label + "\u00a7f: ");
					for (Module m : ModuleManager.byCategory(c)) {
						sb.append(m.isEnabled() ? "\u00a7a" : "\u00a77").append(m.name).append("\u00a7f ");
					}
					say(sb.toString());
				}
				break;
			}
			case "panic":
				Module p = ModuleManager.get("Panic");
				if (p != null) p.setEnabled(true);
				say("All modules off.");
				break;
			case "friend":
			case "f":
				friend(a);
				break;
			case "xray":
				BlockLists.command(BlockLists.XRAY, a);
				break;
			case "loot":
				UserLists.itemCommand(UserLists.LOOT, "loot", a);
				break;
			case "stash":
				UserLists.itemCommand(UserLists.STASH, "stash", a);
				break;
			case "brew":
				UserLists.itemCommand(UserLists.BREW, "brew", a);
				break;
			case "trade":
				UserLists.itemCommand(UserLists.TRADE, "trade", a);
				break;
			case "sign":
				UserLists.sign(a);
				break;
			case "macro":
				UserLists.bind(a);
				break;
			case "unmacro":
				UserLists.unbind(a);
				break;
			case "macros":
				UserLists.listBinds();
				break;
			case "filter":
				UserLists.command(UserLists.FILTER, "filter", a);
				break;
			case "autoreply":
				UserLists.command(UserLists.AUTOREPLY, "autoreply", a);
				break;
			case "follow":
				Follow.command(a);
				break;
			case "selftest":
				SelfTest.run();
				break;
			case "profiles": {
				var m2 = net.minecraft.client.Minecraft.getInstance();
				m2.execute(() -> m2.setScreen(new net.nexoria.client.gui.ProfileScreen(m2.screen)));
				break;
			}
			case "goto":
				GoTo.command(a);
				break;
			case "printer":
				Printer.command(a);
				break;
			case "elytra":
				ElytraBot.command(a);
				break;
			case "nuker":
				BlockLists.command(BlockLists.NUKER, a);
				break;
			case "search":
			case "s":
				BlockLists.command(BlockLists.SEARCH, a);
				break;
			case "config":
			case "cfg":
				config(a);
				break;
			case "waypoint":
			case "wp":
				waypoint(a);
				break;
			case "debug": {
				String sub = a.length > 1 ? a[1].toLowerCase() : "mixins";
				if (sub.equals("perf")) Debug.perf();
				else if (sub.equals("packets")) Debug.packets(a.length > 2 ? a[2].toLowerCase() : "show");
				else Debug.mixins();
				break;
			}
			case "license": {
				if (a.length < 2 || a[1].equalsIgnoreCase("status")) {
					say(License.statusLine());
				} else {
					License.setKey(a[1]);
					say("License key saved, checking... (use .license status in a moment)");
				}
				break;
			}
			case "coords": {
				Minecraft mc = Minecraft.getInstance();
				if (mc.player != null && mc.getConnection() != null) {
					mc.getConnection().sendChat(String.format("%.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()));
				}
				break;
			}
			default:
				say("\u00a7cUnknown command. Type .help");
		}
	}

	private static Module need(String[] a, int idx) {
		if (a.length <= idx) {
			say("\u00a7cMissing module name.");
			return null;
		}
		Module m = ModuleManager.get(a[idx]);
		if (m == null) say("\u00a7cNo module called '" + a[idx] + "'. Try .modules");
		return m;
	}

	private static void friend(String[] a) {
		if (a.length < 2) {
			say("Usage: .friend add|remove <name>  or  .friend list");
			return;
		}
		switch (a[1].toLowerCase()) {
			case "add":
				if (a.length < 3) say("Usage: .friend add <name>");
				else say(Friends.add(a[2]) ? "Added friend " + a[2] : a[2] + " is already a friend");
				break;
			case "remove":
			case "del":
				if (a.length < 3) say("Usage: .friend remove <name>");
				else say(Friends.remove(a[2]) ? "Removed " + a[2] : a[2] + " is not a friend");
				break;
			case "list":
				say("Friends: " + (Friends.all().isEmpty() ? "none" : String.join(", ", Friends.all())));
				break;
			default:
				say("Usage: .friend add|remove <name>  or  .friend list");
		}
	}

	private static void config(String[] a) {
		if (a.length < 2) {
			say("Usage: .config save|load <name>  or  .config list");
			return;
		}
		switch (a[1].toLowerCase()) {
			case "save":
				if (a.length < 3) say("Usage: .config save <name>");
				else say(Config.saveProfile(a[2]) ? "Saved profile " + a[2] : "\u00a7cCould not save profile");
				break;
			case "load":
				if (a.length < 3) say("Usage: .config load <name>");
				else say(Config.loadProfile(a[2]) ? "Loaded profile " + a[2] : "\u00a7cNo profile called " + a[2]);
				break;
			case "here":
				if (net.minecraft.client.Minecraft.getInstance().getCurrentServer() == null) say("\u00a7cJoin a server first.");
				else say(Config.saveProfile(net.minecraft.client.Minecraft.getInstance().getCurrentServer().ip) ? "Saved a profile for this server (turn on Client > Auto Profile Per Server to load it on join)" : "\u00a7cCould not save profile");
				break;
			case "list":
				say("Profiles: " + (Config.profiles().isEmpty() ? "none" : String.join(", ", Config.profiles())));
				break;
			default:
				say("Usage: .config save|load <name>  or  .config list");
		}
	}

	private static void waypoint(String[] a) {
		Minecraft mc = Minecraft.getInstance();
		if (a.length < 2) {
			say("Usage: .waypoint add|del <name>  or  .waypoint list");
			return;
		}
		switch (a[1].toLowerCase()) {
			case "add":
				if (a.length < 3 || mc.player == null) {
					say("Usage: .waypoint add <name>");
				} else {
					Waypoints.add(a[2], mc.player.getX(), mc.player.getY(), mc.player.getZ());
					say("Waypoint '" + a[2] + "' saved (turn on the Waypoints module to see it)");
				}
				break;
			case "del":
			case "remove":
				if (a.length < 3) say("Usage: .waypoint del <name>");
				else say(Waypoints.remove(a[2]) ? "Removed " + a[2] : "No waypoint called " + a[2]);
				break;
			case "list": {
				if (Waypoints.all().isEmpty()) {
					say("No waypoints yet.");
					break;
				}
				for (Waypoints.Point p : Waypoints.all()) {
					say(String.format("%s  %.0f %.0f %.0f", p.name(), p.x(), p.y(), p.z()));
				}
				break;
			}
			default:
				say("Usage: .waypoint add|del <name>  or  .waypoint list");
		}
	}

	private static void help() {
		say(".toggle <module>  (.t)   toggle a module");
		say(".bind <module> <key|none>   set a keybind");
		say(".modules   list all modules (green = on)");
		say(".friend add|remove|list <name>   friends are never targeted");
		say(".loot|.stash|.brew|.trade add|remove|list|clear <item>   item lists for ChestStealer, AutoStash, AutoBrew, AutoTrade");
		say(".sign <line1> | <line2> | <line3> | <line4>   what AutoSign writes");
		say(".macro <key> <text or /command>, .unmacro <key>, .macros   key macros (turn on the Macros module)");
		say(".filter add|remove|list|clear <word>   words ChatFilter hides");
		say(".autoreply add|remove|list|clear <text>   replies ChatFilter sends when you're mentioned");
		say(".printer list | load <file> | here | origin <x y z> | info | unload   schematic builder (Printer)");
		say(".selftest   check every module, option and hook from inside the game");
		say(".profiles   open the profile switcher screen");
		say(".goto <x> <y> <z> | <x> <z> | stop   walk to coordinates (GoTo)");
		say(".elytra <x> <z> | highway <+x|-x|+z|-z|+x+z...> | stop   elytra autopilot (ElytraBot)");
		say(".follow <player>|off   make Follow walk to a player");
		say(".config here   save a profile for the server you're on");
		say(".xray add|remove|list|clear|find|preset   choose which blocks Xray shows");
		say(".nuker add|remove|list|clear|find|preset   blocks Nuker only breaks / never breaks (see Nuker > List Use)");
		say(".search add|remove|list|clear|find|preset   choose which blocks BlockSearch highlights");
		say(".config save|load <name>, .config list   module profiles");
		say(".waypoint add|del <name>, .waypoint list   (.wp)");
		say(".coords   send your coordinates to chat");
		say(".license <key>  /  .license status");
		say(".debug mixins | perf | packets [on|off|show|reset]   diagnostics");
		say(".panic   turn everything off");
	}
}
