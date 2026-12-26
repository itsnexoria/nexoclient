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

	private static final double NEAR = 0.05;

	/**
	 * rect = {minX, minY, maxX, maxY} of the box on screen. A box that is partly behind the camera (you're standing
	 * next to it) is cut at the camera plane instead of being thrown away. Returns false only if all of it is behind.
	 */
	public static boolean projectBox(AABB b, double[] rect) {
		double[][] c = new double[8][3]; // corners in camera space: right, up, depth
		for (int i = 0; i < 8; i++) {
			double dx = ((i & 1) == 0 ? b.minX : b.maxX) - ex;
			double dy = ((i & 2) == 0 ? b.minY : b.maxY) - ey;
			double dz = ((i & 4) == 0 ? b.minZ : b.maxZ) - ez;
			c[i][0] = dx * rx + dz * rz;
			c[i][1] = dx * ux + dy * uy + dz * uz;
			c[i][2] = dx * fx + dy * fy + dz * fz;
		}
		double[] r = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		boolean any = false;
		for (int i = 0; i < 8; i++) {
			if (c[i][2] >= NEAR) {
				grow(r, c[i][0], c[i][1], c[i][2]);
				any = true;
			}
			// the 12 edges: corners that differ in exactly one bit. Where one crosses the camera plane, add the crossing.
			for (int bit = 1; bit <= 4; bit <<= 1) {
				int j = i ^ bit;
				if (j < i || (c[i][2] >= NEAR) == (c[j][2] >= NEAR)) continue;
				double k = (NEAR - c[i][2]) / (c[j][2] - c[i][2]);
				grow(r, c[i][0] + (c[j][0] - c[i][0]) * k, c[i][1] + (c[j][1] - c[i][1]) * k, NEAR);
				any = true;
			}
		}
		if (!any) return false;
		// keep the numbers drawable: a box cut at the camera plane can project very far off screen
		rect[0] = Math.max(-sw, Math.min(2.0 * sw, r[0]));
		rect[1] = Math.max(-sh, Math.min(2.0 * sh, r[1]));
		rect[2] = Math.max(-sw, Math.min(2.0 * sw, r[2]));
		rect[3] = Math.max(-sh, Math.min(2.0 * sh, r[3]));
		return true;
	}

	private static void grow(double[] r, double xc, double yc, double zc) {
		double x = sw * 0.5 * (1.0 + xc / (zc * tanHalf * aspect));
		double y = sh * 0.5 * (1.0 - yc / (zc * tanHalf));
		r[0] = Math.min(r[0], x);
		r[1] = Math.min(r[1], y);
		r[2] = Math.max(r[2], x);
		r[3] = Math.max(r[3], y);
	}
}
