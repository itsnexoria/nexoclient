package net.nexoria.client.core;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Aims at the server without touching your camera. A fake yaw/pitch is tracked here instead of on the
 * player; {@link Events} substitutes it into every outgoing rotation packet while it is fresh, so attacks
 * and crystal placements land correctly while your screen keeps looking wherever your mouse actually is.
 * Most free clients just call Rotations.face/smoothHuman on the real player - this is the difference between
 * your camera visibly snapping to every target and nobody spectating you ever noticing.
 */
public final class SilentRotations {
	private static volatile float yaw;
	private static volatile float pitch;
	private static volatile long expires;

	private SilentRotations() {}

	public static boolean active() {
		return System.currentTimeMillis() < expires;
	}

	public static float yaw() {
		return yaw;
	}

	public static float pitch() {
		return pitch;
	}

	/** Same shape as Rotations.face, but fake: holds for one tick so the next outgoing packet picks it up. */
	public static void face(LocalPlayer p, Vec3 target) {
		float[] r = Rotations.to(p.getEyePosition(), target);
		set(r[0], Mth.clamp(r[1], -90f, 90f));
	}

	/** Same shape as Rotations.smoothHuman, but fake - eases toward the target from the last fake angle, not the camera. */
	public static void smoothHuman(LocalPlayer p, Vec3 target, float factor, float maxStep, float noise, boolean gcd) {
		float fromYaw = active() ? yaw : p.getYRot();
		float fromPitch = active() ? pitch : p.getXRot();
		float[] r = Rotations.to(p.getEyePosition(), target);
		float dyaw = Mth.wrapDegrees(r[0] - fromYaw) * factor;
		float dpitch = (r[1] - fromPitch) * factor;
		if (maxStep > 0f) {
			dyaw = Mth.clamp(dyaw, -maxStep, maxStep);
			dpitch = Mth.clamp(dpitch, -maxStep, maxStep);
		}
		if (noise > 0f) {
			dyaw += (float) (Humanize.gauss() * noise);
			dpitch += (float) (Humanize.gauss() * noise * 0.6);
		}
		float ny = fromYaw + dyaw;
		float nx = Mth.clamp(fromPitch + dpitch, -90f, 90f);
		if (gcd) {
			ny = Humanize.gcdSnap(fromYaw, ny);
			nx = Mth.clamp(Humanize.gcdSnap(fromPitch, nx), -90f, 90f);
		}
		set(ny, nx);
	}

	private static void set(float y, float x) {
		yaw = y;
		pitch = x;
		expires = System.currentTimeMillis() + 150; // a couple of ticks of slack for packet ordering
	}

	/** Sends the fake rotation immediately instead of waiting for the next natural movement packet. */
	public static void sync(LocalPlayer p) {
		Events.sendRaw(new ServerboundMovePlayerPacket.Rot(yaw, pitch, p.onGround(), p.horizontalCollision));
	}

	/** Rewrites an outgoing rotation-bearing movement packet to carry the fake angle. Returns null for anything else. */
	static ServerboundMovePlayerPacket substitute(ServerboundMovePlayerPacket packet) {
		if (!active()) return null;
		LocalPlayer p = net.minecraft.client.Minecraft.getInstance().player;
		if (p == null) return null;
		// there's no accessor to read horizontalCollision back off the packet itself - the rest of this
		// codebase (NoFall included) always reads it straight off the player, which is what it was built from
		boolean hCollision = p.horizontalCollision;
		if (packet instanceof ServerboundMovePlayerPacket.Rot) {
			return new ServerboundMovePlayerPacket.Rot(yaw, pitch, packet.isOnGround(), hCollision);
		}
		if (packet instanceof ServerboundMovePlayerPacket.PosRot) {
			return new ServerboundMovePlayerPacket.PosRot(packet.getX(0), packet.getY(0), packet.getZ(0), yaw, pitch, packet.isOnGround(), hCollision);
		}
		return null;
	}
}
