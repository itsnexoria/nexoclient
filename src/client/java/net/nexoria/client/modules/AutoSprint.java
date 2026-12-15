package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;

public class AutoSprint extends Module {
	private final BoolSetting omni = bool("All Directions", false);
	private final BoolSetting pauseUsing = bool("Pause When Using Item", true);
	private final BoolSetting pauseSneak = bool("Pause When Sneaking", true);

	public AutoSprint() {
		super("AutoSprint", "Always sprint while moving forward.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		boolean moving = mc.options.keyUp.isDown()
			|| (omni.get() && (mc.options.keyDown.isDown() || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown()));
		if (!moving || p.horizontalCollision) return;
		if (pauseSneak.get() && p.isShiftKeyDown()) return;
		if (pauseUsing.get() && p.isUsingItem()) return;
		p.setSprinting(true);
	}
}
