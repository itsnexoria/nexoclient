package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

public class NoFall extends Module {
	private final NumberSetting distance = num("Trigger Distance", 2.5, 1.0, 10.0, 0.5);

	public NoFall() {
		super("NoFall", "Tells the server you're on the ground so you take no fall damage.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.isFallFlying() || p.getAbilities().flying) return;
		if (p.fallDistance > distance.get()) {
			p.connection.send(new ServerboundMovePlayerPacket.StatusOnly(true, p.horizontalCollision));
		}
	}
}
