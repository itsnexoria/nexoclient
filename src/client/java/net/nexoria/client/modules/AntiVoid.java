package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.ModeSetting;

public class AntiVoid extends Module {
	private final ModeSetting mode = mode("Mode", "Bounce", "Bounce", "Return");
	private Vec3 lastSafe;

	public AntiVoid() {
		super("AntiVoid", "Saves you from falling into the void.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.onGround() && !p.isInWater() && !p.isInLava()) lastSafe = p.position();

		int minY = mc.level.dimensionType().minY();
		Vec3 v = p.getDeltaMovement();
		if (p.getY() < minY + 4 && v.y < 0 && !p.getAbilities().flying) {
			if (mode.is("Return") && lastSafe != null) {
				p.setPos(lastSafe.x, lastSafe.y, lastSafe.z);
				p.setDeltaMovement(0, 0, 0);
			} else {
				p.setDeltaMovement(v.x, 0.9, v.z);
			}
		}
	}

	@Override
	protected void onDisable() {
		lastSafe = null;
	}
}
