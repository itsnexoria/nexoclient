package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Eats from the hotbar (or offhand) when hungry. Picks food by how much of the missing hunger it fills,
 * so a steak isn't wasted on one missing drumstick, and skips anything with harmful effects.
 */
public class AutoEat extends Module {
	private final NumberSetting hunger = num("Eat Below", 14, 1, 19, 1);
	private final BoolSetting avoidWaste = bool("Avoid Waste", true);
	private final NumberSetting emergency = num("Emergency Below", 6, 1, 19, 1);
	private final BoolSetting useOffhand = bool("Use Offhand", true);
	private final BoolSetting whileMoving = bool("Eat While Moving", true);
	private final BoolSetting badEffects = bool("Allow Bad Effects", false);
	private final BoolSetting chorus = bool("Allow Chorus Fruit", false);
	private final BoolSetting golden = bool("Allow Golden Apples", false);

	private boolean eating;
	private int prevSlot = -1;

	public AutoEat() {
		super("AutoEat", "Eats the best fitting food from your hotbar when hungry.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (!wantsToEat(p)) {
			if (eating) stop();
			return;
		}

		int food = p.getFoodData().getFoodLevel();
		if (!eating && food > hunger.getInt()) return;

		int slot = pickFood(p, food);
		if (slot == -1) {
			if (eating) stop();
			return;
		}

		Inventory inv = p.getInventory();
		if (!eating) {
			prevSlot = inv.getSelectedSlot();
			eating = true;
		}
		if (slot != 40 && inv.getSelectedSlot() != slot) inv.setSelectedSlot(slot);
		mc.options.keyUse.setDown(true);
	}

	private boolean wantsToEat(LocalPlayer p) {
		if (p.getAbilities().instabuild || p.isSpectator() || mc.screen != null) return false;
		if (!p.canEat(false)) return false;
		if (!whileMoving.get() && (p.zza != 0 || p.xxa != 0)) return false;
		return !lookingAtInteractable();
	}

	/** Right-click would open a chest / talk to a villager instead of eating. */
	private boolean lookingAtInteractable() {
		HitResult hit = mc.hitResult;
		if (hit instanceof EntityHitResult eh) {
			Entity e = eh.getEntity();
			return e instanceof Villager || e instanceof TamableAnimal;
		}
		if (hit instanceof BlockHitResult bh) {
			BlockPos pos = bh.getBlockPos();
			if (pos == null) return false;
			Block b = mc.level.getBlockState(pos).getBlock();
			return b instanceof BaseEntityBlock || b instanceof CraftingTableBlock;
		}
		return false;
	}

	/** Returns a hotbar slot (0-8), 40 for the offhand, or -1 when there is nothing suitable. */
	private int pickFood(LocalPlayer p, int food) {
		Inventory inv = p.getInventory();
		int missing = 20 - food;
		boolean urgent = food <= emergency.getInt();

		// don't switch away from a meal that is already in progress
		if (p.isUsingItem() && eating) {
			ItemStack using = p.getUseItem();
			if (acceptable(using, missing, urgent)) {
				return p.getUsedItemHand() == InteractionHand.OFF_HAND ? 40 : inv.getSelectedSlot();
			}
		}

		int best = -1;
		float bestSat = -1f;
		for (int i = 0; i <= 9; i++) {
			int slot = i == 9 ? 40 : i;
			if (slot == 40 && (!useOffhand.get() || p.getMainHandItem().getItem() instanceof BlockItem)) continue;
			ItemStack st = inv.getItem(slot);
			if (!acceptable(st, missing, urgent)) continue;
			float sat = st.get(DataComponents.FOOD).saturation();
			if (sat > bestSat) {
				bestSat = sat;
				best = slot;
			}
		}
		return best;
	}

	private boolean acceptable(ItemStack s, int missing, boolean urgent) {
		if (s.isEmpty()) return false;
		FoodProperties f = s.get(DataComponents.FOOD);
		Consumable c = s.get(DataComponents.CONSUMABLE);
		if (f == null || c == null) return false;
		if (!golden.get() && (s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE))) return false;

		for (ConsumeEffect e : c.onConsumeEffects()) {
			if (e instanceof TeleportRandomlyConsumeEffect && !chorus.get()) return false;
			if (e instanceof ApplyStatusEffectsConsumeEffect a && !badEffects.get()) {
				for (MobEffectInstance m : a.effects()) {
					if (m.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) return false;
				}
			}
		}
		return !(avoidWaste.get() && !urgent && f.nutrition() > missing);
	}

	private void stop() {
		mc.options.keyUse.setDown(false);
		if (mc.player != null && prevSlot >= 0) mc.player.getInventory().setSelectedSlot(prevSlot);
		prevSlot = -1;
		eating = false;
	}

	@Override
	protected void onDisable() {
		if (eating) stop();
	}

	@Override
	public void onWorldLeave() {
		eating = false;
		prevSlot = -1;
	}
}
