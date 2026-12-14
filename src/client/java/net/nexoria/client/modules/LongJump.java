package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class LongJump extends Module {
	private final NumberSetting boost = num("Boost", 1.2, 0.4, 3.0, 0.1);
	private int cooldown;

	public LongJump() {
		super("LongJump", "Jumps a lot further horizontally when you jump while moving.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (cooldown > 0) cooldown--;
		if (cooldown > 0 || !p.onGround() || !mc.options.keyJump.isDown()) return;

		double fwd = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
		double str = (mc.options.keyRight.isDown() ? 1 : 0) - (mc.options.keyLeft.isDown() ? 1 : 0);
		if (fwd == 0 && str == 0) return;

		double yaw = Math.toRadians(p.getYRot());
		double dx = fwd * -Math.sin(yaw) + str * -Math.cos(yaw);
		double dz = fwd * Math.cos(yaw) + str * -Math.sin(yaw);
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len == 0) return;

		p.setDeltaMovement(dx / len * boost.get(), 0.5, dz / len * boost.get());
		cooldown = 12;
	}
}
