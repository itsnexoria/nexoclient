package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

public class AutoRespawn extends Module {
	public AutoRespawn() {
		super("AutoRespawn", "Respawns instantly when you die.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		if (mc.player.isDeadOrDying()) {
			mc.player.respawn();
		}
	}
}
