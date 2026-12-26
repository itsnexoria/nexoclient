package net.nexoria.client.mixin;

import net.nexoria.client.modules.Freecam;
import net.nexoria.client.modules.NoClip;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.player.LocalPlayer;
import net.nexoria.client.modules.NoSlow;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	/** NoSlow: using an item (eating, bow, shield) no longer slows you down or stops sprinting. */
	@Inject(method = "isSlowDueToUsingItem()Z", at = @At("RETURN"), cancellable = true)
	private void nexo$slowDueToItem(CallbackInfoReturnable<Boolean> cir) {
		if (NoSlow.applies((LocalPlayer) (Object) this)) cir.setReturnValue(false);
	}

	@Redirect(
		method = "modifyInput(Lnet/minecraft/world/phys/Vec2;)Lnet/minecraft/world/phys/Vec2;",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
	private boolean nexo$modifyInputUsingItem(LocalPlayer self) {
		return !NoSlow.applies(self) && self.isUsingItem();
	}

	/**
	 * NoClip / Freecam: the game sets noPhysics back at the start of every player tick, so it has to be switched on
	 * here, right before the player moves.
	 */
	@Inject(method = "aiStep()V", at = @At("HEAD"), require = 0)
	private void nexo$passThroughBlocks(CallbackInfo ci) {
		if (NoClip.passThrough() || Freecam.passThrough()) ((LocalPlayer) (Object) this).noPhysics = true;
	}
}
