package net.nexoria.client.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Sent to the server right after joining so the CheatSMP license mod can tag licensed players. */
public record HelloPayload(String key, String version) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<HelloPayload> ID =
		new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("nexoclient", "hello"));

	public static final StreamCodec<FriendlyByteBuf, HelloPayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.STRING_UTF8, HelloPayload::key,
		ByteBufCodecs.STRING_UTF8, HelloPayload::version,
		HelloPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
