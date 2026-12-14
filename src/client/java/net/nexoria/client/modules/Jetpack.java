package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class Jetpack extends Module {
	private final NumberSetting power = num("Power", 0.4, 0.1, 1.5, 0.05);

	public Jetpack() {
		super("Jetpack", "Hold Space to keep flying upward.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.options.keyJump.isDown() && !p.isInWater() && !p.isInLava()) {
			Vec3 v = p.getDeltaMovement();
			p.setDeltaMovement(v.x, power.get(), v.z);
		}
	}
}
