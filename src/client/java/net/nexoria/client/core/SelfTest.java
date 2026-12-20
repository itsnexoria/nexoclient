package net.nexoria.client.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.google.gson.JsonElement;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.nexoria.client.setting.Setting;

/**
 * ".selftest": checks the client from the inside, without turning anything on. It looks for duplicate names,
 * options that don't survive being saved and loaded, missing tooltips, a broken block lookup or pathfinder,
 * and then prints the game-hook report. Safe to run any time.
 */
public final class SelfTest {
	private static int fails;
	private static int passes;

	private SelfTest() {}

	public static void run() {
		fails = 0;
		passes = 0;
		Commands.say("\u00a7dRunning self-test...");

		modules();
		options();
		tooltips();
		lookups();
		pathfinder();

		Commands.say((fails == 0 ? "\u00a7a" : "\u00a7c") + "Self-test: " + passes + " passed, " + fails + " problem(s).");
		Commands.say("\u00a77Game hooks:");
		Debug.mixins();
	}

	private static void ok(String what) {
		passes++;
		Commands.say("\u00a7aPASS \u00a7f" + what);
	}

	private static void bad(String what) {
		fails++;
		Commands.say("\u00a7cFAIL \u00a7f" + what);
	}

	private static void modules() {
		Set<String> names = new HashSet<>();
		List<String> dupes = new ArrayList<>();
		List<String> noDesc = new ArrayList<>();
		for (Module m : ModuleManager.MODULES) {
			if (!names.add(m.name.toLowerCase())) dupes.add(m.name);
			if (m.description == null || m.description.isBlank()) noDesc.add(m.name);
		}
		if (dupes.isEmpty()) ok(ModuleManager.MODULES.size() + " modules, all names unique");
		else bad("duplicate module names: " + dupes);
		if (noDesc.isEmpty()) ok("every module has a description");
		else bad("modules without a description: " + noDesc);
	}

	/** Every option must survive: save to JSON, load it back, and give the same JSON again. */
	private static void options() {
		int count = 0;
		List<String> broken = new ArrayList<>();
		for (Module m : ModuleManager.MODULES) {
			Set<String> seen = new HashSet<>();
			for (Setting s : m.settings) {
				count++;
				if (!seen.add(s.name)) broken.add(m.name + ": duplicate option '" + s.name + "'");
				try {
					JsonElement before = s.toJson();
					s.reset();
					s.fromJson(before);
					if (!before.equals(s.toJson())) broken.add(m.name + ": '" + s.name + "' changes when saved and loaded");
				} catch (RuntimeException e) {
					broken.add(m.name + ": '" + s.name + "' threw " + e);
				}
			}
		}
		if (broken.isEmpty()) ok(count + " options save and load cleanly");
		else for (String b : broken) bad(b);
	}

	private static void tooltips() {
		List<String> missing = new ArrayList<>();
		for (Module m : ModuleManager.MODULES) {
			for (Setting s : m.settings) if (Tips.get(m, s) == null) missing.add(m.name + "/" + s.name);
		}
		if (missing.isEmpty()) ok("every option has a tooltip");
		else bad(missing.size() + " options without a tooltip, e.g. " + missing.subList(0, Math.min(5, missing.size())));
	}

	private static void lookups() {
		if (BlockLists.parse("diamond_ore") != null && BlockLists.parse("minecraft:ancient_debris") != null) ok("block name lookup works");
		else bad("block name lookup failed for diamond_ore / ancient_debris");
		if (BlockLists.parse("definitely_not_a_block") == null) ok("unknown block names are rejected");
		else bad("an invalid block name was accepted");
		if (KeyUtil.parse("f4") >= 0 && KeyUtil.parse("r") >= 0) ok("key names parse");
		else bad("key name parsing failed");
		if (Humanize.between(3, 3) == 3 && Humanize.between(5, 2) >= 2) ok("humanizer ranges behave");
		else bad("humanizer range check failed");
	}

	private static void pathfinder() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) {
			bad("pathfinder not tested (join a world first)");
			return;
		}
		BlockPos start = mc.player.blockPosition();
		long t = System.nanoTime();
		try {
			Pathfinder.Result r = Pathfinder.find(start, start.offset(4, 0, 0), 3000, true, 3);
			long ms = (System.nanoTime() - t) / 1_000_000;
			ok("pathfinder ran in " + ms + " ms (" + (r.complete() ? "found a route" : "no complete route here, which is fine") + ")");
		} catch (RuntimeException e) {
			bad("pathfinder threw " + e);
		}
	}
}
