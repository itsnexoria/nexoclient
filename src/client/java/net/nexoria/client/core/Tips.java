package net.nexoria.client.core;

import java.util.HashMap;
import java.util.Map;

import net.nexoria.client.setting.Setting;

/**
 * Hover tooltips for module settings, shown in the ClickGUI.
 * Looked up as "Module.Setting" first, then "*.Setting" for options that mean the same thing everywhere.
 * A setting without an entry simply shows no tooltip.
 */
public final class Tips {
	private static final Map<String, String> TIPS = new HashMap<>();

	private Tips() {}

	public static String get(Module m, Setting s) {
		String specific = TIPS.get(m.name + "." + s.name);
		return specific != null ? specific : TIPS.get("*." + s.name);
	}

	private static void t(String module, String setting, String text) {
		TIPS.put(module + "." + setting, text);
	}

	static {
		// ---- the same everywhere ----
		t("*", "Hold Bind", "Only on while you hold the keybind, instead of toggling on each press.");
		t("*", "Players", "Include other players.");
		t("*", "Mobs", "Include mobs (zombies, creepers, animals...).");
		t("*", "Items", "Include dropped items on the ground.");
		t("*", "Range", "How far away, in blocks, this works.");
		t("*", "Speed", "How fast this moves you. Higher is faster but more likely to get rubber-banded.");
		t("*", "Delay (ticks)", "Ticks to wait between actions. 20 ticks = 1 second. Lower is faster.");
		t("*", "Sneak Disables", "Switches the effect off while you hold sneak.");
		t("*", "Weapon Only", "Only works while you hold a sword or axe.");
		t("*", "Wait Cooldown", "Waits for your attack cooldown to refill so every hit does full damage.");
		t("*", "Obsidian Only", "Only places obsidian, so other blocks in your hotbar are never used.");
		t("*", "Blocks/Tick", "Blocks placed per tick. Higher is faster but looks more suspicious.");

		// ---- Combat ----
		t("KillAura", "Range", "Attack targets within this many blocks. Most servers only allow about 3 to 4.");
		t("KillAura", "Priority", "Which target to hit first when several are in range: closest, lowest health, or nearest to your crosshair.");
		t("KillAura", "Animals", "Also attack passive animals (cows, pigs...).");
		t("KillAura", "AntiBot", "Ignores fake players that servers use as bots or decoys.");
		t("KillAura", "Ignore Teammates", "Never attacks players on your scoreboard team.");
		t("KillAura", "Rotate", "Turns your view toward the target before attacking.");
		t("KillAura", "Rotation Speed", "How fast your view turns toward the target. 1 snaps instantly.");
		t("KillAura", "FOV", "Only targets inside this field of view in front of you. 360 = all around.");
		t("KillAura", "Multi Target", "Hits several targets in the same tick.");
		t("KillAura", "Max Targets", "How many targets Multi Target hits at once.");
		t("KillAura", "Through Walls", "Allows hitting targets you can't see because of blocks in the way.");
		t("KillAura", "Aim At", "Which part of the target your view points at: middle of the body, head or feet.");
		t("KillAura", "Attack Jitter (ticks)", "Adds a small random pause between attacks so the rhythm isn't perfectly even.");
		t("KillAura", "Pause In Screens", "Stops attacking while a menu or inventory is open.");
		t("TriggerBot", "Hostile Mobs Only", "Only hits hostile mobs, never passive animals.");
		t("TriggerBot", "Crits Only", "Waits until you're falling so every hit is a critical hit.");
		t("TriggerBot", "Extra Delay (ticks)", "Extra ticks to wait after the cooldown is ready. 0 hits as soon as possible.");
		t("Aimbot", "Range", "Only aims at targets within this many blocks.");
		t("Aimbot", "Smoothness", "How quickly your view turns toward the target. Low is slow and smooth, 1 snaps instantly.");
		t("Aimbot", "Only When Attacking", "Only aims while you hold the attack button.");
		t("BowAimbot", "Range", "Aims at targets within this many blocks.");
		t("BowAimbot", "Predict Movement", "Leads the shot to where a moving target will be and accounts for arrow drop.");
		t("AutoBlock", "Range", "Raises your shield when an enemy is within this many blocks.");
		t("AutoClicker", "CPS", "Clicks per second while you hold attack.");
		t("AutoCrystal", "Place", "Places end crystals next to your target.");
		t("AutoCrystal", "Break", "Hits crystals to make them explode.");
		t("AutoCrystal", "Auto Switch", "Switches to crystals in your hotbar when it needs them.");
		t("AutoCrystal", "Range", "Furthest distance a crystal is placed or hit from.");
		t("AutoCrystal", "Target Range", "Only goes after players within this many blocks.");
		t("AutoCrystal", "Min Damage", "Only uses a crystal if it would hurt the target by at least this much (2 = one heart).");
		t("AutoCrystal", "Max Self Damage", "Never uses a crystal that would hurt you by more than this (2 = one heart).");
		t("AutoCrystal", "Min Health", "Stops using crystals when your own health drops to this or lower.");
		t("AutoPot", "Health Below", "Throws a healing potion when your health is at or below this (20 = full health).");
		t("AutoPot", "Cooldown (ticks)", "Minimum ticks between potion throws.");
		t("AutoTotem", "Mode", "Offhand keeps a totem in your offhand. Hotbar keeps one in the slot chosen below.");
		t("AutoTotem", "Hotbar Slot", "Which hotbar slot (1 to 9) holds the totem in Hotbar mode.");
		t("AutoTotem", "Equip Below Health", "Only equips a totem when your health is at or below this. 20 always keeps one ready.");
		t("AutoWeapon", "Prefer Axe", "Picks an axe over a sword when both are in your hotbar.");
		t("AutoTrap", "Top", "Also places a block above the target's head so they can't jump out.");
		t("Hitboxes", "Expand", "How much bigger other players' hitboxes are, in blocks. Makes them easier to hit.");
		t("Reach", "Entity", "How far you can hit entities. Vanilla is 3.");
		t("Reach", "Block", "How far you can break and place blocks. Vanilla is 4.5.");
		t("Velocity", "Horizontal %", "How much sideways knockback you still take. 0 = none, 100 = normal.");
		t("Velocity", "Vertical %", "How much upward knockback you still take. 0 = none, 100 = normal.");
		t("Velocity", "Chance %", "How often the reduction applies. Below 100 some hits knock you back normally.");
		t("Surround", "Blocks/Tick", "Blocks placed per tick while building the ring around you.");

		// ---- Movement ----
		t("Flight", "Mode", "Velocity sets your motion directly, Creative uses the built-in creative flight, Smooth eases in and out.");
		t("Flight", "Anti-Kick", "Dips you slightly now and then so servers don't kick you for flying.");
		t("ElytraFly", "Speed", "How fast you glide.");
		t("ElytraFly", "Hover When Idle", "Holds you in place while you aren't pressing a movement key.");
		t("ElytraFly", "Auto Takeoff", "Starts gliding for you when you press jump in the air while wearing an elytra.");
		t("Speed", "Mode", "Strafe is plain faster walking. Bhop and LowHop also hop constantly while you move.");
		t("Speed", "Multiplier", "How many times faster than normal sprinting.");
		t("Speed", "Hop Height", "How high Bhop jumps. LowHop always uses a small fixed hop.");
		t("Speed", "Ground Only", "Only speeds you up while on the ground.");
		t("Speed", "Work In Liquids", "Also speeds you up in water and lava.");
		t("Step", "Mode", "Attribute raises your real step height (can rubber-band). Jump auto-jumps when you walk into a block.");
		t("Step", "Height", "How many blocks high you can walk up (Attribute mode).");
		t("Timer", "Speed", "How fast the whole game runs. Below 1 is slow motion.");
		t("Timer", "Only While Moving", "Only changes game speed while you press a movement key.");
		t("Timer", "Normal While Sneaking", "Game speed goes back to normal while you sneak.");
		t("NoClip", "Fly", "Lets you move up and down freely while inside blocks.");
		t("NoFall", "Trigger Distance", "Only fakes being on the ground after you've fallen this many blocks.");
		t("AntiVoid", "Mode", "Bounce launches you up when you fall into the void. Return teleports you back to your last safe spot.");
		t("Blink", "Max Seconds", "Automatically releases held movement after this many seconds.");
		t("Glide", "Fall Speed", "How fast you sink while gliding. Lower is slower.");
		t("HighJump", "Multiplier", "How many times higher than a normal jump.");
		t("Jetpack", "Power", "How hard you're pushed upward while holding jump.");
		t("LongJump", "Boost", "How strong the forward boost is when you jump.");
		t("ReverseStep", "Height", "Pulls you down quickly when stepping off ledges up to this many blocks high.");
		t("Spider", "Speed", "How fast you climb walls.");
		t("FastLadder", "Speed", "How fast you climb ladders and vines.");
		t("Strafe", "Min Speed", "Slowest speed you keep while steering in the air, so you don't stall mid-jump.");
		t("VehicleFly", "Speed", "How fast your boat or horse flies.");
		t("VehicleFly", "Vertical", "How fast it rises with jump and sinks with sneak.");
		t("AutoSprint", "All Directions", "Sprints in any direction, not only forward.");
		t("AutoSprint", "Pause When Using Item", "Stops sprinting while you eat, block or draw a bow.");
		t("AutoSprint", "Pause When Sneaking", "Stops sprinting while you sneak.");
		t("AntiAFK", "Interval (sec)", "Seconds between small movements that stop servers kicking you for being idle.");

		// ---- Player ----
		t("Scaffold", "Tower", "Hold jump to build straight up.");
		t("Scaffold", "Safe Walk", "Stops you walking off the edge while scaffolding.");
		t("Scaffold", "Block Counter", "Shows how many usable blocks you have left on screen.");
		t("Nuker", "Mode", "All breaks every block in range, Flat only at or above your feet, Smash only blocks that break instantly.");
		t("Nuker", "Range", "How far away blocks are broken.");
		t("ChestStealer", "Items/Tick", "Stacks taken from the chest each tick.");
		t("ChestStealer", "Delay (ticks)", "Ticks to wait between grabs. 0 is as fast as possible.");
		t("AutoEat", "Eat Below", "Starts eating when your food level is at or below this (20 = full bar).");
		t("AutoEat", "Avoid Waste", "Picks food that fits the hunger you're missing, so a steak isn't wasted on a tiny gap.");
		t("AutoEat", "Emergency Below", "At or below this food level it eats anything, even if it wastes some.");
		t("AutoEat", "Use Offhand", "Also eats food held in your offhand.");
		t("AutoEat", "Eat While Moving", "Keeps eating while you walk. Turn off to only eat standing still.");
		t("AutoEat", "Allow Bad Effects", "Allows food with harmful effects, like rotten flesh or pufferfish.");
		t("AutoEat", "Allow Chorus Fruit", "Allows chorus fruit, which teleports you randomly.");
		t("AutoEat", "Allow Golden Apples", "Allows golden apples. Usually better saved for emergencies.");
		t("AutoFish", "Recast Delay (ticks)", "Ticks to wait after reeling in before casting again.");
		t("AutoReplenish", "Refill Below", "Refills a hotbar stack from your inventory when it's down to this many items.");
		t("AutoArmor", "Delay (ticks)", "Ticks to wait between armor swaps.");
		t("InventoryCleaner", "Cobble/Stone/Deepslate", "Throws away stone, cobblestone and deepslate.");
		t("InventoryCleaner", "Andesite/Diorite/Granite", "Throws away andesite, diorite and granite.");
		t("InventoryCleaner", "Dirt/Gravel/Sand", "Throws away dirt, gravel and sand. Off by default because they're handy for building.");
		t("InventoryCleaner", "Rotten Flesh/Spider Eye", "Throws away rotten flesh and spider eyes.");
		t("InventoryCleaner", "Poisonous Potato", "Throws away poisonous potatoes.");
		t("InventoryCleaner", "Netherrack", "Throws away netherrack.");
		t("InventoryCleaner", "Delay (ticks)", "Ticks to wait between throwing items away.");
		t("FastPlace", "Blocks", "No delay between placing blocks.");
		t("FastPlace", "Throwables", "No delay between throwing pearls, snowballs, eggs, potions and XP bottles.");
		t("FastPlace", "Everything Else", "No delay when using any other item.");

		// ---- Render ----
		t("Esp", "Range", "Only highlights entities within this many blocks.");
		t("BoxEsp", "Health Bar", "Draws a health bar next to each box.");
		t("Tracers", "From", "Where the lines start: bottom of the screen or the center.");
		t("StorageEsp", "Chests/Barrels", "Highlight chests, trapped chests and barrels.");
		t("StorageEsp", "Shulkers", "Highlight shulker boxes.");
		t("StorageEsp", "Ender Chests", "Highlight ender chests.");
		t("StorageEsp", "Spawners", "Highlight mob spawners.");
		t("StorageEsp", "Chunk Range", "How many chunks around you are scanned for storage blocks.");
		t("Nametags", "Distance", "Shows how far away each player is in their nametag.");
		t("Radar", "Size", "Size of the radar on screen.");
		t("NoRender", "Hurt Cam", "Removes the screen shake when you take damage.");
		t("NoRender", "Vignette", "Removes the dark edges of the screen.");
		t("Zoom", "Zoom", "How many times your view is magnified.");
		t("Xray", "Coal", "Show coal ore.");
		t("Xray", "Iron", "Show iron ore.");
		t("Xray", "Copper", "Show copper ore.");
		t("Xray", "Gold", "Show gold ore.");
		t("Xray", "Redstone", "Show redstone ore.");
		t("Xray", "Lapis", "Show lapis ore.");
		t("Xray", "Diamond", "Show diamond ore.");
		t("Xray", "Emerald", "Show emerald ore.");
		t("Xray", "Nether Ores", "Show nether quartz and nether gold ore.");
		t("Xray", "Ancient Debris", "Show ancient debris.");
		t("Xray", "Chests", "Show chests, trapped chests, ender chests and barrels.");
		t("Xray", "Spawners", "Show mob spawners.");
		t("Xray", "Lava", "Show lava so you can spot it before you dig into it.");
		t("Xray", "Night Vision", "Keeps night vision on while Xray is active, so ores in dark caves are visible.");

		// ---- Client ----
		t("Client", "Theme", "Colour theme for the GUI and HUD.");
		t("Client", "List Side", "Which side of the screen the list of enabled modules is on.");
		t("Client", "Watermark", "Shows the client name in the corner of the screen.");
		t("Client", "ArrayList", "Shows the list of enabled modules.");
		t("Client", "Coordinates", "Shows your XYZ coordinates on the HUD.");
		t("Client", "Ping/Speed", "Shows your ping and movement speed on the HUD.");
		t("Client", "Anti-Rubberband", "Turns off Flight, Speed and similar modules when the server keeps teleporting you back.");
		t("Client", "Toggle Messages", "Shows a notification when you turn a module on or off.");
	}
}
