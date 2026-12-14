package net.nexoria.client.modules;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class Reach extends Module {
	private final NumberSetting entity = num("Entity", 3.5, 3.0, 4.0, 0.1);
	private final NumberSetting block = num("Block", 5.0, 4.5, 5.5, 0.1);

	public Reach() {
		super("Reach", "Hit and interact from further away (vanilla servers cap near 4 / 5.5).", Category.COMBAT);
	}

	@Override
	public void onTick() {
		set(Attributes.ENTITY_INTERACTION_RANGE, entity.get());
		set(Attributes.BLOCK_INTERACTION_RANGE, block.get());
	}

	@Override
	protected void onDisable() {
		if (mc.player == null) return;
		set(Attributes.ENTITY_INTERACTION_RANGE, 3.0);
		set(Attributes.BLOCK_INTERACTION_RANGE, 4.5);
	}

	private void set(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr, double v) {
		AttributeInstance a = mc.player.getAttribute(attr);
		if (a != null && a.getBaseValue() != v) a.setBaseValue(v);
	}
}
