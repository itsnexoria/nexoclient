package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Raises your shield (offhand) automatically while an enemy player is close. */
public class AutoBlock extends Module {
	private final NumberSetting range = num("Range", 5, 2, 12, 0.5);
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Hostile Mobs", false);
	private final BoolSetting projectiles = bool("Projectiles", false);
	private final BoolSetting facingOnly = bool("Only If They Face You", false);
	private final BoolSetting stopWhenAttacking = bool("Release When Attacking", true);
	private boolean blocking;

	public AutoBlock() {
		super("AutoBlock", "Holds up your offhand shield when an enemy player is nearby.", Category.COMBAT);
	}

	@Override
	public boolean pausesInScreens() {
		return true;
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		boolean shield = p.getOffhandItem().is(Items.SHIELD);
		boolean enemy = false;
		if (shield && mc.screen == null && !(stopWhenAttacking.get() && mc.options.keyAttack.isDown())) {
			double r = range.get();
			for (Entity o : mc.level.getEntities((Entity) null, p.getBoundingBox().inflate(r), e -> relevant(e, p))) {
				if (o.distanceToSqr(p) > r * r) continue;
				if (facingOnly.get() && o instanceof LivingEntity && !facesYou(o, p)) continue;
				enemy = true;
				break;
			}
		}
		if (enemy) {
			press(mc.options.keyUse, true);
			blocking = true;
		} else if (blocking) {
			press(mc.options.keyUse, false);
			blocking = false;
		}
	}

	private boolean relevant(Entity e, LocalPlayer me) {
		if (e == me || !e.isAlive() || Friends.is(e)) return false;
		if (e instanceof Player pl) return players.get() && !pl.isSpectator();
		if (e instanceof Enemy) return mobs.get();
		return e instanceof Projectile && projectiles.get();
	}

	private static boolean facesYou(Entity e, LocalPlayer me) {
		Vec3 to = me.getEyePosition().subtract(e.getEyePosition());
		double len = to.length();
		if (len < 1.0E-4) return true;
		return e.getLookAngle().dot(to) / len > 0.7; // within about 45 degrees
	}

	@Override
	protected void onDisable() {
		if (blocking) press(mc.options.keyUse, false);
		blocking = false;
	}
}
