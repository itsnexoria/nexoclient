package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;

public class NoRender extends Module {
	public static NoRender INSTANCE;

	private final BoolSetting hurtCam = bool("Hurt Cam", true);
	private final BoolSetting vignette = bool("Vignette", true);

	public NoRender() {
		super("NoRender", "Removes annoying visual effects.", Category.RENDER);
		INSTANCE = this;
	}

	public static boolean hurtCam() {
		return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.hurtCam.get();
	}

	public static boolean vignette() {
		return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.vignette.get();
	}
}
