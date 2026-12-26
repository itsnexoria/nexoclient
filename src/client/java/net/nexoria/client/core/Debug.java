package net.nexoria.client.core;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.Connection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.nexoria.client.mixin.MinecraftAccessor;

/** Implements ".debug mixins | perf | packets". */
public final class Debug {
	private record Hook(String label, Class<?> target, String marker) {}

	private static final List<Hook> HOOKS = List.of(
		new Hook("Velocity: knockback packets", Entity.class, "nexo$lerpMotion"),
		new Hook("NoPush", Entity.class, "nexo$push"),
		new Hook("NoClip / Freecam pass-through", net.minecraft.client.player.LocalPlayer.class, "nexo$passThroughBlocks"),
		new Hook("NoPush (water/lava currents)", net.minecraft.world.entity.player.Player.class, "nexo$noFluidPush"),
		new Hook("Esp: glow", Entity.class, "nexo$glow"),
		new Hook("Esp: outline color", Entity.class, "nexo$teamColor"),
		new Hook("Hitboxes", Entity.class, "nexo$pickRadius"),
		new Hook("Esp: appear glowing", Minecraft.class, "nexo$appearGlowing"),
		new Hook("Velocity: explosions", ClientPacketListener.class, "nexo$explosionKnockback"),
		new Hook("NoSlow (item use)", LocalPlayer.class, "nexo$slowDueToItem"),
		new Hook("NoSlow (input)", LocalPlayer.class, "nexo$modifyInputUsingItem"),
		new Hook("NoRender: hurt cam", GameRenderer.class, "nexo$bobHurt"),
		new Hook("Zoom: fov", GameRenderer.class, "nexo$getFov"),
		new Hook("NoRender: vignette", Gui.class, "nexo$vignette"),
		new Hook("Xray (vanilla renderer)", Block.class, "nexo$shouldRenderFace"),
		new Hook("Xray (cave culling)", net.minecraft.client.renderer.SectionOcclusionGraph.class, "nexo$facesCanSeeEachother"),
		new Hook("Xray (fluids)", net.minecraft.client.renderer.block.LiquidBlockRenderer.class, "nexo$xrayFluids"),
		new Hook("Timer", DeltaTracker.Timer.class, "nexo$advance"),
		new Hook("Packets: incoming", Connection.class, "nexo$onReceive"),
		new Hook("Packets: outgoing", Connection.class, "nexo$onSend"));

	private Debug() {}

	public static void mixins() {
		int ok = 0;
		int bad = 0;
		for (Hook h : HOOKS) {
			boolean attached = attached(h.target(), h.marker());
			Commands.say((attached ? "\u00a7aOK      " : "\u00a7cMISSING ") + "\u00a7f" + h.label());
			if (attached) ok++; else bad++;
		}

		boolean acc = MinecraftAccessor.class.isAssignableFrom(Minecraft.class);
		Commands.say((acc ? "\u00a7aOK      " : "\u00a7cMISSING ") + "\u00a7fFastPlace accessor");
		if (acc) ok++; else bad++;

		boolean gm = net.nexoria.client.mixin.MultiPlayerGameModeAccessor.class.isAssignableFrom(net.minecraft.client.multiplayer.MultiPlayerGameMode.class);
		Commands.say((gm ? "\u00a7aOK      " : "\u00a7cMISSING ") + "\u00a7fFastBreak accessor");
		if (gm) ok++; else bad++;

		try {
			Class<?> indigo = Class.forName("net.fabricmc.fabric.impl.client.indigo.renderer.render.BlockRenderInfo");
			boolean a = attached(indigo, "nexo$shouldDrawSide");
			Commands.say((a ? "\u00a7aOK      " : "\u00a7cMISSING ") + "\u00a7fXray (Indigo renderer)");
			if (a) ok++; else bad++;
		} catch (Throwable t) {
			Commands.say("\u00a77n/a     \u00a7fXray (Indigo renderer) - Indigo not present (Sodium?)");
		}

		sodiumCheck("net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext", "nexo$isFaceCulled", "Xray (Sodium faces)");
		sodiumCheck("net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager", "nexo$noOcclusionCulling", "Xray (Sodium cave culling)");

		Commands.say("\u00a7f" + ok + " hooks attached, " + bad + " missing."
			+ (bad > 0 ? " Modules using a missing hook will do nothing - send me this list + latest.log." : ""));
	}

	/** Sodium hooks are optional: only reported when Sodium is actually installed. */
	private static void sodiumCheck(String className, String marker, String label) {
		try {
			Class<?> c = Class.forName(className);
			boolean a = attached(c, marker);
			Commands.say((a ? "\u00a7aOK      " : "\u00a7cMISSING ") + "\u00a7f" + label);
		} catch (Throwable t) {
			Commands.say("\u00a77n/a     \u00a7f" + label + " - Sodium not installed");
		}
	}

	private static boolean attached(Class<?> c, String marker) {
		try {
			for (Method m : c.getDeclaredMethods()) {
				if (m.getName().contains(marker)) return true;
			}
		} catch (Throwable ignored) {
			// class could not be introspected
		}
		return false;
	}

	public static void perf() {
		List<Module> list = new ArrayList<>(ModuleManager.MODULES);
		list.removeIf(m -> !m.isEnabled());
		list.sort(Comparator.comparingDouble((Module m) -> m.tickMicros + m.renderMicros).reversed());
		if (list.isEmpty()) {
			Commands.say("No modules enabled.");
			return;
		}
		Commands.say("\u00a7dModule cost per tick/frame (microseconds, smoothed):");
		for (int i = 0; i < Math.min(10, list.size()); i++) {
			Module m = list.get(i);
			Commands.say(String.format("\u00a7f%-14s tick %6.0f   render %6.0f", m.name, m.tickMicros, m.renderMicros));
		}
		Commands.say("\u00a77A tick is 50000us, a 60 fps frame is ~16000us. Anything above ~1000 is worth a look.");
	}

	public static void packets(String arg) {
		switch (arg) {
			case "on":
				Events.stats = true;
				Commands.say("Packet counting ON. Use .debug packets show");
				break;
			case "off":
				Events.stats = false;
				Commands.say("Packet counting OFF.");
				break;
			case "reset":
				Events.resetStats();
				Commands.say("Counters reset.");
				break;
			default:
				if (!Events.stats) Commands.say("(counting is off - use .debug packets on)");
				for (String line : Events.report().split("\n")) Commands.say(line);
		}
	}
}
