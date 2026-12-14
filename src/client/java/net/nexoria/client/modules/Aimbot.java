package net.nexoria.client.modules;

import java.util.List;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Rotations;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class Aimbot extends Module {
	private final NumberSetting range = num("Range", 6, 2, 20, 1);
	private final NumberSetting smooth = num("Smoothness", 0.35, 0.05, 1.0, 0.05);
	private final BoolSetting onlyAttacking = bool("Only When Attacking", false);
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);

	public Aimbot() {
		super("Aimbot", "Smoothly aims at the closest target.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.screen != null) return;
		if (onlyAttacking.get() && !mc.options.keyAttack.isDown()) return;

		Vec3 eye = p.getEyePosition();
		double r = range.get();
		List<Entity> list = mc.level.getEntities((Entity) null, p.getBoundingBox().inflate(r), e -> valid(e));

		Entity best = null;
		double bestDist = Double.MAX_VALUE;
		for (Entity e : list) {
			double d = e.getBoundingBox().distanceToSqr(eye);
			if (d <= r * r && d < bestDist) {
				bestDist = d;
				best = e;
			}
		}
		if (best == null) return;
		Rotations.smooth(p, best.getBoundingBox().getCenter(), smooth.getFloat());
	}

	private boolean valid(Entity e) {
		if (e == mc.player || !e.isAlive() || !(e instanceof LivingEntity) || Friends.is(e)) return false;
		if (e instanceof Player pl) return players.get() && !pl.isSpectator();
		return mobs.get();
	}
}
