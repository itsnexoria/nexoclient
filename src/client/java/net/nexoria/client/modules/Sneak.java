package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Move;
import net.nexoria.client.setting.BoolSetting;

public class Sneak extends Module {
	private final BoolSetting onlyMoving = bool("Only While Moving", false);
	private final BoolSetting onlyEdges = bool("Only At Edges", false);

	public Sneak() {
		super("Sneak", "Holds the sneak key for you.", Category.MOVEMENT);
	}

	@Override
	public boolean pausesInScreens() {
		return true;
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		boolean on = true;
		if (onlyMoving.get() && !Move.moving()) on = false;
		if (on && onlyEdges.get()) {
			// sneak only right at a ledge, so you walk normally everywhere else
			Vec3 v = p.getDeltaMovement();
			on = p.onGround() && (SafeWalk.airBelow(p.getX() + v.x * 3.0, p.getY(), p.getZ(), 1) || SafeWalk.airBelow(p.getX(), p.getY(), p.getZ() + v.z * 3.0, 1));
		}
		press(mc.options.keyShift, on);
	}

	@Override
	protected void onDisable() {
		press(mc.options.keyShift, false);
	}
}
