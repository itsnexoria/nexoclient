package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Move;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class LongJump extends Module {
	private final NumberSetting boost = num("Boost", 1.2, 0.2, 5.0, 0.1);
	private final NumberSetting lift = num("Vertical", 0.5, 0.2, 1.5, 0.05);
	private final NumberSetting delay = num("Cooldown (ticks)", 12, 0, 40, 1);
	private final BoolSetting onlySprint = bool("Only While Sprinting", false);
	private int cooldown;

	public LongJump() {
		super("LongJump", "Jumps a lot further horizontally when you jump while moving.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (cooldown > 0) cooldown--;
		if (cooldown > 0 || !p.onGround() || !mc.options.keyJump.isDown()) return;
		if (onlySprint.get() && !p.isSprinting()) return;

		double[] d = Move.direction(p);
		if (d == null) return;
		p.setDeltaMovement(d[0] * boost.get(), lift.get(), d[1] * boost.get());
		cooldown = delay.getInt();
	}
}
