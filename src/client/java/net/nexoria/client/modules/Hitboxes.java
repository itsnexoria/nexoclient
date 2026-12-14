package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

/** Makes other players easier to hit/aim at on YOUR screen (the server still uses real hitboxes). */
public class Hitboxes extends Module {
	public static Hitboxes INSTANCE;

	private final NumberSetting expand = num("Expand", 0.25, 0.05, 1.0, 0.05);

	public Hitboxes() {
		super("Hitboxes", "Bigger target hitboxes for aiming. The server still checks the real hitbox.", Category.COMBAT);
		INSTANCE = this;
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}

	public float expand() {
		return expand.getFloat();
	}
}
