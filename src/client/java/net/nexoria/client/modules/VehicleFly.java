package net.nexoria.client.modules;

import net.minecraft.world.phys.Vec3;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Move;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class VehicleFly extends Module {
	private final NumberSetting speed = num("Speed", 1.0, 0.2, 8.0, 0.1);
	private final NumberSetting vertical = num("Vertical", 0.5, 0.1, 5.0, 0.1);
	private final NumberSetting accel = num("Acceleration", 1.0, 0.05, 1.0, 0.05);
	private final BoolSetting followLook = bool("Fly Where You Look", false);
	private final BoolSetting noGravityDrop = bool("Hold Height When Idle", true);
	private double cx, cy, cz;

	public VehicleFly() {
		super("VehicleFly", "Control your vehicle's flight: WASD + Space/Shift.", Category.MOVEMENT);
	}

	@Override
	protected void onDisable() {
		cx = cy = cz = 0;
	}

	@Override
	public void onWorldLeave() {
		cx = cy = cz = 0;
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		Entity v = p.getVehicle();
		if (v == null) {
			cx = cy = cz = 0;
			return;
		}

		double dx = 0;
		double dy = 0;
		double dz = 0;
		boolean forward = mc.options.keyUp.isDown();
		if (followLook.get() && forward) {
			Vec3 look = p.getLookAngle();
			dx = look.x * speed.get();
			dy = look.y * speed.get();
			dz = look.z * speed.get();
		} else {
			double[] d = Move.direction(p);
			if (d != null) {
				dx = d[0] * speed.get();
				dz = d[1] * speed.get();
			}
		}
		if (mc.options.keyJump.isDown()) dy += vertical.get();
		if (mc.options.keyShift.isDown()) dy -= vertical.get();
		if (!noGravityDrop.get() && dy == 0) dy = -0.04;

		double k = accel.get(); // below 1 the vehicle eases toward the target speed instead of snapping to it
		cx += (dx - cx) * k;
		cy += (dy - cy) * k;
		cz += (dz - cz) * k;
		v.setDeltaMovement(cx, cy, cz);
	}
}
