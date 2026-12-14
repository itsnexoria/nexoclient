package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

/** Full air control: change direction mid-air while keeping your speed. */
public class Strafe extends Module {
	private final NumberSetting minSpeed = num("Min Speed", 0.24, 0.1, 0.6, 0.02);

	public Strafe() {
		super("Strafe", "Steer freely in the air without losing speed.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.onGround() || p.isInWater() || p.isInLava() || p.onClimbable() || p.isFallFlying()) return;

		double fwd = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
		double str = (mc.options.keyRight.isDown() ? 1 : 0) - (mc.options.keyLeft.isDown() ? 1 : 0);
		if (fwd == 0 && str == 0) return;

		double yaw = Math.toRadians(p.getYRot());
		double dx = fwd * -Math.sin(yaw) + str * -Math.cos(yaw);
		double dz = fwd * Math.cos(yaw) + str * -Math.sin(yaw);
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len == 0) return;

		Vec3 v = p.getDeltaMovement();
		double speed = Math.max(minSpeed.get(), Math.sqrt(v.x * v.x + v.z * v.z));
		p.setDeltaMovement(dx / len * speed, v.y, dz / len * speed);
	}
}
