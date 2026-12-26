package net.nexoria.client.core;

import net.nexoria.client.gui.Notifications;
import java.util.ArrayList;
import java.util.List;

import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.Minecraft;
import net.nexoria.client.modules.Aimbot;
import net.nexoria.client.modules.AntiVoid;
import net.nexoria.client.modules.AutoBlock;
import net.nexoria.client.modules.AutoClicker;
import net.nexoria.client.modules.AutoFish;
import net.nexoria.client.modules.AutoLog;
import net.nexoria.client.modules.AutoShield;
import net.nexoria.client.modules.ElytraSwap;
import net.nexoria.client.modules.BaseFinder;
import net.nexoria.client.modules.BunnyHop;
import net.nexoria.client.modules.AutoPot;
import net.nexoria.client.modules.AutoReplenish;
import net.nexoria.client.modules.AutoTrap;
import net.nexoria.client.modules.AutoWeapon;
import net.nexoria.client.modules.Blink;
import net.nexoria.client.modules.BowAimbot;
import net.nexoria.client.modules.ChatLogger;
import net.nexoria.client.modules.InvMove;
import net.nexoria.client.modules.InventoryCleaner;
import net.nexoria.client.modules.NoClip;
import net.nexoria.client.modules.ReverseStep;
import net.nexoria.client.modules.Surround;
import net.nexoria.client.modules.XCarry;
import net.nexoria.client.modules.AutoArmor;
import net.nexoria.client.modules.AutoCrystal;
import net.nexoria.client.modules.BoxEsp;
import net.nexoria.client.modules.ElytraFly;
import net.nexoria.client.modules.Hitboxes;
import net.nexoria.client.modules.Jetpack;
import net.nexoria.client.modules.LongJump;
import net.nexoria.client.modules.Nametags;
import net.nexoria.client.modules.Radar;
import net.nexoria.client.modules.StorageEsp;
import net.nexoria.client.modules.Strafe;
import net.nexoria.client.modules.Tracers;
import net.nexoria.client.modules.VehicleFly;
import net.nexoria.client.modules.WaypointsModule;
import net.nexoria.client.modules.AirJump;
import net.nexoria.client.modules.Parkour;
import net.nexoria.client.modules.AutoTool;
import net.nexoria.client.modules.FastPlace;
import net.nexoria.client.modules.NoPush;
import net.nexoria.client.modules.NoRender;
import net.nexoria.client.modules.NoSlow;
import net.nexoria.client.modules.SafeWalk;
import net.nexoria.client.modules.Timer;
import net.nexoria.client.modules.Velocity;
import net.nexoria.client.modules.Xray;
import net.nexoria.client.modules.Zoom;
import net.nexoria.client.modules.AntiAFK;
import net.nexoria.client.modules.AutoEat;
import net.nexoria.client.modules.AutoTrade;
import net.nexoria.client.modules.AutoStash;
import net.nexoria.client.modules.AutoSign;
import net.nexoria.client.modules.AutoBrew;
import net.nexoria.client.modules.AutoEnchant;
import net.nexoria.client.modules.AnvilHelper;
import net.nexoria.client.modules.GoTo;
import net.nexoria.client.modules.ElytraBot;
import net.nexoria.client.modules.HoleEsp;
import net.nexoria.client.modules.BreakEsp;
import net.nexoria.client.modules.Burrow;
import net.nexoria.client.modules.AutoWeb;
import net.nexoria.client.modules.AutoMine;
import net.nexoria.client.modules.Printer;
import net.nexoria.client.modules.AnchorAura;
import net.nexoria.client.modules.BedAura;
import net.nexoria.client.modules.TntAura;
import net.nexoria.client.modules.Freecam;
import net.nexoria.client.modules.EntitySpeed;
import net.nexoria.client.modules.AutoReconnect;
import net.nexoria.client.modules.InvSort;
import net.nexoria.client.modules.AutoBuild;
import net.nexoria.client.modules.EntityLogger;
import net.nexoria.client.modules.TargetHud;
import net.nexoria.client.modules.Trajectories;
import net.nexoria.client.modules.ChunkBorders;
import net.nexoria.client.modules.LightLevel;
import net.nexoria.client.modules.BowSpam;
import net.nexoria.client.modules.PopCounter;
import net.nexoria.client.modules.Follow;
import net.nexoria.client.modules.AutoFarm;
import net.nexoria.client.modules.TreeFeller;
import net.nexoria.client.modules.Tunnel;
import net.nexoria.client.modules.Macros;
import net.nexoria.client.modules.ChatFilter;
import net.nexoria.client.modules.PacketLogger;
import net.nexoria.client.modules.BlockSearch;
import net.nexoria.client.modules.FastBreak;
import net.nexoria.client.modules.AutoRespawn;
import net.nexoria.client.modules.AutoSprint;
import net.nexoria.client.modules.AutoTotem;
import net.nexoria.client.modules.ChestStealer;
import net.nexoria.client.modules.Criticals;
import net.nexoria.client.modules.NoFall;
import net.nexoria.client.modules.ClientModule;
import net.nexoria.client.modules.Esp;
import net.nexoria.client.modules.FastLadder;
import net.nexoria.client.modules.Flight;
import net.nexoria.client.modules.Fullbright;
import net.nexoria.client.modules.Glide;
import net.nexoria.client.modules.HighJump;
import net.nexoria.client.modules.Jesus;
import net.nexoria.client.modules.KillAura;
import net.nexoria.client.modules.Nuker;
import net.nexoria.client.modules.Panic;
import net.nexoria.client.modules.Reach;
import net.nexoria.client.modules.Scaffold;
import net.nexoria.client.modules.Sneak;
import net.nexoria.client.modules.Spider;
import net.nexoria.client.modules.Speed;
import net.nexoria.client.modules.Step;
import net.nexoria.client.modules.TriggerBot;
import net.nexoria.client.modules.AutoWalk;

