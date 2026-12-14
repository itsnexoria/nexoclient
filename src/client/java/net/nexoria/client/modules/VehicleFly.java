package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

/** Fly boats, minecarts and mounts. Servers often rubber-band vehicles, so results vary. */
public class VehicleFly extends Module {
	private final NumberSetting speed = num("Speed", 1.0, 0.2, 3.0, 0.1);
	private final NumberSetting vertical = num("Vertical", 0.5, 0.1, 2.0, 0.1);

	public VehicleFly() {
		super("VehicleFly", "Control your vehicle's flight: WASD + Space/Shift.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		Entity v = p.getVehicle();
		if (v == null) return;

		double fwd = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
		double str = (mc.options.keyRight.isDown() ? 1 : 0) - (mc.options.keyLeft.isDown() ? 1 : 0);
		double yaw = Math.toRadians(p.getYRot());
		double dx = fwd * -Math.sin(yaw) + str * -Math.cos(yaw);
		double dz = fwd * Math.cos(yaw) + str * -Math.sin(yaw);
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len > 0) {
			dx = dx / len * speed.get();
			dz = dz / len * speed.get();
		}
		double dy = 0;
		if (mc.options.keyJump.isDown()) dy += vertical.get();
		if (mc.options.keyShift.isDown()) dy -= vertical.get();

		v.setDeltaMovement(dx, dy, dz);
	}
}
