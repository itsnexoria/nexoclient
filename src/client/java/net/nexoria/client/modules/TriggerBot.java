package net.nexoria.client.modules;

import net.nexoria.client.core.AntiBot;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class TriggerBot extends Module {
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", true);
	private final BoolSetting hostileOnly = bool("Hostile Mobs Only", false);
	private final BoolSetting critsOnly = bool("Crits Only", false);
	private final BoolSetting weaponOnly = bool("Weapon Only", false);
	private final NumberSetting delay = num("Extra Delay (ticks)", 0, 0, 20, 1);
	private final BoolSetting animals = bool("Animals", false);
	private final BoolSetting villagers = bool("Villagers", false);
	private final BoolSetting invisible = bool("Invisible", true);
	private final NumberSetting reaction = num("Reaction Time (ticks)", 0, 0, 10, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final NumberSetting hitSelect = num("Max Target Hurt Time", 10, 0, 10, 1);
	private final NumberSetting missChance = num("Miss Chance %", 0, 0, 50, 1);
	private final BoolSetting pauseUsing = bool("Pause While Using Item", false);
	private final BoolSetting antiBot = bool("AntiBot", true);
	private final BoolSetting teams = bool("Ignore Teammates", true);
	private final BoolSetting creative = bool("Attack Creative Players", false);
	private final BoolSetting skipShield = bool("Skip Blocking Targets", true);
	private int wait;
	private int watching;
	private Entity watched;

	public TriggerBot() {
		super("TriggerBot", "Attacks whatever your crosshair is on, when your cooldown is ready.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null) return;
		if (pauseUsing.get() && p.isUsingItem()) return;
		if (!(mc.hitResult instanceof EntityHitResult hit)) {
			watched = null;
			watching = 0;
			return;
		}
		Entity e = hit.getEntity();
		if (!(e instanceof LivingEntity le) || !e.isAlive() || Friends.is(e)) return;
		if (!invisible.get() && e.isInvisible()) return;
		if (teams.get() && p.isAlliedTo(e)) return;
		if (e instanceof Player pl) {
			if (!players.get()) return;
			if (pl.isSpectator() || (!creative.get() && pl.isCreative())) return;
			if (antiBot.get() && AntiBot.isBot(e)) return;
		} else if (e instanceof AbstractVillager) {
			if (!villagers.get()) return;
		} else if (e instanceof Animal) {
			if (!animals.get()) return;
		} else if (!mobs.get() || (hostileOnly.get() && !(e instanceof Enemy))) {
			return;
		}
		// a real player needs a moment to react after the crosshair lands on someone
		if (watched != e) {
			watched = e;
			watching = 0;
		}
		if (++watching <= reaction.getInt()) return;
		if (hitSelect.getInt() < 10 && le.hurtTime > hitSelect.getInt()) return;
		if (weaponOnly.get() && !(p.getMainHandItem().is(ItemTags.SWORDS) || p.getMainHandItem().is(ItemTags.AXES))) return;
		// a crit needs you to be falling: wait for it instead of hitting on the ground
		if (critsOnly.get() && (p.onGround() || p.fallDistance <= 0f || p.isInWater() || p.onClimbable())) return;
		// hitting a raised shield does nothing unless you hold an axe
		if (skipShield.get() && le.isBlocking() && !p.getMainHandItem().is(ItemTags.AXES)) return;
		if (p.getAttackStrengthScale(0.5f) < 1.0f) return;
		if (wait > 0) {
			wait--;
			return;
		}

		AutoWeapon.apply(p);
		if (Humanize.chance(missChance.get())) {
			p.swing(InteractionHand.MAIN_HAND);
		} else {
			Criticals.tryCrit(p);
			mc.gameMode.attack(p, e);
			p.swing(InteractionHand.MAIN_HAND);
		}
		wait = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);
	}

	@Override
	protected void onDisable() {
		watched = null;
		watching = 0;
		wait = 0;
	}

	@Override
	public void onWorldLeave() {
		watched = null;
		watching = 0;
	}
}
