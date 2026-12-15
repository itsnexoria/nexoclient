package net.nexoria.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.nexoria.client.core.Events;

@Mixin(Connection.class)
public abstract class ConnectionMixin {
	/** Incoming packets (network thread). */
	@Inject(method = "channelRead0", at = @At("HEAD"), cancellable = true)
	private void nexo$onReceive(ChannelHandlerContext context, Packet<?> packet, CallbackInfo ci) {
		if (!Events.receive(packet)) ci.cancel();
	}

	/** Outgoing packets. */
	@Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
		at = @At("HEAD"), cancellable = true)
	private void nexo$onSend(Packet<?> packet, ChannelFutureListener listener, boolean flush, CallbackInfo ci) {
		if (!Events.send(packet)) ci.cancel();
	}
}
