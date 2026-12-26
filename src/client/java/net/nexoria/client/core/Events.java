package net.nexoria.client.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.nexoria.client.gui.Notifications;
import net.nexoria.client.modules.ClientModule;

/** Central packet dispatch (called from ConnectionMixin) + the rubberband guard. */
public final class Events {
	public static volatile boolean stats;
	private static final Map<String, LongAdder> SENT = new ConcurrentHashMap<>();
	private static final Map<String, LongAdder> RECV = new ConcurrentHashMap<>();
	private static final ThreadLocal<Boolean> BYPASS = ThreadLocal.withInitial(() -> false);

	private static final long[] RUBBER = new long[3];
	private static int rubberIdx;

	private static final String[] MOVEMENT = {
		"Flight", "Speed", "Step", "Timer", "LongJump", "Jetpack", "Strafe", "NoClip", "VehicleFly",
		"ElytraFly", "Spider", "HighJump", "Glide", "Jesus", "Parkour", "AirJump", "ReverseStep"
	};

	private Events() {}

	/** Sends a packet without running it through the module hooks (use for packets a module releases itself). */
	public static void sendRaw(Packet<?> packet) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.getConnection() == null) return;
		BYPASS.set(true);
		try {
			mc.getConnection().send(packet);
		} finally {
			BYPASS.set(false);
		}
	}

	public static boolean send(Packet<?> p) {
		if (stats) SENT.computeIfAbsent(p.getClass().getSimpleName(), k -> new LongAdder()).increment();
		if (BYPASS.get() || Minecraft.getInstance().player == null) return true;
		if (p instanceof net.minecraft.network.protocol.game.ServerboundMovePlayerPacket movePacket) {
			var fake = SilentRotations.substitute(movePacket);
			if (fake != null) {
				sendRaw(fake);
				return false; // the real packet (with your true camera angle) never goes out
			}
		}
		for (Module m : ModuleManager.MODULES) {
			try {
				if (m.isEnabled() && m instanceof PacketListener l && !l.onSend(p)) return false;
			} catch (Throwable t) {
				faulted(m, t);
			}
		}
		return true;
	}

	public static boolean receive(Packet<?> p) {
		if (stats) RECV.computeIfAbsent(p.getClass().getSimpleName(), k -> new LongAdder()).increment();
		if (Minecraft.getInstance().player == null) return true;
		Tps.onPacket();
		if (p instanceof ClientboundSetTimePacket) Tps.onTimeUpdate();
		if (p instanceof ClientboundPlayerPositionPacket) rubberband();
		Backtrack.onReceive(p); // always recorded; cheap, and modules opt in per-call with boxAt()
		for (Module m : ModuleManager.MODULES) {
			try {
				if (m.isEnabled() && m instanceof PacketListener l && !l.onReceive(p)) return false;
			} catch (Throwable t) {
				faulted(m, t);
			}
		}
		return true;
	}

	/** A module threw inside a packet hook: log it and switch it off, but let the packet through. */
	private static void faulted(Module m, Throwable t) {
		ModuleManager.LOGGER.error("Module {} failed in a packet hook, disabling it", m.name, t);
		Minecraft.getInstance().execute(() -> m.setEnabled(false));
	}

	// ------------------------------------------------------------ rubberband guard

	private static synchronized void rubberband() {
		ClientModule cm = ClientModule.INSTANCE;
		if (cm == null || !cm.antiRubberband.get()) return;
		long now = System.currentTimeMillis();
		RUBBER[rubberIdx] = now;
		rubberIdx = (rubberIdx + 1) % RUBBER.length;
		for (long t : RUBBER) {
			if (now - t > 3000) return; // need 3 teleports within 3 seconds
		}
		java.util.Arrays.fill(RUBBER, 0L);
		Minecraft.getInstance().execute(Events::tripRubberband);
	}

	private static void tripRubberband() {
		List<String> off = new ArrayList<>();
		for (String name : MOVEMENT) {
			Module m = ModuleManager.get(name);
			if (m != null && m.isEnabled()) {
				m.setEnabled(false);
				off.add(name);
			}
		}
		if (!off.isEmpty()) {
			Notifications.push("Rubberband detected - disabled " + String.join(", ", off), 0xFFFFD24D);
		}
	}

	// ------------------------------------------------------------ stats for .debug packets

	public static String report() {
		StringBuilder sb = new StringBuilder();
		sb.append("\u00a7dSent:\u00a7f ").append(top(SENT)).append("\n\u00a7dReceived:\u00a7f ").append(top(RECV));
		return sb.toString();
	}

	public static void resetStats() {
		SENT.clear();
		RECV.clear();
	}

	private static String top(Map<String, LongAdder> m) {
		if (m.isEmpty()) return "(nothing yet)";
		List<Map.Entry<String, LongAdder>> l = new ArrayList<>(m.entrySet());
		l.sort((a, b) -> Long.compare(b.getValue().sum(), a.getValue().sum()));
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < Math.min(8, l.size()); i++) {
			if (i > 0) sb.append(", ");
			sb.append(l.get(i).getKey()).append(" x").append(l.get(i).getValue().sum());
		}
		return sb.toString();
	}
}
