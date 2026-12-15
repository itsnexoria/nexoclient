package net.nexoria.client.modules;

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
import net.nexoria.client.setting.NumberSetting;

/** Throws a splash Instant Health potion at your feet when your health is low. Keep potions in the hotbar. */
public class AutoPot extends Module {
	private final NumberSetting health = num("Health Below", 8, 2, 19, 1);
	private final NumberSetting cooldown = num("Cooldown (ticks)", 12, 4, 40, 1);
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
		if (mc.gameMode == null || mc.screen != null || p.getHealth() > health.getFloat()) return;

		for (int i = 0; i < 9; i++) {
			if (isHealingSplash(inv.getItem(i))) {
				restoreSlot = inv.getSelectedSlot();
				restorePitch = p.getXRot();
				inv.setSelectedSlot(i);
				p.setXRot(90f);
				mc.gameMode.useItem(p, InteractionHand.MAIN_HAND);
				p.swing(InteractionHand.MAIN_HAND);
				wait = cooldown.getInt();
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

	private static boolean isHealingSplash(ItemStack st) {
		if (!st.is(Items.SPLASH_POTION)) return false;
		PotionContents pc = st.get(DataComponents.POTION_CONTENTS);
		if (pc == null) return false;
		for (MobEffectInstance e : pc.getAllEffects()) {
			if (e.getEffect().equals(MobEffects.INSTANT_HEALTH)) return true;
		}
		return false;
	}
}
