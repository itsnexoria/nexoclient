package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class FastLadder extends Module {
	private final NumberSetting speed = num("Speed", 0.3, 0.1, 0.8, 0.05);

	public FastLadder() {
		super("FastLadder", "Climb ladders and vines faster.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.onClimbable() && p.horizontalCollision && !p.isShiftKeyDown()) {
			Vec3 v = p.getDeltaMovement();
			p.setDeltaMovement(v.x, speed.get(), v.z);
		}
	}
}
