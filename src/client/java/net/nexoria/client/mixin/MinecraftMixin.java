package net.nexoria.client.mixin;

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
}
