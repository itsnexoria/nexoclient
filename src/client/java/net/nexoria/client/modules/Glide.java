package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class Glide extends Module {
	private final NumberSetting fall = num("Fall Speed", 0.05, 0.01, 0.2, 0.01);

	public Glide() {
		super("Glide", "Fall slowly instead of dropping.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.isInWater() || p.isInLava()) return;
		Vec3 v = p.getDeltaMovement();
		if (v.y < -fall.get()) p.setDeltaMovement(v.x, -fall.get(), v.z);
	}
}
