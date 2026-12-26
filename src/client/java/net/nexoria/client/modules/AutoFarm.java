package net.nexoria.client.modules;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Placer;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Harvests fully grown crops around you and plants the seed again. Keep seeds in your hotbar. */
public class AutoFarm extends Module {
	private record Replant(BlockPos pos, Item seed, int[] tries) {}

	private final NumberSetting range = num("Range", 4.0, 1.0, 6.0, 0.5);
	private final NumberSetting perTick = num("Crops/Tick", 2, 1, 8, 1);
	private final NumberSetting delay = num("Delay (ticks)", 0, 0, 10, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final BoolSetting replant = bool("Replant", true);
	private final BoolSetting wheat = bool("Wheat", true);
	private final BoolSetting carrots = bool("Carrots", true);
	private final BoolSetting potatoes = bool("Potatoes", true);
	private final BoolSetting beetroot = bool("Beetroot", true);
	private final BoolSetting netherWart = bool("Nether Wart", true);

	private final BoolSetting sugarCane = bool("Sugar Cane", true);
	private final BoolSetting cactus = bool("Cactus", true);
	private final BoolSetting bamboo = bool("Bamboo", false);
	private final BoolSetting boneMeal = bool("Bone Meal Crops", false);

	private final List<Replant> pending = new ArrayList<>();
	private int wait;

	public AutoFarm() {
		super("AutoFarm", "Harvests grown crops around you and replants them from your hotbar.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null) return;
		if (wait > 0) {
			wait--;
			return;
		}

		int done = 0;
		// replant first, so a field refills right behind you
		Iterator<Replant> it = pending.iterator();
		while (it.hasNext() && done < perTick.getInt()) {
			Replant r = it.next();
			if (!mc.level.getBlockState(r.pos()).canBeReplaced()) {
				it.remove();
				continue;
			}
			int slot = Placer.findHotbar(s -> s.is(r.seed()));
			if (slot == -1 || ++r.tries()[0] > 20) {
				it.remove();
				continue;
			}
			if (Placer.place(r.pos(), slot)) {
				it.remove();
				done++;
			}
		}

		Vec3 eye = p.getEyePosition();
		double r = range.get();
		int ri = (int) Math.ceil(r);
		BlockPos origin = p.blockPosition();
		for (int x = -ri; x <= ri && done < perTick.getInt(); x++) {
			for (int y = -2; y <= 2 && done < perTick.getInt(); y++) {
				for (int z = -ri; z <= ri && done < perTick.getInt(); z++) {
					BlockPos pos = origin.offset(x, y, z);
					if (Vec3.atCenterOf(pos).distanceToSqr(eye) > r * r) continue;
					BlockState st = mc.level.getBlockState(pos);
					// tall plants: break the second block up so the bottom one keeps growing
					if (tall(st.getBlock()) && mc.level.getBlockState(pos.below()).is(st.getBlock())
						&& !mc.level.getBlockState(pos.below(2)).is(st.getBlock())) {
						mc.gameMode.startDestroyBlock(pos, Direction.UP);
						p.swing(InteractionHand.MAIN_HAND);
						done++;
						continue;
					}
					if (boneMeal.get() && st.getBlock() instanceof CropBlock young && !young.isMaxAge(st) && useBoneMeal(p, pos)) {
						done++;
						continue;
					}
					Item seed = matureSeed(st);
					if (seed == null) continue;
					mc.gameMode.startDestroyBlock(pos, Direction.UP);
					p.swing(InteractionHand.MAIN_HAND);
					if (replant.get()) pending.add(new Replant(pos.immutable(), seed, new int[] {0}));
					done++;
				}
			}
		}
		if (done > 0) wait = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);
	}

	private boolean tall(Block b) {
		return (b == Blocks.SUGAR_CANE && sugarCane.get()) || (b == Blocks.CACTUS && cactus.get()) || (b == Blocks.BAMBOO && bamboo.get());
	}

	private boolean useBoneMeal(LocalPlayer p, BlockPos pos) {
		int slot = Placer.findHotbar(s -> s.is(Items.BONE_MEAL));
		if (slot == -1) return false;
		int prev = p.getInventory().getSelectedSlot();
		p.getInventory().setSelectedSlot(slot);
		mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos.immutable(), false));
		p.swing(InteractionHand.MAIN_HAND);
		p.getInventory().setSelectedSlot(prev);
		return true;
	}

	/** The item that plants this crop if it's fully grown and enabled, else null. */
	private Item matureSeed(BlockState st) {
		Block b = st.getBlock();
		if (b == Blocks.NETHER_WART) return netherWart.get() && st.getValue(NetherWartBlock.AGE) >= 3 ? Items.NETHER_WART : null;
		if (!(b instanceof CropBlock crop) || !crop.isMaxAge(st)) return null;
		if (b == Blocks.WHEAT) return wheat.get() ? Items.WHEAT_SEEDS : null;
		if (b == Blocks.CARROTS) return carrots.get() ? Items.CARROT : null;
		if (b == Blocks.POTATOES) return potatoes.get() ? Items.POTATO : null;
		if (b == Blocks.BEETROOTS) return beetroot.get() ? Items.BEETROOT_SEEDS : null;
		return null;
	}

	@Override
	protected void onDisable() {
		pending.clear();
		wait = 0;
	}

	@Override
	public void onWorldLeave() {
		pending.clear();
	}
}
