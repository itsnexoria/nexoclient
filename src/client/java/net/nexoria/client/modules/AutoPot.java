package net.nexoria.client.modules;

import net.nexoria.client.core.Humanize;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Throws a splash Instant Health potion at your feet when your health is low. Keep potions in the hotbar. */
public class AutoPot extends Module {
	private final NumberSetting health = num("Health Below", 8, 2, 20, 1);
	private final BoolSetting regen = bool("Regeneration", false);
	private final BoolSetting speedPot = bool("Speed", false);
	private final BoolSetting strengthPot = bool("Strength", false);
	private final BoolSetting fireRes = bool("Fire Resistance", true);
	private final NumberSetting angle = num("Throw Angle", 90, 45, 90, 5);
	private final BoolSetting pauseEating = bool("Pause While Using Item", true);
	private final NumberSetting cooldownJitter = num("Cooldown Jitter (ticks)", 0, 0, 20, 1);
	private final NumberSetting cooldown = num("Cooldown (ticks)", 12, 2, 60, 1);
	private int restoreSlot = -1;
	private float restorePitch;
	private int wait;

	public AutoPot() {
		super("AutoPot", "Throws Instant Health splash potions when your health is low.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		Inventory inv = p.getInventory();

		if (restoreSlot >= 0) {
			inv.setSelectedSlot(restoreSlot);
			p.setXRot(restorePitch);
			restoreSlot = -1;
			return;
		}
		if (wait > 0) {
			wait--;
			return;
		}
		if (mc.gameMode == null || mc.screen != null) return;
		if (pauseEating.get() && p.isUsingItem()) return;
		boolean low = p.getHealth() <= health.getFloat();

		for (int i = 0; i < 9; i++) {
			if (shouldThrow(inv.getItem(i), p, low)) {
				restoreSlot = inv.getSelectedSlot();
				restorePitch = p.getXRot();
				inv.setSelectedSlot(i);
				p.setXRot(angle.getFloat());
				mc.gameMode.useItem(p, InteractionHand.MAIN_HAND);
				p.swing(InteractionHand.MAIN_HAND);
				wait = cooldown.getInt() + (cooldownJitter.getInt() > 0 ? Humanize.between(0, cooldownJitter.getInt()) : 0);
				return;
			}
		}
	}

	@Override
	protected void onDisable() {
		resetState();
	}

	@Override
	public void onWorldLeave() {
		restoreSlot = -1;
		wait = 0;
	}

	/** If we're turned off between throwing and restoring, put the hotbar slot and pitch back. */
	private void resetState() {
		if (restoreSlot >= 0 && mc.player != null) {
			mc.player.getInventory().setSelectedSlot(restoreSlot);
			mc.player.setXRot(restorePitch);
		}
		restoreSlot = -1;
		wait = 0;
	}

	private boolean shouldThrow(ItemStack st, LocalPlayer p, boolean low) {
		if (!st.is(Items.SPLASH_POTION)) return false;
		PotionContents pc = st.get(DataComponents.POTION_CONTENTS);
		if (pc == null) return false;
		boolean fighting = KillAura.lastTarget != null;
		for (MobEffectInstance e : pc.getAllEffects()) {
			if (e.getEffect().equals(MobEffects.INSTANT_HEALTH) && low) return true;
			if (regen.get() && low && e.getEffect().equals(MobEffects.REGENERATION) && !p.hasEffect(MobEffects.REGENERATION)) return true;
			if (speedPot.get() && fighting && e.getEffect().equals(MobEffects.SPEED) && !p.hasEffect(MobEffects.SPEED)) return true;
			if (strengthPot.get() && fighting && e.getEffect().equals(MobEffects.STRENGTH) && !p.hasEffect(MobEffects.STRENGTH)) return true;
			if (fireRes.get() && p.isOnFire() && e.getEffect().equals(MobEffects.FIRE_RESISTANCE) && !p.hasEffect(MobEffects.FIRE_RESISTANCE)) return true;
		}
		return false;
	}
}
