package net.nexoria.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.modules.Esp;
import net.nexoria.client.modules.Hitboxes;
import net.nexoria.client.modules.NoPush;
import net.nexoria.client.modules.Velocity;

@Mixin(Entity.class)
public abstract class EntityMixin {
	/** Velocity: scales knockback the local player receives from server motion packets. */
	@ModifyVariable(method = "lerpMotion(Lnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"), argsOnly = true)
	private Vec3 nexo$lerpMotion(Vec3 original) {
		if ((Object) this == Minecraft.getInstance().player && Velocity.active()) {
			return Velocity.INSTANCE.scale(original);
		}
		return original;
	}

	/** NoPush: other entities can't push the local player. */
	@Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
	private void nexo$push(Entity other, CallbackInfo ci) {
		if ((Object) this == Minecraft.getInstance().player && NoPush.active()) {
			ci.cancel();
		}
	}

	/** Esp: make selected entities glow (client side). */
	@Inject(method = "isCurrentlyGlowing()Z", at = @At("RETURN"), cancellable = true)
	private void nexo$glow(CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValue() && Esp.shouldGlow((Entity) (Object) this)) cir.setReturnValue(true);
	}

	/** Esp: outline color. */
	@Inject(method = "getTeamColor()I", at = @At("RETURN"), cancellable = true)
	private void nexo$teamColor(CallbackInfoReturnable<Integer> cir) {
		if (Esp.shouldGlow((Entity) (Object) this)) cir.setReturnValue(Esp.colorFor((Entity) (Object) this));
	}

	/** Hitboxes: bigger pick radius for other players (client-side aiming only). */
	@Inject(method = "getPickRadius()F", at = @At("RETURN"), cancellable = true)
	private void nexo$pickRadius(CallbackInfoReturnable<Float> cir) {
		Entity self = (Entity) (Object) this;
		if (Hitboxes.active() && self instanceof Player && self != Minecraft.getInstance().player) {
			cir.setReturnValue(cir.getReturnValue() + Hitboxes.INSTANCE.expand());
		}
	}
}
