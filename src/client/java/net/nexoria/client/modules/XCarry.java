package net.nexoria.client.modules;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.PacketListener;
import net.nexoria.client.setting.BoolSetting;

/** Items in your 2x2 crafting grid (and cursor) stay there after closing the inventory. */
public class XCarry extends Module implements PacketListener {
	private final BoolSetting sneakCloses = bool("Sneak Closes Normally", false);

	public XCarry() {
		super("XCarry", "Keeps items in the inventory crafting slots when you close the inventory.", Category.PLAYER);
	}

	@Override
	public boolean onSend(Packet<?> packet) {
		if (sneakCloses.get() && mc.player != null && mc.player.isShiftKeyDown()) return true; // hold sneak to really close it
		return !(packet instanceof ServerboundContainerClosePacket close && close.getContainerId() == 0);
	}
}
