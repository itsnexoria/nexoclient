package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Walk/fly through blocks. Most servers will rubber-band this. */
public class NoClip extends Module {
	private final BoolSetting fly = bool("Fly", true);
	private final NumberSetting speed = num("Speed", 0.6, 0.1, 3.0, 0.1);

	public NoClip() {
		super("NoClip", "Move through blocks (Space/Shift = up/down).", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		p.noPhysics = true;
		if (!fly.get()) return;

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
		if (mc.player != null && !mc.player.isSpectator()) mc.player.noPhysics = false;
	}
}
