package net.nexoria.client.core;

import net.minecraft.network.protocol.Packet;

/**
 * Modules implementing this see every packet while enabled. Return false to cancel the packet.
 * WARNING: onReceive runs on the network thread - only record data or use mc.execute(...) for game actions.
 */
public interface PacketListener {
	default boolean onSend(Packet<?> packet) {
		return true;
	}

	default boolean onReceive(Packet<?> packet) {
		return true;
	}
}
