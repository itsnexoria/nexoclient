package net.nexoria.client.modules;

import java.util.List;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Rotations;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class KillAura extends Module {
	private final NumberSetting range = num("Range", 3.5, 1.0, 4.0, 0.1); // vanilla servers cap around 4
	private final ModeSetting priority = mode("Priority", "Distance", "Distance", "Health");
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);
	private final BoolSetting animals = bool("Animals", false);
	private final BoolSetting rotate = bool("Rotate", true);
	private final BoolSetting walls = bool("Through Walls", true);
	private final BoolSetting cooldown = bool("Wait Cooldown", true);

	public KillAura() {
		super("KillAura", "Auto-attacks targets in range.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.isSpectator() || !p.isAlive() || mc.gameMode == null) return;

		Vec3 eye = p.getEyePosition();
		double r = range.get();
		AABB search = p.getBoundingBox().inflate(r + 1.0);
		List<Entity> list = mc.level.getEntities((Entity) null, search, e -> valid(e));

		Entity best = null;
		double bestScore = Double.MAX_VALUE;
		for (Entity e : list) {
			double d = e.getBoundingBox().distanceToSqr(eye);
			if (d > r * r) continue;
			if (!walls.get() && !p.hasLineOfSight(e)) continue;
			double score = priority.is("Health") ? ((LivingEntity) e).getHealth() : d;
			if (score < bestScore) {
				bestScore = score;
				best = e;
			}
		}
		if (best == null) return;

		if (rotate.get()) Rotations.face(p, best.getBoundingBox().getCenter());
		if (cooldown.get() && p.getAttackStrengthScale(0.5f) < 1.0f) return;

		Criticals.tryCrit(p);
		mc.gameMode.attack(p, best);
		p.swing(InteractionHand.MAIN_HAND);
	}

	private boolean valid(Entity e) {
		if (e == mc.player || !e.isAlive() || !(e instanceof LivingEntity) || Friends.is(e)) return false;
		if (e instanceof Player pl) return players.get() && !pl.isSpectator();
		if (e instanceof Animal) return animals.get();
		return mobs.get();
	}
}
