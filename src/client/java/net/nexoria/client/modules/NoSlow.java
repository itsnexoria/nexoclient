package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

public class NoSlow extends Module {
	public static NoSlow INSTANCE;

	public NoSlow() {
		super("NoSlow", "No slowdown while eating, blocking or drawing a bow.", Category.MOVEMENT);
		INSTANCE = this;
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}
}
