package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.BlockLists;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Commands;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Rotations;
import net.nexoria.client.core.SilentRotations;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Finds the nearest ore, turns to face it, mines whatever is in the way and walks toward it. Stops at lava or water,
 * and when it has nothing in range. Pick ore types in the settings or with .search add <block> (Use .search List).
 */
public class AutoMine extends Module {
	private final NumberSetting scanRange = num("Search Range", 16, 6, 48, 2);
	private final BoolSetting silent = bool("Silent Rotations (keep looking around)", false);
	private final BoolSetting coal = bool("Coal", false);
	private final BoolSetting iron = bool("Iron", true);
	private final BoolSetting copper = bool("Copper", false);
	private final BoolSetting gold = bool("Gold", true);
	private final BoolSetting redstone = bool("Redstone", false);
	private final BoolSetting lapis = bool("Lapis", false);
	private final BoolSetting diamond = bool("Diamond", true);
	private final BoolSetting emerald = bool("Emerald", true);
	private final BoolSetting debris = bool("Ancient Debris", true);
	private final BoolSetting useList = bool("Use .search List", false);
	private final NumberSetting turn = num("Turn Speed", 0.4, 0.1, 1.0, 0.05);
	private final BoolSetting walk = bool("Walk Toward Ore", true);
	private final BoolSetting stopFluids = bool("Stop At Lava/Water", true);
	private final BoolSetting stopHurt = bool("Stop When Hurt", true);
	private final BoolSetting autoTool = bool("Auto Tool", true);

	private BlockPos target;
	private BlockPos mining;
	private int scanTimer;

	public AutoMine() {
		super("AutoMine", "Digs a straight line to the nearest ore of the types you pick, mining everything in the way.", Category.PLAYER);
	}

	@Override
	public boolean isMining() {
		return mining != null;
	}

	@Override
	public void stopActions() {
		stopMining();
	}

	/** Tells the server we gave up on the block, so no half-broken state is left behind. */
	private void stopMining() {
		if (mining != null && mc.gameMode != null) mc.gameMode.stopDestroyBlock();
		mining = null;
	}

	@Override
	public boolean pausesInScreens() {
		return true;
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null) return;
		if (stopHurt.get() && p.hurtTime > 0) {
			halt("you took damage");
			return;
		}

		if (target == null || !isWanted(mc.level.getBlockState(target))) {
			target = null;
			if (scanTimer-- > 0) {
				release();
				return;
			}
			scanTimer = 20;
			target = findNearest(p);
			if (target == null) {
				release();
				return;
			}
		}

		Vec3 center = Vec3.atCenterOf(target);
		float f = turn.getFloat();
		if (silent.get()) {
			if (f >= 0.99f) SilentRotations.face(p, center);
			else SilentRotations.smoothHuman(p, center, f, 0f, 0f, false);
		} else if (f >= 0.99f) {
			Rotations.face(p, center);
		} else {
			Rotations.smooth(p, center, f);
		}

		// what is the crosshair on, and is it in reach?
		BlockHitResult hit = mc.hitResult instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK ? b : null;
		boolean inReach = hit != null && Vec3.atCenterOf(hit.getBlockPos()).distanceToSqr(p.getEyePosition()) <= 4.5 * 4.5;

		if (inReach) {
			BlockPos bp = hit.getBlockPos();
			BlockState st = mc.level.getBlockState(bp);
			if (stopFluids.get() && (!st.getFluidState().isEmpty() || nextToFluid(bp))) {
				halt("liquid ahead");
				return;
			}
			if (st.getDestroySpeed(mc.level, bp) < 0) {
				halt("an unbreakable block is in the way");
				return;
			}
			if (autoTool.get()) pickTool(p, st);
			press(mc.options.keyUp, false); // stand still while mining
			if (!bp.equals(mining)) {
				mc.gameMode.startDestroyBlock(bp, Direction.UP);
				mining = bp;
			} else {
				mc.gameMode.continueDestroyBlock(bp, Direction.UP);
			}
			p.swing(InteractionHand.MAIN_HAND);
			return;
		}

		stopMining();
		if (walk.get()) {
			press(mc.options.keyUp, true);
			if (p.horizontalCollision && p.onGround()) p.setDeltaMovement(p.getDeltaMovement().x, 0.42, p.getDeltaMovement().z);
		}
	}

	private boolean nextToFluid(BlockPos pos) {
		for (Direction d : Direction.values()) {
			if (!mc.level.getBlockState(pos.relative(d)).getFluidState().isEmpty()) return true;
		}
		return false;
	}

	private boolean isWanted(BlockState s) {
		Block b = s.getBlock();
		if (useList.get() && BlockLists.get(BlockLists.SEARCH).contains(b)) return true;
		return (coal.get() && s.is(BlockTags.COAL_ORES)) || (iron.get() && s.is(BlockTags.IRON_ORES)) || (copper.get() && s.is(BlockTags.COPPER_ORES))
			|| (gold.get() && s.is(BlockTags.GOLD_ORES)) || (redstone.get() && s.is(BlockTags.REDSTONE_ORES)) || (lapis.get() && s.is(BlockTags.LAPIS_ORES))
			|| (diamond.get() && s.is(BlockTags.DIAMOND_ORES)) || (emerald.get() && s.is(BlockTags.EMERALD_ORES)) || (debris.get() && b == Blocks.ANCIENT_DEBRIS);
	}

	/** Closest wanted block, looking only inside chunk sections whose palette could contain one. */
	private BlockPos findNearest(LocalPlayer p) {
		double r = scanRange.get();
		int cr = (int) Math.ceil(r / 16.0) + 1;
		BlockPos best = null;
		double bestD = r * r;
		for (ChunkPos cp : (Iterable<ChunkPos>) ChunkPos.rangeClosed(p.chunkPosition(), cr)::iterator) {
			if (!mc.level.hasChunk(cp.x, cp.z)) continue;
			LevelChunk chunk = mc.level.getChunk(cp.x, cp.z);
			LevelChunkSection[] sections = chunk.getSections();
			for (int i = 0; i < sections.length; i++) {
				LevelChunkSection sec = sections[i];
				if (sec == null || sec.hasOnlyAir() || !sec.maybeHas(s -> isWanted(s))) continue;
				int baseY = (chunk.getMinSectionY() + i) << 4;
				if (Math.abs(baseY + 8 - p.getY()) > r + 8) continue;
				for (int x = 0; x < 16; x++) {
					for (int y = 0; y < 16; y++) {
						for (int z = 0; z < 16; z++) {
							if (!isWanted(sec.getBlockState(x, y, z))) continue;
							BlockPos pos = new BlockPos(cp.getMinBlockX() + x, baseY + y, cp.getMinBlockZ() + z);
							double d = pos.distSqr(p.blockPosition());
							if (d < bestD) {
								bestD = d;
								best = pos;
							}
						}
					}
				}
			}
		}
		return best;
	}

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

	private void release() {
		press(mc.options.keyUp, false);
	}

	private void halt(String why) {
		release();
		stopMining();
		Commands.say("AutoMine stopped: " + why);
		setEnabled(false);
	}

	@Override
	protected void onDisable() {
		release();
		target = null;
		stopMining();
	}

	@Override
	public void onWorldLeave() {
		target = null;
		stopMining();
	}
}
