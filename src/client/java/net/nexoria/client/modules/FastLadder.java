package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Move;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class FastLadder extends Module {
	private final NumberSetting speed = num("Speed", 0.3, 0.1, 2.0, 0.05);
	private final BoolSetting followLook = bool("Follow Look Direction", false);
	private final NumberSetting downSpeed = num("Down Speed", 0.3, 0.05, 2.0, 0.05);

	public FastLadder() {
		super("FastLadder", "Climb ladders and vines faster.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (!p.onClimbable() || p.isShiftKeyDown()) return;
		Vec3 v = p.getDeltaMovement();
		// optionally climb down when you look down, instead of always going up
		if (followLook.get() && p.getXRot() > 35f && Move.moving()) {
			p.setDeltaMovement(v.x, -downSpeed.get(), v.z);
		} else if (p.horizontalCollision) {
			p.setDeltaMovement(v.x, speed.get(), v.z);
		}
	}
}
