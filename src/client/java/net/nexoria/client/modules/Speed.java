package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class Speed extends Module {
	private final ModeSetting mode = mode("Mode", "Strafe", "Strafe", "Bhop", "LowHop");
	private final NumberSetting multiplier = num("Multiplier", 1.6, 1.0, 4.0, 0.1);
	private final NumberSetting hopHeight = num("Hop Height", 0.42, 0.2, 0.6, 0.02);
	private final BoolSetting groundOnly = bool("Ground Only", false);
	private final BoolSetting inLiquids = bool("Work In Liquids", false);
	private final BoolSetting sneakStops = bool("Sneak Disables", true);

	private final BoolSetting instantStop = bool("Instant Stop", false);

	public Speed() {
		super("Speed", "Move faster. Bhop/LowHop also hop constantly while moving.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (groundOnly.get() && !p.onGround()) return;
		if (!inLiquids.get() && (p.isInWater() || p.isInLava())) return;
		if (sneakStops.get() && p.isShiftKeyDown()) return;
		double fwd = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
		double str = (mc.options.keyRight.isDown() ? 1 : 0) - (mc.options.keyLeft.isDown() ? 1 : 0);
		if (fwd == 0 && str == 0) {
			// no sliding after letting go
			if (instantStop.get() && p.onGround()) p.setDeltaMovement(0, p.getDeltaMovement().y, 0);
			return;
		}

		double yaw = Math.toRadians(p.getYRot());
		double dx = fwd * -Math.sin(yaw) + str * -Math.cos(yaw);
		double dz = fwd * Math.cos(yaw) + str * -Math.sin(yaw);
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len == 0) return;

		double base = 0.2873 * multiplier.get(); // vanilla sprint speed is ~0.2873 blocks/tick
		Vec3 cur = p.getDeltaMovement();
		double y = cur.y;
		boolean canHop = p.onGround() && !p.isShiftKeyDown() && !p.isInWater() && !p.isInLava();
		if (canHop && mode.is("Bhop")) y = hopHeight.get();
		else if (canHop && mode.is("LowHop")) y = 0.25;
		p.setDeltaMovement(dx / len * base, y, dz / len * base);
	}
}
