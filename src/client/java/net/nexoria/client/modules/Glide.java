package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class Glide extends Module {
	private final NumberSetting fall = num("Fall Speed", 0.05, 0.0, 0.5, 0.01);
	private final NumberSetting boost = num("Horizontal Boost", 1.0, 1.0, 2.0, 0.05);
	private final NumberSetting minFall = num("Min Fall Distance", 0.0, 0.0, 10.0, 0.5);
	private final BoolSetting needJump = bool("Only While Holding Jump", false);
	private final BoolSetting sneakStops = bool("Sneak Stops", true);

	public Glide() {
		super("Glide", "Fall slowly instead of dropping.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.isInWater() || p.isInLava() || p.onGround() || p.isFallFlying()) return;
		if (sneakStops.get() && p.isShiftKeyDown()) return;
		if (needJump.get() && !mc.options.keyJump.isDown()) return;
		if (p.fallDistance < minFall.get()) return;
		Vec3 v = p.getDeltaMovement();
		if (v.y < -fall.get()) p.setDeltaMovement(v.x * boost.get(), -fall.get(), v.z * boost.get());
	}
}
