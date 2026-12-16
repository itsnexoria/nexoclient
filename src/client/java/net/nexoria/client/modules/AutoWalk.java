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
	public void onTick() {
		LocalPlayer p = mc.player;
		if (stopHurt.get() && p.hurtTime > 0) {
			setEnabled(false);
			return;
		}
		releaseAll();
		key().setDown(true);
		if (sprint.get() && direction.is("Forward")) mc.options.keySprint.setDown(true);
		if (autoJump.get() && p.horizontalCollision && p.onGround()) p.setDeltaMovement(p.getDeltaMovement().x, 0.42, p.getDeltaMovement().z);
	}

	private void releaseAll() {
		mc.options.keyUp.setDown(false);
		mc.options.keyDown.setDown(false);
		mc.options.keyLeft.setDown(false);
		mc.options.keyRight.setDown(false);
	}

	@Override
	protected void onDisable() {
		releaseAll();
		mc.options.keySprint.setDown(false);
	}
}
