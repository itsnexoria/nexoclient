package net.nexoria.client.mixin;

import net.nexoria.client.core.ModuleManager;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.nexoria.client.modules.Esp;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	/** Esp: the renderer asks this to decide whether to draw the glow outline. */
	@Inject(method = "shouldEntityAppearGlowing(Lnet/minecraft/world/entity/Entity;)Z", at = @At("RETURN"), cancellable = true)
	private void nexo$appearGlowing(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValue() && Esp.shouldGlow(entity)) cir.setReturnValue(true);
	}

	/**
	 * Vanilla cancels block breaking every tick the attack key isn't held, which would undo a module's mining
	 * before the block could break. While a module is mining, leave the breaking alone.
	 */
	@Inject(method = "continueAttack(Z)V", at = @At("HEAD"), cancellable = true, require = 0)
	private void nexo$keepModuleMining(boolean attacking, CallbackInfo ci) {
		if (ModuleManager.anyMining()) ci.cancel();
	}
}
