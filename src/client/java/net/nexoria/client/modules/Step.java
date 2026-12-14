package net.nexoria.client.modules;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class Step extends Module {
	private static final double VANILLA = 0.6;
	private final NumberSetting height = num("Height", 1.0, 1.0, 2.5, 0.5);

	public Step() {
		super("Step", "Walk up blocks without jumping. May rubber-band without server support.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		AttributeInstance a = mc.player.getAttribute(Attributes.STEP_HEIGHT);
		if (a != null && a.getBaseValue() != height.get()) {
			a.setBaseValue(height.get());
		}
	}

	@Override
	protected void onDisable() {
		if (mc.player == null) return;
		AttributeInstance a = mc.player.getAttribute(Attributes.STEP_HEIGHT);
		if (a != null) a.setBaseValue(VANILLA);
	}
}
