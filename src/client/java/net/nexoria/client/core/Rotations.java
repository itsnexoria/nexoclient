package net.nexoria.client.core;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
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

	/**
	 * Smooth turn with the extras that make it look human.
	 *
	 * @param factor   fraction of the remaining angle turned this tick (1 = snap)
	 * @param maxStep  most degrees turned per tick on either axis (0 = no limit)
	 * @param noise    random wobble in degrees added to each step (0 = none)
	 * @param gcd      snap the result to real mouse step sizes
	 */
	public static void smoothHuman(LocalPlayer p, Vec3 target, float factor, float maxStep, float noise, boolean gcd) {
		float[] r = to(p.getEyePosition(), target);
		float dyaw = Mth.wrapDegrees(r[0] - p.getYRot()) * factor;
		float dpitch = (r[1] - p.getXRot()) * factor;
		if (maxStep > 0f) {
			dyaw = Mth.clamp(dyaw, -maxStep, maxStep);
			dpitch = Mth.clamp(dpitch, -maxStep, maxStep);
		}
		if (noise > 0f) {
			dyaw += (float) (Humanize.gauss() * noise);
			dpitch += (float) (Humanize.gauss() * noise * 0.6);
		}
		float oy = p.getYRot();
		float ox = p.getXRot();
		float ny = oy + dyaw;
		float nx = Mth.clamp(ox + dpitch, -90f, 90f);
		if (gcd) {
			ny = Humanize.gcdSnap(oy, ny);
			nx = Mth.clamp(Humanize.gcdSnap(ox, nx), -90f, 90f);
		}
		p.setYRot(ny);
		p.setXRot(nx);
	}

	/** Angle in degrees between where the player looks and a point. */
	public static double angleTo(LocalPlayer p, Vec3 point) {
		Vec3 to = point.subtract(p.getEyePosition());
		double len = to.length();
		if (len < 1.0E-4) return 0;
		double dot = Math.max(-1.0, Math.min(1.0, p.getLookAngle().dot(to) / len));
		return Math.toDegrees(Math.acos(dot));
	}

	/**
	 * Tells the server where you're looking right now. Without this the movement packet with the new rotation only goes
	 * out on the next tick, so an attack sent this tick would be checked against the old direction.
	 */
	public static void sync(LocalPlayer p) {
		p.connection.send(new ServerboundMovePlayerPacket.Rot(p.getYRot(), p.getXRot(), p.onGround(), p.horizontalCollision));
	}
}
