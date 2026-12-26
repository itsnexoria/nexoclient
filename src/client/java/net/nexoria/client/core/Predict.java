package net.nexoria.client.core;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Projects an entity's hitbox forward by its current velocity, scaled by your own connection latency plus
 * travel time to the target. Backtrack aims at "a moment ago"; this aims at "a moment from now" - the other
 * half of the same idea, and together they cover a strafing target from both directions. Most free clients
 * only ever target "right now".
 */
public final class Predict {
	private Predict() {}

	/** Hitbox shifted forward by its current velocity, leadTicks ticks (50ms each) into the future. */
	public static AABB boxAhead(Entity e, double leadTicks) {
		Vec3 v = e.getDeltaMovement();
		// ignore a vertical component from falling/jumping - leading upward or downward reads as blatant
		return e.getBoundingBox().move(v.x * leadTicks, 0, v.z * leadTicks);
	}

	/** Lead time: half your ping (packet travel there) plus the tick the server needs to apply it, in ticks. */
	public static double leadTicks(double pingMs) {
		return Math.max(0.0, (pingMs / 2.0 + 50.0) / 50.0);
	}
}
