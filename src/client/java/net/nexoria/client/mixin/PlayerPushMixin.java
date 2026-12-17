package net.nexoria.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.nexoria.client.modules.NoPush;

@Mixin(Player.class)
public abstract class PlayerPushMixin {
	/** NoPush: water and lava currents don't move the local player. */
	@Inject(method = "isPushedByFluid()Z", at = @At("HEAD"), cancellable = true, require = 0)
	private void nexo$noFluidPush(CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this == Minecraft.getInstance().player && NoPush.fluids()) cir.setReturnValue(false);
	}
}
