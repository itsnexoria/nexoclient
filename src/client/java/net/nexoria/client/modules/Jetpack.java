package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class Jetpack extends Module {
	private final NumberSetting power = num("Power", 0.4, 0.1, 4.0, 0.05);
	private final NumberSetting horizontal = num("Horizontal Boost", 1.0, 1.0, 3.0, 0.1);
	private final NumberSetting fuel = num("Fuel (ticks, 0 = unlimited)", 0, 0, 400, 5);
	private int left;

	public Jetpack() {
		super("Jetpack", "Hold Space to keep flying upward.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.onGround()) left = fuel.getInt(); // refuel when you land
		if (!mc.options.keyJump.isDown() || p.isInWater() || p.isInLava()) return;
		if (fuel.getInt() > 0) {
			if (left <= 0) return;
			left--;
		}
		Vec3 v = p.getDeltaMovement();
		p.setDeltaMovement(v.x * horizontal.get(), power.get(), v.z * horizontal.get());
	}

	@Override
	protected void onEnable() {
		left = fuel.getInt();
	}
}
