package net.nexoria.client.modules;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

public class Fullbright extends Module {
	public Fullbright() {
		super("Fullbright", "See in the dark (client-side night vision).", Category.RENDER);
	}

	@Override
	public void onTick() {
		MobEffectInstance cur = mc.player.getEffect(MobEffects.NIGHT_VISION);
		if (cur == null || cur.getDuration() < 400) {
			mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 100000, 0, false, false));
		}
	}

	@Override
	protected void onDisable() {
		if (mc.player != null) mc.player.removeEffect(MobEffects.NIGHT_VISION);
	}
}
