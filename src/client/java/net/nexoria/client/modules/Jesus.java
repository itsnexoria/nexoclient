package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

public class Jesus extends Module {
	public Jesus() {
		super("Jesus", "Float on water and lava. Hold Shift to sink.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.isShiftKeyDown()) return;
		if (p.isInWater() || p.isInLava()) {
			Vec3 v = p.getDeltaMovement();
			p.setDeltaMovement(v.x, 0.12, v.z);
		}
	}
}
