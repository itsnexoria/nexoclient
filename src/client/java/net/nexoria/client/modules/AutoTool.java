package net.nexoria.client.modules;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class AutoTool extends Module {
	private final BoolSetting switchBack = bool("Switch Back", false);
	private final NumberSetting backDelay = num("Switch Back Delay (ticks)", 8, 1, 60, 1);
	private final NumberSetting saveDurability = num("Save Tools Below (uses left)", 0, 0, 100, 1);
	private final BoolSetting swordForCobweb = bool("Sword For Cobwebs", true);
	private int prevSlot = -1;
	private int idle;

	public AutoTool() {
		super("AutoTool", "Switches to the fastest hotbar tool for the block you are mining.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		if (prevSlot >= 0 && !mc.options.keyAttack.isDown() && ++idle > backDelay.getInt()) {
			mc.player.getInventory().setSelectedSlot(prevSlot);
			prevSlot = -1;
		}
		if (mc.screen != null || !mc.options.keyAttack.isDown()) return;
		if (!(mc.hitResult instanceof BlockHitResult hit)) return;

		BlockState state = mc.level.getBlockState(hit.getBlockPos());
		if (state.isAir()) return;
		idle = 0;

		Inventory inv = mc.player.getInventory();
		int best = inv.getSelectedSlot();
		float bestSpeed = effective(inv.getItem(best), state);
		for (int i = 0; i < 9; i++) {
			ItemStack s = inv.getItem(i);
			float speed = effective(s, state);
			if (speed > bestSpeed) {
				bestSpeed = speed;
				best = i;
			}
		}
		if (best != inv.getSelectedSlot()) {
			if (switchBack.get() && prevSlot < 0) prevSlot = inv.getSelectedSlot();
			inv.setSelectedSlot(best);
		}
	}

	/** Mining speed, but nearly-broken tools count as worthless so they last. */
	private float effective(ItemStack s, BlockState state) {
		if (s.isEmpty()) return s.getDestroySpeed(state);
		if (saveDurability.getInt() > 0 && s.isDamageableItem() && s.getMaxDamage() - s.getDamageValue() <= saveDurability.getInt()) return 0f;
		if (swordForCobweb.get() && state.is(Blocks.COBWEB) && s.is(ItemTags.SWORDS)) return 100f;
		return s.getDestroySpeed(state);
	}

	@Override
	protected void onDisable() {
		if (prevSlot >= 0 && mc.player != null) mc.player.getInventory().setSelectedSlot(prevSlot);
		prevSlot = -1;
	}

	@Override
	public void onWorldLeave() {
		prevSlot = -1;
	}
}
