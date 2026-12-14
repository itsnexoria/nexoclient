package net.nexoria.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.nexoria.client.modules.Xray;

@Mixin(Block.class)
public abstract class BlockMixin {
	/** Xray: only faces of the chosen blocks get rendered. */
	@Inject(
		method = "shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z",
		at = @At("HEAD"), cancellable = true)
	private static void nexo$shouldRenderFace(BlockState state, BlockState neighbor, Direction side, CallbackInfoReturnable<Boolean> cir) {
		if (Xray.active()) cir.setReturnValue(Xray.isVisible(state));
	}
}
