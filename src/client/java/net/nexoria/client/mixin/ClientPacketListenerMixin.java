package net.nexoria.client.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.modules.Velocity;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
	/** Velocity: scales explosion knockback. */
	@Redirect(
		method = "handleExplosion(Lnet/minecraft/network/protocol/game/ClientboundExplodePacket;)V",
		at = @At(value = "INVOKE",
			target = "Lnet/minecraft/network/protocol/game/ClientboundExplodePacket;playerKnockback()Ljava/util/Optional;"))
	private Optional<Vec3> nexo$explosionKnockback(ClientboundExplodePacket packet) {
		Optional<Vec3> original = packet.playerKnockback();
		if (!Velocity.active()) return original;
		return original.map(v -> Velocity.INSTANCE.scale(v));
	}
}
