package net.nexoria.client.modules;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;

public class AutoWalk extends Module {
	private final ModeSetting direction = mode("Direction", "Forward", "Forward", "Backward", "Left", "Right");
	private final BoolSetting sprint = bool("Sprint", false);
	private final BoolSetting autoJump = bool("Jump When Blocked", false);
	private final BoolSetting stopHurt = bool("Stop When Hurt", false);

	public AutoWalk() {
		super("AutoWalk", "Holds a movement key for you.", Category.MOVEMENT);
	}

	private KeyMapping key() {
		if (direction.is("Backward")) return mc.options.keyDown;
		if (direction.is("Left")) return mc.options.keyLeft;
		if (direction.is("Right")) return mc.options.keyRight;
		return mc.options.keyUp;
	}

	@Override
	public boolean pausesInScreens() {
		return true;
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (stopHurt.get() && p.hurtTime > 0) {
			setEnabled(false);
			return;
		}
		releaseAll();
		press(key(), true);
		if (sprint.get() && direction.is("Forward")) press(mc.options.keySprint, true);
		if (autoJump.get() && p.horizontalCollision && p.onGround()) p.setDeltaMovement(p.getDeltaMovement().x, 0.42, p.getDeltaMovement().z);
	}

	private void releaseAll() {
		press(mc.options.keyUp, false);
		press(mc.options.keyDown, false);
		press(mc.options.keyLeft, false);
		press(mc.options.keyRight, false);
	}

	@Override
	protected void onDisable() {
		releaseAll();
		press(mc.options.keySprint, false);
	}
}
