package net.nexoria.client.core;

import java.util.function.Function;

import net.nexoria.client.gui.PromptScreen;

/**
 * Menu buttons for the dot-commands. Every command that exists in chat can also be reached from the options of the
 * module it belongs to, so nothing has to be typed.
 */
public final class UiActions {
	private UiActions() {}

	/** A button that runs a command straight away. */
	public static void command(Module m, String label, String tip, String command) {
		m.addAction(label, tip, () -> Commands.execute(command));
	}

	/** A button that opens a dialog, then runs the command that {@code build} makes from what was typed (null = do nothing). */
	public static void ask(Module m, String label, String tip, String title, String[] fields, String[] hints, Function<String[], String> build) {
		m.addAction(label, tip, () -> PromptScreen.open(title, fields, hints, values -> {
			String cmd = build.apply(values);
			if (cmd != null) Commands.execute(cmd);
		}));
	}

	/** Shorthand: one text box, command = prefix + the text. */
	public static void askOne(Module m, String label, String tip, String title, String field, String hint, String prefix) {
		ask(m, label, tip, title, new String[] {field}, new String[] {hint}, v -> v[0].isEmpty() ? null : prefix + " " + v[0]);
	}

	/** The block-list buttons for .xray / .search / .nuker. */
	public static void blockList(Module m, String cmd, String what) {
		String c = "." + cmd;
		askOne(m, "Add Block...", "Add a block to the " + what + " list by name, for example diamond_ore.", "Add a block", "Block name", "diamond_ore", c + " add");
		command(m, "Add The Block I'm Looking At", "Adds the block your crosshair is on.", c + " add");
		askOne(m, "Remove Block...", "Take a block off the list.", "Remove a block", "Block name", "diamond_ore", c + " remove");
		askOne(m, "Find A Block Name...", "Search block names, in case you're not sure how one is spelled.", "Find a block", "Part of the name", "ore", c + " find");
		askOne(m, "Add A Preset...", "Adds a whole group at once: ores, valuables, storage, redstone or nether.", "Add a preset", "Preset", "ores", c + " preset");
		command(m, "Show The List", "Prints the list in chat.", c + " list");
		command(m, "Clear The List", "Removes every block from the list.", c + " clear");
	}

	/** The item-list buttons for .loot / .stash / .brew / .trade. */
	public static void itemList(Module m, String cmd, String what) {
		String c = "." + cmd;
		askOne(m, "Add Item...", "Add an item to the " + what + " list by name, for example diamond.", "Add an item", "Item name", "diamond", c + " add");
		command(m, "Add The Item In My Hand", "Adds whatever you are holding.", c + " add");
		askOne(m, "Remove Item...", "Take an item off the list.", "Remove an item", "Item name", "diamond", c + " remove");
		command(m, "Show The List", "Prints the list in chat.", c + " list");
		command(m, "Clear The List", "Removes every item from the list.", c + " clear");
	}

	/** Attaches the buttons to every module that has commands. Called once after all modules exist. */
	public static void install() {
		goTo(ModuleManager.get("GoTo"));
		elytra(ModuleManager.get("ElytraBot"));
		printer(ModuleManager.get("Printer"));
		follow(ModuleManager.get("Follow"));
		if (ModuleManager.get("Xray") != null) blockList(ModuleManager.get("Xray"), "xray", "Xray");
		if (ModuleManager.get("BlockSearch") != null) blockList(ModuleManager.get("BlockSearch"), "search", "BlockSearch");
		if (ModuleManager.get("Nuker") != null) blockList(ModuleManager.get("Nuker"), "nuker", "Nuker");
		if (ModuleManager.get("ChestStealer") != null) itemList(ModuleManager.get("ChestStealer"), "loot", "loot");
		if (ModuleManager.get("AutoStash") != null) itemList(ModuleManager.get("AutoStash"), "stash", "stash");
		if (ModuleManager.get("AutoBrew") != null) itemList(ModuleManager.get("AutoBrew"), "brew", "ingredient");
		if (ModuleManager.get("AutoTrade") != null) itemList(ModuleManager.get("AutoTrade"), "trade", "wanted trades");
		sign(ModuleManager.get("AutoSign"));
		macros(ModuleManager.get("Macros"));
		chatFilter(ModuleManager.get("ChatFilter"));
		client(ModuleManager.get("Client"));
	}

	private static void goTo(Module m) {
		if (m == null) return;
		ask(m, "Go To Coordinates...", "Walks to the coordinates you type. Leave Y empty to ignore height.", "Walk to coordinates",
			new String[] {"X", "Y (optional)", "Z"}, new String[] {"100", "64", "-250"},
			v -> v[0].isEmpty() || v[2].isEmpty() ? null : ".goto " + v[0] + (v[1].isEmpty() ? "" : " " + v[1]) + " " + v[2]);
		command(m, "Stop Walking", "Cancels the current trip.", ".goto stop");
	}

