package net.nexoria.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.nexoria.client.modules.Xray;

/**
 * Xray for Fabric API's Indigo renderer (the default when Sodium isn't installed).
 * Indigo doesn't go through Block.shouldRenderFace, so it needs its own hook.
 */
@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.BlockRenderInfo", remap = false)
public abstract class IndigoBlockRenderInfoMixin {
	@Shadow
	public BlockState blockState;

	@Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true, require = 0)
	private void nexo$shouldDrawSide(Direction side, CallbackInfoReturnable<Boolean> cir) {
		if (Xray.active()) cir.setReturnValue(Xray.isVisible(blockState));
	}
}
