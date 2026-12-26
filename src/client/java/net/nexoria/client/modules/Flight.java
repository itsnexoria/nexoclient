package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Move;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class Flight extends Module {
	private final ModeSetting mode = mode("Mode", "Velocity", "Velocity", "Creative", "Smooth", "Glide");
	private final NumberSetting speed = num("Speed", 1.0, 0.1, 10.0, 0.1);
	private final NumberSetting vSpeed = num("Vertical Speed", 1.0, 0.1, 10.0, 0.1);
	private final NumberSetting accel = num("Acceleration", 0.25, 0.05, 1.0, 0.05);
	private final NumberSetting sprintMult = num("Sprint Multiplier", 1.0, 1.0, 3.0, 0.1);
	private final BoolSetting antiKick = bool("Anti-Kick", true);
	private final NumberSetting kickInterval = num("Anti-Kick Interval (ticks)", 30, 5, 80, 1);
	private final NumberSetting kickDrop = num("Anti-Kick Drop", 0.05, 0.01, 0.5, 0.01);
	private final NumberSetting hoverWobble = num("Hover Wobble", 0.0, 0.0, 0.2, 0.01);
	private final NumberSetting glideFall = num("Glide Fall Speed", 0.04, 0.0, 0.3, 0.01);
	private final BoolSetting resetFall = bool("Reset Fall Distance", true);
	private final BoolSetting stopOnDisable = bool("Stop Motion On Disable", true);
	private final BoolSetting noWater = bool("Pause In Liquids", false);

	private boolean creativeApplied;
	private int tick;
	private double curX, curZ;

	public Flight() {
		super("Flight", "Fly freely. Space = up, Shift = down. Server needs allow-flight=true.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (noWater.get() && (p.isInWater() || p.isInLava())) return;

		if (mode.is("Creative")) {
			Abilities ab = p.getAbilities();
			ab.mayfly = true;
			ab.flying = true;
			ab.setFlyingSpeed(0.05f * speed.getFloat());
			creativeApplied = true;
			if (resetFall.get()) p.fallDistance = 0;
			return;
		}
		if (creativeApplied) restoreAbilities();

		double s = speed.get();
		if (p.isSprinting() && sprintMult.get() > 1.0) s *= sprintMult.get();
		double[] d = Move.direction(p);
		double dx = d == null ? 0 : d[0] * s;
		double dz = d == null ? 0 : d[1] * s;

		if (mode.is("Smooth")) { // accelerate / decelerate instead of instant speed changes
			curX += (dx - curX) * accel.get();
			curZ += (dz - curZ) * accel.get();
			dx = curX;
			dz = curZ;
		}

		double dy = 0;
		boolean vertical = false;
		if (mc.options.keyJump.isDown()) {
			dy += vSpeed.get();
			vertical = true;
		}
		if (mc.options.keyShift.isDown()) {
			dy -= vSpeed.get();
			vertical = true;
		}
		if (mode.is("Glide") && !vertical) dy = -glideFall.get();

		if (!vertical) {
			tick++;
			// servers kick for "floating too long" - dip slightly now and then
			if (antiKick.get() && tick % kickInterval.getInt() == 0) dy = -kickDrop.get();
			// a perfectly still hover looks scripted; a tiny bob doesn't
			else if (hoverWobble.get() > 0 && !mode.is("Glide")) dy = Math.sin(tick * 0.45) * hoverWobble.get();
		}

		if (resetFall.get()) p.fallDistance = 0;
		p.setDeltaMovement(new Vec3(dx, dy, dz));
	}

	@Override
	protected void onDisable() {
		curX = 0;
		curZ = 0;
		tick = 0;
		if (creativeApplied) restoreAbilities();
		if (stopOnDisable.get() && mc.player != null && !mode.is("Creative")) {
			Vec3 v = mc.player.getDeltaMovement();
			mc.player.setDeltaMovement(v.x * 0.2, Math.min(v.y, 0), v.z * 0.2);
		}
	}

	@Override
	public void onWorldLeave() {
		if (creativeApplied) restoreAbilities();
		creativeApplied = false;
		curX = 0;
		curZ = 0;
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
