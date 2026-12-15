package net.nexoria.client.modules;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

/** Keep walking while the inventory or a chest is open. */
public class InvMove extends Module {
	private boolean applied;

	public InvMove() {
		super("InvMove", "Walk, jump and sprint while an inventory/chest screen is open.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		if (mc.screen instanceof AbstractContainerScreen<?>) {
			long handle = mc.getWindow().handle();
			sync(handle, mc.options.keyUp);
			sync(handle, mc.options.keyDown);
			sync(handle, mc.options.keyLeft);
			sync(handle, mc.options.keyRight);
			sync(handle, mc.options.keyJump);
			sync(handle, mc.options.keySprint);
			applied = true;
		} else if (applied) {
			applied = false; // screen closed: real keyboard state takes over again
		}
	}

	private static void sync(long handle, KeyMapping mapping) {
		int key = KeyBindingHelper.getBoundKeyOf(mapping).getValue();
		if (key < 0) return;
		mapping.setDown(GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS);
	}
}
