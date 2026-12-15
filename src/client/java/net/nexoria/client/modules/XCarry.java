package net.nexoria.client.modules;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.PacketListener;

/** Items in your 2x2 crafting grid (and cursor) stay there after closing the inventory. */
public class XCarry extends Module implements PacketListener {
	public XCarry() {
		super("XCarry", "Keeps items in the inventory crafting slots when you close the inventory.", Category.PLAYER);
	}

	@Override
	public boolean onSend(Packet<?> packet) {
		return !(packet instanceof ServerboundContainerClosePacket close && close.getContainerId() == 0);
	}
}
