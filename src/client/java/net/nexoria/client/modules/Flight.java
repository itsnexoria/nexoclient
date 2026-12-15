package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class Flight extends Module {
	private final ModeSetting mode = mode("Mode", "Velocity", "Velocity", "Creative", "Smooth");
	private final NumberSetting speed = num("Speed", 1.0, 0.1, 5.0, 0.1);
	private final BoolSetting antiKick = bool("Anti-Kick", true);
	private boolean creativeApplied;
	private int tick;
	private double curX, curZ;

	public Flight() {
		super("Flight", "Fly freely. Space = up, Shift = down. Server needs allow-flight=true.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;

		if (mode.is("Creative")) {
			Abilities ab = p.getAbilities();
			ab.mayfly = true;
			ab.flying = true;
			ab.setFlyingSpeed(0.05f * speed.getFloat());
			creativeApplied = true;
			return;
		}
		if (creativeApplied) restoreAbilities();

		double s = speed.get();
		double yaw = Math.toRadians(p.getYRot());
		double fwd = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
		double str = (mc.options.keyRight.isDown() ? 1 : 0) - (mc.options.keyLeft.isDown() ? 1 : 0);

		double dx = fwd * -Math.sin(yaw) + str * -Math.cos(yaw);
		double dz = fwd * Math.cos(yaw) + str * -Math.sin(yaw);
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len > 0) {
			dx = dx / len * s;
			dz = dz / len * s;
		}

		if (mode.is("Smooth")) { // accelerate / decelerate instead of instant speed changes
			curX += (dx - curX) * 0.25;
			curZ += (dz - curZ) * 0.25;
			dx = curX;
			dz = curZ;
		}

		double dy = 0;
		if (mc.options.keyJump.isDown()) dy += s;
		if (mc.options.keyShift.isDown()) dy -= s;

		// servers kick for "floating too long" - dip slightly now and then
		if (antiKick.get() && dy == 0 && ++tick % 30 == 0) dy = -0.05;

		p.setDeltaMovement(new Vec3(dx, dy, dz));
	}

	@Override
	protected void onDisable() {
		curX = 0;
		curZ = 0;
		tick = 0;
		if (creativeApplied) restoreAbilities();
	}

	private void restoreAbilities() {
		creativeApplied = false;
		LocalPlayer p = mc.player;
		if (p == null || p.isCreative() || p.isSpectator()) return;
		Abilities ab = p.getAbilities();
		ab.mayfly = false;
		ab.flying = false;
		ab.setFlyingSpeed(0.05f);
	}
}
