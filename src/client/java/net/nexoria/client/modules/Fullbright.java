package net.nexoria.client.modules;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;

public class Fullbright extends Module {
	private final BoolSetting removeDarkness = bool("Remove Darkness Effect", true);
	private final BoolSetting removeBlind = bool("Remove Blindness", false);
	private final BoolSetting removeNausea = bool("Remove Nausea", false);

	public Fullbright() {
		super("Fullbright", "See in the dark (client-side night vision).", Category.RENDER);
	}

	@Override
	public void onTick() {
		MobEffectInstance cur = mc.player.getEffect(MobEffects.NIGHT_VISION);
		if (cur == null || cur.getDuration() < 400) {
			mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 100000, 0, false, false));
		}
		if (removeDarkness.get()) mc.player.removeEffect(MobEffects.DARKNESS);
		if (removeBlind.get()) mc.player.removeEffect(MobEffects.BLINDNESS);
		if (removeNausea.get()) mc.player.removeEffect(MobEffects.NAUSEA);
	}

	@Override
	protected void onDisable() {
		if (mc.player == null) return;
		// only remove our own long effect, never a real night vision potion
		MobEffectInstance cur = mc.player.getEffect(MobEffects.NIGHT_VISION);
		if (cur != null && cur.getDuration() > 50000) mc.player.removeEffect(MobEffects.NIGHT_VISION);
	}
}