	private static void elytra(Module m) {
		if (m == null) return;
		ask(m, "Fly To Coordinates...", "Flies there with your elytra and fireworks.", "Elytra flight",
			new String[] {"X", "Z"}, new String[] {"1000", "-2000"}, v -> v[0].isEmpty() || v[1].isEmpty() ? null : ".elytra " + v[0] + " " + v[1]);
		command(m, "Highway East (+X)", "Flies in a straight line toward +X, for Nether highways.", ".elytra highway +x");
		command(m, "Highway West (-X)", "Flies in a straight line toward -X.", ".elytra highway -x");
		command(m, "Highway South (+Z)", "Flies in a straight line toward +Z.", ".elytra highway +z");
		command(m, "Highway North (-Z)", "Flies in a straight line toward -Z.", ".elytra highway -z");
		command(m, "Stop Flying", "Cancels the flight.", ".elytra stop");
	}

	private static void printer(Module m) {
		if (m == null) return;
		command(m, "List Schematics", "Shows the files in your schematics folder.", ".printer list");
		askOne(m, "Load Schematic...", "Loads a .schem, .litematic or .nbt file from the schematics folder.", "Load a schematic", "File name", "castle.litematic", ".printer load");
		command(m, "Set Origin Here", "The schematic's corner will be built where you stand.", ".printer here");
		command(m, "Show Info", "Prints what is loaded and where it will be built.", ".printer info");
		command(m, "Unload", "Forgets the loaded schematic.", ".printer unload");
	}

	private static void follow(Module m) {
		if (m == null) return;
		askOne(m, "Follow Player...", "Choose who to follow, then turn Follow on.", "Follow a player", "Player name", "Steve", ".follow");
		command(m, "Stop Following", "Forgets the player.", ".follow off");
	}

	private static void sign(Module m) {
		if (m == null) return;
		ask(m, "Set Sign Text...", "The four lines AutoSign writes.", "Sign text",
			new String[] {"Line 1", "Line 2", "Line 3", "Line 4"}, new String[] {"", "", "", ""},
			v -> ".sign " + v[0] + " | " + v[1] + " | " + v[2] + " | " + v[3]);
		command(m, "Clear Sign Text", "Stops AutoSign from writing anything.", ".sign clear");
	}

	private static void macros(Module m) {
		if (m == null) return;
		ask(m, "Add Macro...", "Pressing the key sends the text, or runs it as a command if it starts with /.", "Add a macro",
			new String[] {"Key", "Text or /command"}, new String[] {"f4", "/home"}, v -> v[0].isEmpty() || v[1].isEmpty() ? null : ".macro " + v[0] + " " + v[1]);
		askOne(m, "Remove Macro...", "Removes the macro on a key.", "Remove a macro", "Key", "f4", ".unmacro");
		command(m, "Show Macros", "Prints every macro in chat.", ".macros");
	}

	private static void chatFilter(Module m) {
		if (m == null) return;
		askOne(m, "Add Filter Word...", "Chat lines containing this word are hidden.", "Add a filter word", "Word", "spam", ".filter add");
		askOne(m, "Remove Filter Word...", "Stops hiding a word.", "Remove a filter word", "Word", "spam", ".filter remove");
		command(m, "Show Filter Words", "Prints the list in chat.", ".filter list");
		askOne(m, "Add Auto-Reply...", "A message that may be sent when someone says your name.", "Add an auto-reply", "Reply", "one sec", ".autoreply add");
		command(m, "Show Auto-Replies", "Prints the list in chat.", ".autoreply list");
	}

	private static void client(Module m) {
		if (m == null) return;
		command(m, "Open Profile Switcher", "Load, overwrite or create saved setups.", ".profiles");
		command(m, "Save Profile For This Server", "Saves your setup under this server's address. Turn on Auto Profile Per Server to load it on join.", ".config here");
		askOne(m, "Add Friend...", "Friends are never targeted by combat modules.", "Add a friend", "Player name", "Steve", ".friend add");
		askOne(m, "Remove Friend...", "Takes a player off your friends list.", "Remove a friend", "Player name", "Steve", ".friend remove");
		command(m, "Show Friends", "Prints your friends list in chat.", ".friend list");
		command(m, "Run Self-Test", "Checks every module, option and game hook from inside the game.", ".selftest");
		command(m, "Show Enabled Modules", "Prints every module and whether it's on.", ".modules");
		command(m, "Show All Commands", "Prints the list of chat commands.", ".help");
	}
}
