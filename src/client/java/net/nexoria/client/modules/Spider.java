package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class Spider extends Module {
	private final NumberSetting speed = num("Speed", 0.3, 0.1, 1.0, 0.05);

	public Spider() {
		super("Spider", "Climb walls by walking into them.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.horizontalCollision) {
			Vec3 v = p.getDeltaMovement();
			p.setDeltaMovement(v.x, speed.get(), v.z);
		}
	}
}
