package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;

public class TriggerBot extends Module {
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", true);

	public TriggerBot() {
		super("TriggerBot", "Attacks whatever your crosshair is on, when your cooldown is ready.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null) return;
		if (!(mc.hitResult instanceof EntityHitResult hit)) return;
		Entity e = hit.getEntity();
		if (!(e instanceof LivingEntity) || !e.isAlive() || Friends.is(e)) return;
		if (e instanceof Player) {
			if (!players.get()) return;
		} else if (!mobs.get()) {
			return;
		}
		if (p.getAttackStrengthScale(0.5f) < 1.0f) return;

		AutoWeapon.apply(p);
		Criticals.tryCrit(p);
		mc.gameMode.attack(p, e);
		p.swing(InteractionHand.MAIN_HAND);
	}
}
