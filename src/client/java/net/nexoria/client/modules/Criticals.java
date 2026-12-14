package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;

public class Criticals extends Module {
	private static Criticals instance;

	public Criticals() {
		super("Criticals", "Your hits count as critical hits (used by KillAura and TriggerBot).", Category.COMBAT);
		instance = this;
	}

	/** Called right before an attack. Does nothing unless the module is on. */
	public static void tryCrit(LocalPlayer p) {
		if (instance == null || !instance.isEnabled()) return;
		if (!p.onGround() || p.isInWater() || p.isInLava() || p.onClimbable()) return;
		send(p, 0.0625, true);
		send(p, 0.0, false);
	}

	private static void send(LocalPlayer p, double offset, boolean onGround) {
		p.connection.send(new ServerboundMovePlayerPacket.Pos(p.getX(), p.getY() + offset, p.getZ(), onGround, p.horizontalCollision));
	}
}
