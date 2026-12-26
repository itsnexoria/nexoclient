package net.nexoria.client.core;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/**
 * Keeps a short history of where every entity actually was, so a module can target "a moment ago" instead
 * of "right now". A server that moves an entity 50ms before the client renders it already expects some lag
 * tolerance in its hit detection - this uses that same tolerance on purpose instead of fighting it.
 * Always on (cheap: capped per-entity deque), modules opt in per-call via boxAt().
 */
public final class Backtrack {
	private record Snapshot(long t, AABB box) {}

	private static final Map<UUID, ArrayDeque<Snapshot>> HISTORY = new ConcurrentHashMap<>();
	private static final int KEEP_MS = 1000;

	private Backtrack() {}

	/** Called from Events.receive for every packet - cheap no-op for anything that isn't entity movement. */
	public static void onReceive(Packet<?> packet) {
		Entity e = null;
		if (packet instanceof ClientboundMoveEntityPacket mv) {
			var level = net.minecraft.client.Minecraft.getInstance().level;
			e = level == null ? null : mv.getEntity(level);
		} else if (packet instanceof ClientboundTeleportEntityPacket tp) {
			var level = net.minecraft.client.Minecraft.getInstance().level;
			e = level == null ? null : level.getEntity(tp.id());
		}
		if (e == null) return;
		record(e);
	}

	private static void record(Entity e) {
		long now = System.currentTimeMillis();
		ArrayDeque<Snapshot> q = HISTORY.computeIfAbsent(e.getUUID(), k -> new ArrayDeque<>());
		synchronized (q) {
			q.addLast(new Snapshot(now, e.getBoundingBox()));
			while (!q.isEmpty() && now - q.peekFirst().t() > KEEP_MS) q.pollFirst();
		}
	}

	/** The entity's hitbox as it was msAgo milliseconds ago, or its current one if there's no history that old. */
	public static AABB boxAt(Entity e, int msAgo) {
		ArrayDeque<Snapshot> q = HISTORY.get(e.getUUID());
		if (q == null || q.isEmpty()) return e.getBoundingBox();
		long target = System.currentTimeMillis() - msAgo;
		synchronized (q) {
			AABB best = e.getBoundingBox();
			for (Snapshot s : q) {
				if (s.t() > target) break;
				best = s.box();
			}
			return best;
		}
	}

	public static void forget(Entity e) {
		HISTORY.remove(e.getUUID());
	}

	public static void clear() {
		HISTORY.clear();
	}
}
