package net.nexoria.client.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Movement-key helpers shared by the movement modules. */
public final class Move {
	private Move() {}

	public static boolean moving() {
		var o = Minecraft.getInstance().options;
		return o.keyUp.isDown() || o.keyDown.isDown() || o.keyLeft.isDown() || o.keyRight.isDown();
	}

	/** Unit vector {x, z} of the direction the movement keys point in (relative to where you look), or null when no key is held. */
	public static double[] direction(LocalPlayer p) {
		var o = Minecraft.getInstance().options;
		double fwd = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0);
		double str = (o.keyRight.isDown() ? 1 : 0) - (o.keyLeft.isDown() ? 1 : 0);
		if (fwd == 0 && str == 0) return null;
		double yaw = Math.toRadians(p.getYRot());
		double dx = fwd * -Math.sin(yaw) + str * -Math.cos(yaw);
		double dz = fwd * Math.cos(yaw) + str * -Math.sin(yaw);
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len == 0) return null;
		return new double[] {dx / len, dz / len};
	}

	public static double horizontalSpeed(LocalPlayer p) {
		var v = p.getDeltaMovement();
		return Math.sqrt(v.x * v.x + v.z * v.z);
	}
}
