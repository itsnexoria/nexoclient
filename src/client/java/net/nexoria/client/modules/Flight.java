package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class Flight extends Module {
	private final ModeSetting mode = mode("Mode", "Velocity", "Velocity", "Creative");
	private final NumberSetting speed = num("Speed", 1.0, 0.1, 5.0, 0.1);
	private boolean creativeApplied;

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

		double dy = 0;
		if (mc.options.keyJump.isDown()) dy += s;
		if (mc.options.keyShift.isDown()) dy -= s;

		p.setDeltaMovement(dx, dy, dz);
	}

	@Override
	protected void onDisable() {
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
