package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Move;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class Strafe extends Module {
	private final NumberSetting minSpeed = num("Min Speed", 0.24, 0.05, 2.0, 0.02);
	private final NumberSetting maxSpeed = num("Max Speed", 1.0, 0.2, 3.0, 0.05);
	private final NumberSetting control = num("Air Control %", 100, 10, 100, 5);
	private final BoolSetting groundToo = bool("Also On Ground", false);
	private final BoolSetting liquids = bool("Work In Liquids", false);
	private final BoolSetting needForward = bool("Only When Moving Forward", false);

	public Strafe() {
		super("Strafe", "Steer freely in the air without losing speed.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.onClimbable() || p.isFallFlying()) return;
		if (p.onGround() && !groundToo.get()) return;
		if (!liquids.get() && (p.isInWater() || p.isInLava())) return;
		if (needForward.get() && !mc.options.keyUp.isDown()) return;

		double[] d = Move.direction(p);
		if (d == null) return;

		Vec3 v = p.getDeltaMovement();
		double speed = Math.min(maxSpeed.get(), Math.max(minSpeed.get(), Move.horizontalSpeed(p)));
		double k = control.get() / 100.0; // below 100 you keep some of your old momentum, like a real air strafe
		double nx = v.x + (d[0] * speed - v.x) * k;
		double nz = v.z + (d[1] * speed - v.z) * k;
		p.setDeltaMovement(nx, v.y, nz);
	}
}
