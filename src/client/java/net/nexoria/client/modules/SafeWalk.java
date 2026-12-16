package net.nexoria.client.modules;

import net.nexoria.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;

public class SafeWalk extends Module {
	public static SafeWalk INSTANCE;

	private final NumberSetting lookAhead = num("Edge Distance", 3.0, 1.0, 6.0, 0.5);
	private final NumberSetting maxDrop = num("Allowed Drop (blocks)", 1, 1, 8, 1);
	private final BoolSetting sneakOverrides = bool("Sneak Overrides", true);

	public SafeWalk() {
		super("SafeWalk", "You can't walk off the edge of blocks (hold Shift to override).", Category.MOVEMENT);
		INSTANCE = this;
	}

	@Override
	public void onTick() {
		stopAtEdge(mc.player);
	}

	/** Zeroes horizontal movement that would take you off a ledge. Also used by Scaffold. */
	public static void stopAtEdge(LocalPlayer p) {
		SafeWalk s = INSTANCE;
		boolean overridable = s == null || s.sneakOverrides.get();
		if (!p.onGround() || (overridable && p.isShiftKeyDown())) return;
		double lookAhead = s == null ? 3.0 : s.lookAhead.get();
		int drop = s == null ? 1 : s.maxDrop.getInt();
		Vec3 v = p.getDeltaMovement();
		double x = v.x;
		double z = v.z;
		if (airBelow(p.getX() + v.x * lookAhead, p.getY(), p.getZ(), drop)) x = 0;
		if (airBelow(p.getX(), p.getY(), p.getZ() + v.z * lookAhead, drop)) z = 0;
		if (x != v.x || z != v.z) p.setDeltaMovement(x, v.y, z);
	}

	/** True when the column under this spot is empty for {@code drop} blocks, i.e. stepping there means a real fall. */
	public static boolean airBelow(double x, double y, double z, int drop) {
		var level = Minecraft.getInstance().level;
		for (int i = 1; i <= drop; i++) {
			if (!level.getBlockState(BlockPos.containing(x, y - i, z)).isAir()) return false;
		}
		return true;
	}
}
