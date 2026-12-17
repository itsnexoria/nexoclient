package net.nexoria.client.modules;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class Step extends Module {
	private static final double VANILLA = 0.6;
	private final ModeSetting mode = mode("Mode", "Attribute", "Attribute", "Jump");
	private final NumberSetting height = num("Height", 1.0, 1.0, 2.5, 0.5);
	private final BoolSetting sneakDisables = bool("Sneak Disables", true);
	private final BoolSetting pauseLiquids = bool("Pause In Liquids", true);

	public Step() {
		super("Step", "Walk up blocks. Attribute = real step height (may rubber-band), Jump = auto-jump.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		AttributeInstance a = mc.player.getAttribute(Attributes.STEP_HEIGHT);
		if (pauseLiquids.get() && (mc.player.isInWater() || mc.player.isInLava())) {
			if (a != null && a.getBaseValue() != VANILLA) a.setBaseValue(VANILLA);
			return;
		}
		if (sneakDisables.get() && mc.player.isShiftKeyDown()) {
			// stepping up while sneaking would walk you off ledges you meant to stop at
			if (a != null && a.getBaseValue() != VANILLA) a.setBaseValue(VANILLA);
			return;
		}
		if (mode.is("Jump")) {
			if (a != null && a.getBaseValue() != VANILLA) a.setBaseValue(VANILLA);
			if (mc.player.horizontalCollision && mc.player.onGround() && !mc.player.isShiftKeyDown()) {
				Vec3 v = mc.player.getDeltaMovement();
				mc.player.setDeltaMovement(v.x, 0.42, v.z);
			}
			return;
		}
		if (a != null && a.getBaseValue() != height.get()) a.setBaseValue(height.get());
	}

	@Override
	protected void onDisable() {
		if (mc.player == null) return;
		AttributeInstance a = mc.player.getAttribute(Attributes.STEP_HEIGHT);
		if (a != null) a.setBaseValue(VANILLA);
	}
}
