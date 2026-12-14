package net.nexoria.client.modules;

import net.minecraft.world.InteractionHand;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class AntiAFK extends Module {
	private final NumberSetting interval = num("Interval (sec)", 30, 5, 120, 5);
	private int ticks;
	private int dir = 1;

	public AntiAFK() {
		super("AntiAFK", "Swings and turns slightly so you don't get kicked for being idle.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		ticks++;
		if (ticks < interval.getInt() * 20) return;
		ticks = 0;
		dir = -dir;
		mc.player.setYRot(mc.player.getYRot() + 8f * dir);
		mc.player.swing(InteractionHand.MAIN_HAND);
	}
}
