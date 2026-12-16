package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class Jesus extends Module {
	private final ModeSetting mode = mode("Mode", "Float", "Float", "Dolphin");
	private final BoolSetting water = bool("Water", true);
	private final BoolSetting lava = bool("Lava", true);
	private final NumberSetting rise = num("Rise Speed", 0.12, 0.03, 0.5, 0.01);
	private final NumberSetting horizontal = num("Horizontal Speed", 1.0, 1.0, 3.0, 0.1);
	private final BoolSetting sneakSinks = bool("Sneak Sinks", true);
	private int bob;

	public Jesus() {
		super("Jesus", "Float on water and lava. Hold Shift to sink.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (sneakSinks.get() && p.isShiftKeyDown()) return;
		boolean inFluid = (water.get() && p.isInWater()) || (lava.get() && p.isInLava());
		if (!inFluid) return;

		Vec3 v = p.getDeltaMovement();
		double y;
		if (mode.is("Dolphin")) { // little hops across the surface instead of a flat float
			bob = (bob + 1) % 8;
			y = bob < 3 ? rise.get() * 2.0 : -0.02;
		} else {
			y = rise.get();
		}
		double h = horizontal.get();
		p.setDeltaMovement(v.x * h, y, v.z * h);
	}

	@Override
	protected void onDisable() {
		bob = 0;
	}
}
