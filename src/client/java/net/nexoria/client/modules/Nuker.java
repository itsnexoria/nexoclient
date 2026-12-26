package net.nexoria.client.modules;

import net.nexoria.client.core.BlockLists;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Rotations;
import net.nexoria.client.core.SilentRotations;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class Nuker extends Module {
	private final ModeSetting mode = mode("Mode", "All", "All", "Flat", "Smash", "Same Block", "Ores");
	private final ModeSetting order = mode("Order", "Nearest", "Nearest", "Easiest", "Top Down");
	private final NumberSetting range = num("Range", 4.0, 1.0, 8.0, 0.5);
	private final NumberSetting perTick = num("Blocks/Tick (creative)", 1, 1, 10, 1);
	private final BoolSetting walls = bool("Through Walls", true);
	private final BoolSetting skipContainers = bool("Skip Containers", true);
	private final BoolSetting rotate = bool("Rotate", false);
	private final BoolSetting silent = bool("Silent Rotations", false);
	private final NumberSetting rotSpeed = num("Rotation Speed", 0.6, 0.1, 1.0, 0.05);
	private final BoolSetting noGravel = bool("Skip Falling Blocks", false);
	private final ModeSetting listUse = mode("List Use", "Off", "Off", "Only These", "Never These");
	private final BoolSetting autoTool = bool("Auto Tool", true);
	private final NumberSetting dontDigBelow = num("Don't Dig Below Y", -64, -64, 320, 1);
	private BlockPos current;

	public Nuker() {
		super("Nuker", "Breaks blocks around you. All = anything, Flat = only at/above your feet, Smash = instantly breakable blocks, Same Block = whatever you look at, Ores = ores only.", Category.PLAYER);
	}

	@Override
	public boolean isMining() {
		return current != null;
	}

	@Override
	public void stopActions() {
		stopMining();
	}

	/** Tells the server we gave up on the block, so no half-broken state is left behind. */
	private void stopMining() {
		if (current != null && mc.gameMode != null) mc.gameMode.stopDestroyBlock();
		current = null;
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null) return;

		Vec3 eye = p.getEyePosition();
		double r = range.get();
		int ri = (int) Math.ceil(r);
		BlockPos origin = p.blockPosition();
		int minY = origin.getY(); // Flat mode: don't dig below your feet

		Block wanted = null;
		if (mode.is("Same Block") && mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
			wanted = mc.level.getBlockState(hit.getBlockPos()).getBlock();
		} else if (mode.is("Same Block")) {
			stopMining();
			return;
		}

		List<BlockPos> found = new ArrayList<>();
		for (int x = -ri; x <= ri; x++) {
			for (int y = -ri; y <= ri; y++) {
				for (int z = -ri; z <= ri; z++) {
					BlockPos pos = origin.offset(x, y, z);
					if (mode.is("Flat") && pos.getY() < minY) continue;
					if (Vec3.atCenterOf(pos).distanceToSqr(eye) > r * r) continue;
					BlockState state = mc.level.getBlockState(pos);
					if (state.isAir() || !state.getFluidState().isEmpty()) continue;
					float hardness = state.getDestroySpeed(mc.level, pos);
					if (hardness < 0) continue; // unbreakable
					if (mode.is("Smash") && hardness != 0f) continue;
					if (wanted != null && state.getBlock() != wanted) continue;
					if (mode.is("Ores") && !isOre(state)) continue;
					if (skipContainers.get() && state.getBlock() instanceof BaseEntityBlock) continue;
					if (noGravel.get() && state.getBlock() instanceof FallingBlock) continue;
					if (pos.getY() < dontDigBelow.getInt()) continue;
					if (!listUse.is("Off")) {
						boolean listed = BlockLists.get(BlockLists.NUKER).contains(state.getBlock());
						if (listUse.is("Only These") != listed) continue; // Only These keeps listed ones, Never These drops them
					}
					if (!walls.get() && !visible(p, eye, pos)) continue;
					found.add(pos);
				}
			}
		}
		if (found.isEmpty()) {
			stopMining();
			return;
		}

		if (order.is("Easiest")) found.sort(Comparator.comparingDouble(b -> mc.level.getBlockState(b).getDestroySpeed(mc.level, b)));
		else if (order.is("Top Down")) found.sort(Comparator.comparingInt((BlockPos b) -> -b.getY()).thenComparingDouble(b -> Vec3.atCenterOf(b).distanceToSqr(eye)));
		else found.sort(Comparator.comparingDouble(b -> Vec3.atCenterOf(b).distanceToSqr(eye)));

		BlockPos best = found.get(0);
		if (autoTool.get()) pickTool(p, mc.level.getBlockState(best));
		if (rotate.get()) {
			if (silent.get()) {
				if (rotSpeed.get() >= 0.99) SilentRotations.face(p, Vec3.atCenterOf(best));
				else SilentRotations.smoothHuman(p, Vec3.atCenterOf(best), rotSpeed.getFloat(), 0f, 0f, false);
				SilentRotations.sync(p);
			} else {
				if (rotSpeed.get() >= 0.99) Rotations.face(p, Vec3.atCenterOf(best));
				else Rotations.smooth(p, Vec3.atCenterOf(best), rotSpeed.getFloat());
				Rotations.sync(p);
			}
		}

		if (p.getAbilities().instabuild && perTick.getInt() > 1) {
			// creative breaks instantly, so several blocks per tick is possible
			int n = Math.min(perTick.getInt(), found.size());
			for (int i = 0; i < n; i++) mc.gameMode.startDestroyBlock(found.get(i), Direction.UP);
			current = found.get(0);
		} else if (!best.equals(current)) {
			mc.gameMode.startDestroyBlock(best, Direction.UP);
			current = best;
		} else {
			mc.gameMode.continueDestroyBlock(best, Direction.UP);
		}
		p.swing(InteractionHand.MAIN_HAND);
	}

	/** Switches to the hotbar slot that mines this block fastest. */
	private void pickTool(LocalPlayer p, BlockState state) {
		int bestSlot = p.getInventory().getSelectedSlot();
		float bestSpeed = p.getInventory().getItem(bestSlot).getDestroySpeed(state);
		for (int i = 0; i < 9; i++) {
			float speed = p.getInventory().getItem(i).getDestroySpeed(state);
			if (speed > bestSpeed) {
				bestSpeed = speed;
				bestSlot = i;
			}
		}
		if (bestSlot != p.getInventory().getSelectedSlot()) p.getInventory().setSelectedSlot(bestSlot);
	}

	private static boolean isOre(BlockState s) {
		return s.is(BlockTags.COAL_ORES) || s.is(BlockTags.IRON_ORES) || s.is(BlockTags.COPPER_ORES) || s.is(BlockTags.GOLD_ORES)
			|| s.is(BlockTags.REDSTONE_ORES) || s.is(BlockTags.LAPIS_ORES) || s.is(BlockTags.DIAMOND_ORES) || s.is(BlockTags.EMERALD_ORES)
			|| s.is(Blocks.NETHER_QUARTZ_ORE) || s.is(Blocks.NETHER_GOLD_ORE) || s.is(Blocks.ANCIENT_DEBRIS);
	}

	private boolean visible(LocalPlayer p, Vec3 eye, BlockPos pos) {
		BlockHitResult r = mc.level.clip(new ClipContext(eye, Vec3.atCenterOf(pos), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p));
		return r.getType() == HitResult.Type.MISS || r.getBlockPos().equals(pos);
	}

	@Override
	protected void onDisable() {
		stopMining();
	}

	@Override
	public void onWorldLeave() {
		stopMining();
	}
}
