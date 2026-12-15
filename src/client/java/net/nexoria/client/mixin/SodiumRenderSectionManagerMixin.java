package net.nexoria.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.Camera;
import net.nexoria.client.modules.Xray;

/** Xray with Sodium: Sodium replaces vanilla's occlusion graph, so turn its cave culling off too. */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager", remap = false)
public abstract class SodiumRenderSectionManagerMixin {
	@Inject(method = "shouldUseOcclusionCulling", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
	private void nexo$noOcclusionCulling(Camera camera, boolean spectator, CallbackInfoReturnable<Boolean> cir) {
		if (Xray.active()) cir.setReturnValue(false);
	}
}
