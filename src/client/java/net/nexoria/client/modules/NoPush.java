package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;

public class NoPush extends Module {
	public static NoPush INSTANCE;

	private final BoolSetting entities = bool("Entities", true);
	private final BoolSetting fluids = bool("Water/Lava Currents", false);

	public NoPush() {
		super("NoPush", "Other players and mobs (and optionally water currents) can't push you around.", Category.MOVEMENT);
		INSTANCE = this;
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.entities.get();
	}

	public static boolean fluids() {
		return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.fluids.get();
	}
}
