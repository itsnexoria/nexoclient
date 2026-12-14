package net.nexoria.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.renderer.GameRenderer;
import net.nexoria.client.modules.NoRender;
import net.nexoria.client.modules.Zoom;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	/** NoRender: remove the damage camera shake. */
	@Inject(method = "bobHurt(Lcom/mojang/blaze3d/vertex/PoseStack;F)V", at = @At("HEAD"), cancellable = true)
	private void nexo$bobHurt(CallbackInfo ci) {
		if (NoRender.hurtCam()) ci.cancel();
	}

	/** Zoom: narrow the field of view. */
	@Inject(method = "getFov(Lnet/minecraft/client/Camera;FZ)F", at = @At("RETURN"), cancellable = true)
	private void nexo$getFov(CallbackInfoReturnable<Float> cir) {
		if (Zoom.active()) cir.setReturnValue(cir.getReturnValue() / Zoom.INSTANCE.factor());
	}
}
