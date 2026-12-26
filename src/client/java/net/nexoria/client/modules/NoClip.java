package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Move;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class NoClip extends Module {
	private static NoClip instance;
	private final BoolSetting fly = bool("Fly", true);
	private final NumberSetting speed = num("Speed", 0.6, 0.1, 5.0, 0.1);
	private final NumberSetting vSpeed = num("Vertical Speed", 0.6, 0.1, 5.0, 0.1);
	private final BoolSetting resetFall = bool("Reset Fall Distance", true);
	private final BoolSetting stopOnDisable = bool("Stop Motion On Disable", true);

	public NoClip() {
		super("NoClip", "Move through blocks (Space/Shift = up/down).", Category.MOVEMENT);
		instance = this;
	}

	public static boolean passThrough() {
		return instance != null && instance.isEnabled();
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		// noPhysics itself is set by the movement hook (the game resets it at the start of every tick)
		if (resetFall.get()) p.fallDistance = 0;
		if (!fly.get()) {
			// without physics gravity would pull you down through the world, so hold your height
			p.setDeltaMovement(p.getDeltaMovement().x, 0, p.getDeltaMovement().z);
			return;
		}

		double s = speed.get();
		double[] d = Move.direction(p);
		double dx = d == null ? 0 : d[0] * s;
		double dz = d == null ? 0 : d[1] * s;
		double dy = 0;
		if (mc.options.keyJump.isDown()) dy += vSpeed.get();
		if (mc.options.keyShift.isDown()) dy -= vSpeed.get();
		p.setDeltaMovement(dx, dy, dz);
	}

	@Override
	protected void onDisable() {
		if (mc.player == null || mc.player.isSpectator()) return;
		if (stopOnDisable.get()) mc.player.setDeltaMovement(0, 0, 0);
	}
}
