package net.nexoria.client.modules;

import net.nexoria.client.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.ModeSetting;

public class AntiVoid extends Module {
	private final ModeSetting mode = mode("Mode", "Bounce", "Bounce", "Return");
	private final NumberSetting trigger = num("Trigger Height (blocks)", 4, 1, 30, 1);
	private final NumberSetting bounce = num("Bounce Strength", 0.9, 0.3, 3.0, 0.1);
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
		if (p.getY() < minY + trigger.getInt() && v.y < 0 && !p.getAbilities().flying) {
			if (mode.is("Return") && lastSafe != null) {
				p.setPos(lastSafe.x, lastSafe.y, lastSafe.z);
				p.setDeltaMovement(0, 0, 0);
			} else {
				p.setDeltaMovement(v.x, bounce.get(), v.z);
			}
			p.fallDistance = 0;
		}
	}

	@Override
	protected void onDisable() {
		lastSafe = null;
	}

	@Override
	public void onWorldLeave() {
		lastSafe = null;
	}
}