public final class ModuleManager {
	public static final Logger LOGGER = LoggerFactory.getLogger("nexoclient");
	public static final List<Module> MODULES = new ArrayList<>();

	private ModuleManager() {}

	public static void init() {
		// Combat
		MODULES.add(new KillAura());
		MODULES.add(new TriggerBot());
		MODULES.add(new Aimbot());
		MODULES.add(new AutoTotem());
		MODULES.add(new AutoLog());
		MODULES.add(new AutoShield());
		MODULES.add(new ElytraSwap());
		MODULES.add(new BaseFinder());
		MODULES.add(new BunnyHop());
		MODULES.add(new Reach());
		MODULES.add(new Criticals());
		MODULES.add(new Velocity());
		MODULES.add(new AutoCrystal());
		MODULES.add(new Hitboxes());
		MODULES.add(new AutoClicker());
		MODULES.add(new AutoWeapon());
		MODULES.add(new AutoPot());
		MODULES.add(new BowAimbot());
		MODULES.add(new AutoBlock());
		MODULES.add(new Surround());
		MODULES.add(new AutoTrap());
		// Movement
		MODULES.add(new Flight());
		MODULES.add(new Speed());
		MODULES.add(new Step());
		MODULES.add(new HighJump());
		MODULES.add(new Glide());
		MODULES.add(new Jesus());
		MODULES.add(new Spider());
		MODULES.add(new FastLadder());
		MODULES.add(new AutoSprint());
		MODULES.add(new AutoWalk());
		MODULES.add(new Sneak());
		MODULES.add(new NoFall());
		MODULES.add(new NoSlow());
		MODULES.add(new SafeWalk());
		MODULES.add(new AirJump());
		MODULES.add(new Parkour());
		MODULES.add(new NoPush());
		MODULES.add(new Timer());
		MODULES.add(new ElytraFly());
		MODULES.add(new Strafe());
		MODULES.add(new LongJump());
		MODULES.add(new VehicleFly());
		MODULES.add(new Jetpack());
		MODULES.add(new Blink());
		MODULES.add(new NoClip());
		MODULES.add(new AntiVoid());
		MODULES.add(new ReverseStep());
		MODULES.add(new InvMove());
		// Render
		MODULES.add(new Esp());
		MODULES.add(new Fullbright());
		MODULES.add(new Xray());
		MODULES.add(new Zoom());
		MODULES.add(new NoRender());
		MODULES.add(new BoxEsp());
		MODULES.add(new Tracers());
		MODULES.add(new Nametags());
		MODULES.add(new StorageEsp());
		MODULES.add(new BlockSearch());
		MODULES.add(new TargetHud());
		MODULES.add(new Trajectories());
		MODULES.add(new ChunkBorders());
		MODULES.add(new LightLevel());
		MODULES.add(new BowSpam());
		MODULES.add(new PopCounter());
		MODULES.add(new Follow());
		MODULES.add(new AutoFarm());
		MODULES.add(new TreeFeller());
		MODULES.add(new Tunnel());
		MODULES.add(new Macros());
		MODULES.add(new ChatFilter());
		MODULES.add(new PacketLogger());
		MODULES.add(new AnchorAura());
		MODULES.add(new BedAura());
		MODULES.add(new TntAura());
		MODULES.add(new Freecam());
		MODULES.add(new EntitySpeed());
		MODULES.add(new AutoReconnect());
		MODULES.add(new InvSort());
		MODULES.add(new AutoBuild());
		MODULES.add(new EntityLogger());
		MODULES.add(new GoTo());
		MODULES.add(new ElytraBot());
		MODULES.add(new HoleEsp());
		MODULES.add(new BreakEsp());
		MODULES.add(new Burrow());
		MODULES.add(new AutoWeb());
		MODULES.add(new AutoMine());
		MODULES.add(new Printer());
		MODULES.add(new AutoTrade());
		MODULES.add(new AutoStash());
		MODULES.add(new AutoSign());
		MODULES.add(new AutoBrew());
		MODULES.add(new AutoEnchant());
		MODULES.add(new AnvilHelper());
		MODULES.add(new WaypointsModule());
		MODULES.add(new Radar());
		// Player
		MODULES.add(new Scaffold());
		MODULES.add(new Nuker());
		MODULES.add(new FastBreak());
		MODULES.add(new ChestStealer());
		MODULES.add(new AutoEat());
		MODULES.add(new AutoTool());
		MODULES.add(new FastPlace());
		MODULES.add(new AutoArmor());
		MODULES.add(new AutoReplenish());
		MODULES.add(new InventoryCleaner());
		MODULES.add(new XCarry());
		MODULES.add(new AutoFish());
		MODULES.add(new AutoRespawn());
		MODULES.add(new AntiAFK());
		// Client
		MODULES.add(new ClientModule());
		MODULES.add(new ChatLogger());
		MODULES.add(new Panic());

		get("Client").loadState(true); // HUD on by default (config can override)

		// Sensible default binds (users can change them in the ClickGUI with a middle click)
		get("Flight").setKey(GLFW.GLFW_KEY_G);
		get("KillAura").setKey(GLFW.GLFW_KEY_R);
		get("Fullbright").setKey(GLFW.GLFW_KEY_B);
		get("Esp").setKey(GLFW.GLFW_KEY_J);
		get("Panic").setKey(GLFW.GLFW_KEY_END);
		get("Xray").setKey(GLFW.GLFW_KEY_X);
		get("Zoom").setKey(GLFW.GLFW_KEY_C);

		UiActions.install(); // menu buttons for every chat command
	}

