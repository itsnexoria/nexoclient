package net.nexoria.client.core;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class Rotations {
	private Rotations() {}

	public static float[] to(Vec3 from, Vec3 target) {
		double dx = target.x - from.x;
		double dy = target.y - from.y;
		double dz = target.z - from.z;
		double flat = Math.sqrt(dx * dx + dz * dz);
		float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
		float pitch = (float) -Math.toDegrees(Math.atan2(dy, flat));
		return new float[] {yaw, pitch};
	}

	public static void face(LocalPlayer p, Vec3 target) {
		float[] r = to(p.getEyePosition(), target);
		p.setYRot(r[0]);
		p.setXRot(Mth.clamp(r[1], -90f, 90f));
	}

	/** factor 1 = snap, smaller = slower/smoother. */
	public static void smooth(LocalPlayer p, Vec3 target, float factor) {
		float[] r = to(p.getEyePosition(), target);
		float dyaw = Mth.wrapDegrees(r[0] - p.getYRot());
		float dpitch = r[1] - p.getXRot();
		p.setYRot(p.getYRot() + dyaw * factor);
		p.setXRot(Mth.clamp(p.getXRot() + dpitch * factor, -90f, 90f));
	}
}
