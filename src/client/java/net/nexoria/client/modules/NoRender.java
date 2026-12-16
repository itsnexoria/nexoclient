package net.nexoria.client.modules;

import net.minecraft.world.effect.MobEffects;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;

public class NoRender extends Module {
	public static NoRender INSTANCE;

	private final BoolSetting hurtCam = bool("Hurt Cam", true);
	private final BoolSetting vignette = bool("Vignette", true);
	private final BoolSetting nausea = bool("Nausea", false);
	private final BoolSetting blindness = bool("Blindness", false);
	private final BoolSetting darkness = bool("Darkness", false);

	public NoRender() {
		super("NoRender", "Removes annoying visual effects.", Category.RENDER);
		INSTANCE = this;
	}

	@Override
	public void onTick() {
		if (nausea.get()) mc.player.removeEffect(MobEffects.NAUSEA);
		if (blindness.get()) mc.player.removeEffect(MobEffects.BLINDNESS);
		if (darkness.get()) mc.player.removeEffect(MobEffects.DARKNESS);
	}

	public static boolean hurtCam() {
		return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.hurtCam.get();
	}

	public static boolean vignette() {
		return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.vignette.get();
	}
}
