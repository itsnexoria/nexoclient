package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

public class NoPush extends Module {
	public static NoPush INSTANCE;

	public NoPush() {
		super("NoPush", "Other players and mobs can't push you around.", Category.MOVEMENT);
		INSTANCE = this;
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}
}
