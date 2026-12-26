package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class AutoClicker extends Module {
	private final ModeSetting button = mode("Button", "Left", "Left", "Right");
	private final NumberSetting minCps = num("Min CPS", 8, 1, 30, 1);
	private final NumberSetting maxCps = num("Max CPS", 12, 1, 30, 1);
	private final BoolSetting cooldown = bool("Wait Cooldown", false);
	private final NumberSetting skip = num("Skip Click %", 0, 0, 30, 1);
	private final NumberSetting hitSelect = num("Max Target Hurt Time", 10, 0, 10, 1);
	private final BoolSetting weaponOnly = bool("Weapon Only", false);
	private final BoolSetting pauseUsing = bool("Pause While Using Item", false);

	private float acc;
	private float curCps = 10f;

	public AutoClicker() {
		super("AutoClicker", "Hold attack (or use) to auto-click at a randomized CPS.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		boolean right = button.is("Right");
		boolean held = right ? mc.options.keyUse.isDown() : mc.options.keyAttack.isDown();
		if (mc.screen != null || mc.gameMode == null || !held) {
			acc = 0;
			return;
		}
		if (pauseUsing.get() && !right && p.isUsingItem()) return;
		if (weaponOnly.get() && !right && !holdingWeapon(p)) return;

		acc += curCps / 20f;
		if (acc < 1f) return;
		acc = Math.min(acc - 1f, 1f); // above 20 CPS the backlog must not pile up
		// every click rolls its own speed, so the rhythm is never a flat number
		curCps = (float) Humanize.between(Math.min(minCps.get(), maxCps.get()), Math.max(minCps.get(), maxCps.get()));
		if (Humanize.chance(skip.get())) return;

		if (right) {
			clickRight(p);
			return;
		}

		if (!(mc.hitResult instanceof EntityHitResult hit)) return;
		Entity e = hit.getEntity();
		if (!(e instanceof LivingEntity le) || !e.isAlive() || Friends.is(e)) return;
		if (hitSelect.getInt() < 10 && le.hurtTime > hitSelect.getInt()) return;
		if (cooldown.get() && p.getAttackStrengthScale(0.5f) < 1.0f) return;

		AutoWeapon.apply(p);
		Criticals.tryCrit(p);
		mc.gameMode.attack(p, e);
		p.swing(InteractionHand.MAIN_HAND);
	}

	private void clickRight(LocalPlayer p) {
		HitResult hr = mc.hitResult;
		if (hr instanceof BlockHitResult bhr && hr.getType() == HitResult.Type.BLOCK) {
			mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, bhr);
		} else {
			mc.gameMode.useItem(p, InteractionHand.MAIN_HAND);
		}
		p.swing(InteractionHand.MAIN_HAND);
	}

	private boolean holdingWeapon(LocalPlayer p) {
		ItemStack s = p.getMainHandItem();
		return s.is(ItemTags.SWORDS) || s.is(ItemTags.AXES) || s.is(Items.MACE) || s.is(Items.TRIDENT);
	}

	@Override
	public void onWorldLeave() {
		acc = 0;
	}
}
