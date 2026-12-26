package net.nexoria.client.modules;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

public class InvMove extends Module {
	private final BoolSetting jump = bool("Jump", true);
	private final BoolSetting sprint = bool("Sprint", true);
	private final BoolSetting sneak = bool("Sneak", false);
	private final BoolSetting arrowLook = bool("Arrow Keys Look", false);
	private final NumberSetting lookSpeed = num("Look Speed", 4, 1, 15, 1);
	private boolean applied;

	public InvMove() {
		super("InvMove", "Walk, jump and sprint while an inventory/chest screen is open.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		Screen s = mc.screen;
		// screens with a text box would otherwise move you while you type
		boolean typing = s instanceof CreativeModeInventoryScreen || s instanceof AnvilScreen;
		if (s instanceof AbstractContainerScreen<?> && !typing) {
			long handle = mc.getWindow().handle();
			sync(handle, mc.options.keyUp);
			sync(handle, mc.options.keyDown);
			sync(handle, mc.options.keyLeft);
			sync(handle, mc.options.keyRight);
			if (jump.get()) sync(handle, mc.options.keyJump);
			if (sprint.get()) sync(handle, mc.options.keySprint);
			if (sneak.get()) sync(handle, mc.options.keyShift);
			if (arrowLook.get()) {
				float step = lookSpeed.getFloat();
				LocalPlayer p = mc.player;
				if (GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT) == GLFW.GLFW_PRESS) p.setYRot(p.getYRot() - step);
				if (GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT) == GLFW.GLFW_PRESS) p.setYRot(p.getYRot() + step);
				if (GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_UP) == GLFW.GLFW_PRESS) p.setXRot(Math.max(-90f, p.getXRot() - step));
				if (GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_DOWN) == GLFW.GLFW_PRESS) p.setXRot(Math.min(90f, p.getXRot() + step));
			}
			applied = true;
		} else if (applied) {
			applied = false;
			// screen closed: put the keys back to what the keyboard is really doing, or one could stay stuck
			long handle = mc.getWindow().handle();
			sync(handle, mc.options.keyUp);
			sync(handle, mc.options.keyDown);
			sync(handle, mc.options.keyLeft);
			sync(handle, mc.options.keyRight);
			sync(handle, mc.options.keyJump);
			sync(handle, mc.options.keySprint);
			sync(handle, mc.options.keyShift);
		}
	}

	private static void sync(long handle, KeyMapping mapping) {
		int key = KeyBindingHelper.getBoundKeyOf(mapping).getValue();
		if (key < 0) return;
		mapping.setDown(GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS);
	}
}
