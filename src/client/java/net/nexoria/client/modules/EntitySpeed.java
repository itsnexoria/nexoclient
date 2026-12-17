package net.nexoria.client.modules;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Move;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/** Makes whatever you're riding (boat, horse, minecart, pig...) go faster. */
public class EntitySpeed extends Module {
	private final ModeSetting mode = mode("Mode", "Set", "Set", "Boost");
	private final NumberSetting speed = num("Speed", 1.2, 0.2, 6.0, 0.1);
	private final NumberSetting boost = num("Boost Factor", 1.5, 1.0, 5.0, 0.1);
	private final BoolSetting keepY = bool("Keep Vertical Motion", true);
	private final BoolSetting onlyForward = bool("Only When Pressing Forward", false);

	public EntitySpeed() {
		super("EntitySpeed", "Speeds up the vehicle or mount you're riding.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		Entity v = mc.player.getVehicle();
		if (v == null) return;
		if (onlyForward.get() && !mc.options.keyUp.isDown()) return;
		double[] d = Move.direction(mc.player);
		if (d == null) return;
		Vec3 cur = v.getDeltaMovement();
		double y = keepY.get() ? cur.y : 0;
		if (mode.is("Boost")) {
			double hs = Math.sqrt(cur.x * cur.x + cur.z * cur.z);
			double target = Math.max(0.1, hs) * boost.get();
			v.setDeltaMovement(d[0] * target, y, d[1] * target);
		} else {
			v.setDeltaMovement(d[0] * speed.get(), y, d[1] * speed.get());
		}
	}
}
