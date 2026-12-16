package net.nexoria.client.modules;

import net.nexoria.client.setting.NumberSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;

public class AirJump extends Module {
	private final NumberSetting maxJumps = num("Max Jumps (0 = unlimited)", 0, 0, 20, 1);
	private final NumberSetting height = num("Jump Height", 0.42, 0.2, 1.2, 0.02);
	private final NumberSetting cooldown = num("Cooldown (ticks)", 0, 0, 20, 1);
	private final BoolSetting resetFall = bool("Reset Fall Distance", false);
	private boolean jumpWas;
	private int used;
	private int wait;

	public AirJump() {
		super("AirJump", "Jump again while in the air.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.onGround()) used = 0;
		if (wait > 0) wait--;
		boolean down = mc.options.keyJump.isDown();
		if (down && !jumpWas && wait == 0 && !p.onGround() && !p.isInWater() && !p.isInLava() && !p.onClimbable() && !p.getAbilities().flying
			&& (maxJumps.getInt() == 0 || used < maxJumps.getInt())) {
			Vec3 v = p.getDeltaMovement();
			p.setDeltaMovement(v.x, height.get(), v.z);
			if (resetFall.get()) p.fallDistance = 0;
			used++;
			wait = cooldown.getInt();
		}
		jumpWas = down;
	}
}
