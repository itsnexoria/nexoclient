package net.nexoria.client.core;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Picks the player a combat module should go after. */
public final class Targets {
	private Targets() {}

	/** Nearest living, non-friend, non-bot player within {@code range} blocks, or null. */
	public static Player nearestPlayer(double range) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null) return null;
		Player best = null;
		double bestD = range * range;
		for (Player o : mc.level.players()) {
			if (o == mc.player || !o.isAlive() || o.isSpectator() || Friends.is(o) || AntiBot.isBot(o)) continue;
			double d = o.distanceToSqr(mc.player);
			if (d <= bestD) {
				bestD = d;
				best = o;
			}
		}
		return best;
	}
}
