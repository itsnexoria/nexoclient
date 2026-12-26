package net.nexoria.client.modules;

import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Re-jumps the instant you land while sprinting, chaining the vanilla sprint-jump speed bonus every tick. */
public class BunnyHop extends Module {
	private final NumberSetting boost = num("Boost", 1.08, 1.0, 1.3, 0.01);
	private final BoolSetting autoSprint = bool("Force Sprint", true);

	public BunnyHop() {
		super("BunnyHop", "Chains sprint-jumps automatically for a steady speed boost.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		var p = mc.player;
		boolean moving = mc.options.keyUp.isDown() || mc.options.keyDown.isDown() || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown();
		if (!moving || p.isInWater() || p.isInLava() || p.isShiftKeyDown()) return;
		if (autoSprint.get() && !p.isSprinting() && p.getFoodData().getFoodLevel() > 6) p.setSprinting(true);
		if (!p.onGround() || !p.isSprinting()) return;
		Vec3 v = p.getDeltaMovement();
		// the actual jump height stays vanilla (0.42) - only the horizontal carry-over is nudged, which is
		// what keeps this from reading as a flight/speed hack rather than a slightly-too-consistent bhop
		p.setDeltaMovement(v.x * boost.get(), 0.42, v.z * boost.get());
	}
}
