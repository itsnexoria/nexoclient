package net.nexoria.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.modules.Zoom;

/**
 * Projects world positions onto the GUI layer (first-person view) so we can draw 2D ESP boxes,
 * tracers, nametags and waypoints with plain GuiGraphics calls. No custom render pipelines needed.
 */
public final class Projector {
	private static double ex, ey, ez;
	private static double fx, fy, fz;
	private static double rx, rz;
	private static double ux, uy, uz;
	private static double tanHalf, aspect;
	private static int sw, sh;

	private Projector() {}

	public static int width() {
		return sw;
	}

	public static int height() {
		return sh;
	}

	public static void begin(float pt) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		if (p == null) return;

		Vec3 eye = p.getEyePosition(pt);
		ex = eye.x;
		ey = eye.y;
		ez = eye.z;

		double yaw = Math.toRadians(Mth.lerp(pt, p.yRotO, p.getYRot()));
		double pitch = Math.toRadians(Mth.lerp(pt, p.xRotO, p.getXRot()));
		double cp = Math.cos(pitch);
		fx = -Math.sin(yaw) * cp;
		fy = -Math.sin(pitch);
		fz = Math.cos(yaw) * cp;
		rx = -Math.cos(yaw);
		rz = -Math.sin(yaw);
		// up = right x forward (right has no y component)
		ux = -rz * fy;
		uy = rz * fx - rx * fz;
		uz = rx * fy;

		double fov = mc.options.fov().get();
		tanHalf = Math.tan(Math.toRadians(fov) / 2.0);
		if (Zoom.active()) tanHalf /= Zoom.INSTANCE.factor();
		aspect = (double) mc.getWindow().getWidth() / Math.max(1, mc.getWindow().getHeight());
		sw = mc.getWindow().getGuiScaledWidth();
		sh = mc.getWindow().getGuiScaledHeight();
	}

	/** out = {screenX, screenY, depth}. Returns false when the point is behind the camera. */
	public static boolean project(double x, double y, double z, double[] out) {
		double dx = x - ex;
		double dy = y - ey;
		double dz = z - ez;
		double zc = dx * fx + dy * fy + dz * fz;
		if (zc < 0.05) return false;
		double xc = dx * rx + dz * rz;
		double yc = dx * ux + dy * uy + dz * uz;
		out[0] = sw * 0.5 * (1.0 + xc / (zc * tanHalf * aspect));
		out[1] = sh * 0.5 * (1.0 - yc / (zc * tanHalf));
		out[2] = zc;
		return true;
	}

	/** rect = {minX, minY, maxX, maxY}. Returns false if any corner is behind the camera. */
	public static boolean projectBox(AABB b, double[] rect) {
		double[] o = new double[3];
		double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
		for (int i = 0; i < 8; i++) {
			double x = (i & 1) == 0 ? b.minX : b.maxX;
			double y = (i & 2) == 0 ? b.minY : b.maxY;
			double z = (i & 4) == 0 ? b.minZ : b.maxZ;
			if (!project(x, y, z, o)) return false;
			minX = Math.min(minX, o[0]);
			maxX = Math.max(maxX, o[0]);
			minY = Math.min(minY, o[1]);
			maxY = Math.max(maxY, o[1]);
		}
		rect[0] = minX;
		rect[1] = minY;
		rect[2] = maxX;
		rect[3] = maxY;
		return true;
	}
}