	public static Module get(String name) {
		for (Module m : MODULES) {
			if (m.name.equalsIgnoreCase(name)) return m;
		}
		return null;
	}

	public static List<Module> byCategory(Category c) {
		List<Module> out = new ArrayList<>();
		for (Module m : MODULES) {
			if (m.category == c) out.add(m);
		}
		return out;
	}

	/** Fired when the connection closes: lets modules throw away state that belongs to the old world/server. */
	public static void onDisconnect() {
		// the disconnect event can arrive on the network thread; module state belongs to the game thread
		Minecraft client = Minecraft.getInstance();
		if (!client.isSameThread()) {
			client.execute(ModuleManager::onDisconnect);
			return;
		}
		Backtrack.clear();
		for (Module m : MODULES) {
			try {
				m.releaseKeys();
				m.stopActions();
				m.onWorldLeave();
			} catch (Throwable t) {
				LOGGER.error("Module {} failed in onWorldLeave", m.name, t);
			}
		}
	}

	/** Is any switched-on module breaking a block right now? */
	public static boolean anyMining() {
		for (Module m : MODULES) {
			if (m.isEnabled() && m.isMining()) return true;
		}
		return false;
	}

	public static void tick() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;

		// Keybinds. The key state is tracked even while a screen is open (so nothing fires when it closes),
		// but only acted on in game. Letting go of a hold bind always counts.
		boolean inGame = mc.screen == null;
		long handle = mc.getWindow().handle();
		for (Module m : MODULES) {
			if (m.getKey() < 0) continue;
			boolean down = GLFW.glfwGetKey(handle, m.getKey()) == GLFW.GLFW_PRESS;
			if (m.holdBind.get()) {
				if (inGame && down && !m.keyWasDown) m.setEnabled(true);
				else if (!down && m.keyWasDown) m.setEnabled(false);
			} else if (inGame && down && !m.keyWasDown) {
				m.toggle();
			}
			m.keyWasDown = down;
		}

		for (Module m : MODULES) {
			if (!m.isEnabled()) continue;
			if (!License.allowed(m)) {
				m.setEnabled(false);
				continue;
			}
			if (mc.screen != null && m.pausesInScreens()) {
				m.releaseKeys();
				m.stopActions();
				continue;
			}
			try {
				long t0 = System.nanoTime();
				m.onTick();
				m.tickMicros = m.tickMicros * 0.95 + ((System.nanoTime() - t0) / 1000.0) * 0.05;
			} catch (Throwable t) {
				// one bad tick (an entity vanishing mid-loop, a world change) shouldn't switch a module off for good
				LOGGER.error("Module {} threw during its tick", m.name, t);
				if (m.tickFailed()) {
					Notifications.push(m.name + " kept crashing and was turned off", 0xFFFF5566);
					m.setEnabled(false);
				}
			}
		}
	}
}
