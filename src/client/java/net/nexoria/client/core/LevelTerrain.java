package net.nexoria.client.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** The real world, seen by the pathfinder. */
final class LevelTerrain implements Pathfinder.Terrain {
	private final Level level;

	LevelTerrain(Level level) {
		this.level = level;
	}

	@Override
	public boolean passable(BlockPos pos, boolean swim) {
		if (!level.hasChunkAt(pos)) return false;
		BlockState s = level.getBlockState(pos);
		if (s.is(Blocks.LAVA) || s.is(Blocks.FIRE) || s.is(Blocks.SOUL_FIRE) || s.is(Blocks.CACTUS) || s.is(Blocks.SWEET_BERRY_BUSH)
			|| s.is(Blocks.WITHER_ROSE) || s.is(Blocks.COBWEB) || s.is(Blocks.MAGMA_BLOCK) || s.is(Blocks.POWDER_SNOW)) return false;
		if (!s.getFluidState().isEmpty() && !(swim && s.getFluidState().is(FluidTags.WATER))) return false;
		if (s.is(BlockTags.CLIMBABLE)) return true; // ladders and vines can be stood in
		return s.getCollisionShape(level, pos).isEmpty();
	}

	@Override
	public boolean floor(BlockPos pos, boolean swim) {
		if (!level.hasChunkAt(pos)) return false;
		BlockState s = level.getBlockState(pos);
		if (s.is(Blocks.MAGMA_BLOCK) || s.is(Blocks.CACTUS) || s.is(Blocks.CAMPFIRE) || s.is(Blocks.SOUL_CAMPFIRE) || s.is(Blocks.LAVA)) return false;
		if (swim && s.getFluidState().is(FluidTags.WATER)) return true;
		return s.isFaceSturdy(level, pos, Direction.UP);
	}

	@Override
	public boolean climbable(BlockPos pos) {
		return level.hasChunkAt(pos) && level.getBlockState(pos).is(BlockTags.CLIMBABLE);
	}

	@Override
	public boolean water(BlockPos pos) {
		return level.getBlockState(pos).getFluidState().is(FluidTags.WATER);
	}
}
