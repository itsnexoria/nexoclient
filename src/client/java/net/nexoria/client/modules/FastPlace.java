package net.nexoria.client.modules;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.mixin.MinecraftAccessor;

public class FastPlace extends Module {
	public FastPlace() {
		super("FastPlace", "No delay between placing/using items.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		((MinecraftAccessor) mc).nexo$setRightClickDelay(0);
	}
}
