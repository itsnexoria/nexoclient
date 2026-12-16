package net.nexoria.client.modules;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class HighJump extends Module {
	private static final double VANILLA = 0.42;
	private final NumberSetting multiplier = num("Multiplier", 1.8, 1.0, 10.0, 0.1);
	private final BoolSetting onlySprint = bool("Only While Sprinting", false);
	private final BoolSetting sneakDisables = bool("Sneak Disables", false);

	public HighJump() {
		super("HighJump", "Jump higher.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		AttributeInstance a = mc.player.getAttribute(Attributes.JUMP_STRENGTH);
		if (a == null) return;
		boolean off = (onlySprint.get() && !mc.player.isSprinting()) || (sneakDisables.get() && mc.player.isShiftKeyDown());
		double v = off ? VANILLA : VANILLA * multiplier.get();
		if (Math.abs(a.getBaseValue() - v) > 1.0E-4) a.setBaseValue(v);
	}

	@Override
	protected void onDisable() {
		if (mc.player == null) return;
		AttributeInstance a = mc.player.getAttribute(Attributes.JUMP_STRENGTH);
		if (a != null) a.setBaseValue(VANILLA);
	}
}
