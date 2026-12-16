package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class ReverseStep extends Module {
	private final NumberSetting height = num("Height", 2, 1, 10, 1);
	private final NumberSetting pull = num("Fall Speed", 1.0, 0.3, 5.0, 0.1);
	private final BoolSetting sneakDisables = bool("Sneak Disables", true);

	public ReverseStep() {
		super("ReverseStep", "Drop down ledges quickly (fast fall for short drops).", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (sneakDisables.get() && p.isShiftKeyDown()) return;
		Vec3 v = p.getDeltaMovement();
		if (p.onGround() || v.y > 0 || v.y < -pull.get() || p.isInWater() || p.isInLava() || p.isFallFlying() || p.onClimbable()) return;

		for (int d = 1; d <= height.getInt() + 1; d++) {
			BlockPos below = BlockPos.containing(p.getX(), p.getY() - d, p.getZ());
			if (!mc.level.getBlockState(below).isAir()) {
				p.setDeltaMovement(v.x, -pull.get(), v.z);
				return;
			}
		}
	}
}
