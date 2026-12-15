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

/** Xray with Sodium: Sodium doesn't use Block.shouldRenderFace, it has its own face-culling check. */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext", remap = false)
public abstract class SodiumBlockRenderContextMixin {
	@Shadow
	protected BlockState state;

	@Inject(method = "isFaceCulled(Lnet/minecraft/core/Direction;)Z", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
	private void nexo$isFaceCulled(Direction face, CallbackInfoReturnable<Boolean> cir) {
		if (Xray.active()) cir.setReturnValue(!Xray.isVisible(state));
	}
}
