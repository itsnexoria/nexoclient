package net.nexoria.client.modules;

import net.nexoria.client.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;

public class Parkour extends Module {
	private final NumberSetting lookAhead = num("Edge Distance", 3.0, 1.0, 6.0, 0.5);
	private final NumberSetting minSpeed = num("Min Speed", 0.02, 0.0, 0.3, 0.01);
	private final BoolSetting onlySprint = bool("Only While Sprinting", false);
	private final BoolSetting skipStepDown = bool("Skip Small Drops", true);
	private final NumberSetting jumpHeight = num("Jump Height", 0.42, 0.2, 0.8, 0.02);
	private final BoolSetting sneakDisables = bool("Sneak Disables", true);

	public Parkour() {
		super("Parkour", "Automatically jumps when you reach the edge of a block.", Category.MOVEMENT);
	}

	@Override
	public boolean pausesInScreens() {
		return true;
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (!p.onGround() || (sneakDisables.get() && p.isShiftKeyDown())) return;
		if (onlySprint.get() && !p.isSprinting()) return;
		Vec3 v = p.getDeltaMovement();
		if (v.x * v.x + v.z * v.z < minSpeed.get() * minSpeed.get()) return; // not really moving

		BlockPos ahead = BlockPos.containing(p.getX() + v.x * lookAhead.get(), p.getY() - 1.0, p.getZ() + v.z * lookAhead.get());
		if (!mc.level.getBlockState(ahead).isAir()) return;
		// a one-block step down isn't a gap: only jump if the next block down is empty as well
		if (skipStepDown.get() && !mc.level.getBlockState(ahead.below()).isAir()) return;
		p.setDeltaMovement(v.x, jumpHeight.get(), v.z);
	}
}
