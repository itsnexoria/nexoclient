package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Hold left click to attack at a steady rate while your crosshair is on a target. */
public class AutoClicker extends Module {
	private final NumberSetting cps = num("CPS", 12, 2, 20, 1);
	private final BoolSetting cooldown = bool("Wait Cooldown", false);
	private float acc;

	public AutoClicker() {
		super("AutoClicker", "Hold attack to auto-click at the chosen CPS.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.screen != null || mc.gameMode == null || !mc.options.keyAttack.isDown()) {
			acc = 0;
			return;
		}
		if (!(mc.hitResult instanceof EntityHitResult hit)) return;
		Entity e = hit.getEntity();
		if (!(e instanceof LivingEntity) || !e.isAlive() || Friends.is(e)) return;

		acc += cps.getFloat() / 20f;
		if (acc < 1f) return;
		acc -= 1f;
		if (cooldown.get() && p.getAttackStrengthScale(0.5f) < 1.0f) return;

		AutoWeapon.apply(p);
		Criticals.tryCrit(p);
		mc.gameMode.attack(p, e);
		p.swing(InteractionHand.MAIN_HAND);
	}
}
