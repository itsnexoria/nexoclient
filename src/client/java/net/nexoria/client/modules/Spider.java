package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Move;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class Spider extends Module {
	private final NumberSetting speed = num("Speed", 0.3, 0.1, 2.0, 0.05);
	private final BoolSetting needJump = bool("Require Jump Key", false);
	private final BoolSetting sneakStops = bool("Sneak Holds On", true);
	private final BoolSetting onlyMoving = bool("Only While Pushing Into Wall", true);

	public Spider() {
		super("Spider", "Climb walls by walking into them.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (!p.horizontalCollision) return;
		if (onlyMoving.get() && !Move.moving()) return;
		if (needJump.get() && !mc.options.keyJump.isDown()) return;
		Vec3 v = p.getDeltaMovement();
		// sneaking against the wall holds you in place instead of climbing
		p.setDeltaMovement(v.x, sneakStops.get() && p.isShiftKeyDown() ? 0.0 : speed.get(), v.z);
	}
}
