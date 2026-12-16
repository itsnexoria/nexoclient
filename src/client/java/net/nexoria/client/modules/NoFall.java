package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class NoFall extends Module {
	private final ModeSetting mode = mode("Mode", "Packet", "Packet", "Reset", "Both");
	private final NumberSetting distance = num("Trigger Distance", 2.5, 0.5, 30.0, 0.5);
	private final NumberSetting interval = num("Interval (ticks)", 1, 1, 10, 1);
	private final BoolSetting skipWater = bool("Skip Over Water", true);
	private final BoolSetting skipElytra = bool("Skip While Gliding", true);
	private int tick;

	public NoFall() {
		super("NoFall", "Tells the server you're on the ground so you take no fall damage.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (p.getAbilities().flying || (skipElytra.get() && p.isFallFlying())) return;
		if (skipWater.get() && p.isInWater()) return;
		if (p.fallDistance <= distance.get()) return;

		if (!mode.is("Reset") && ++tick >= interval.getInt()) {
			tick = 0;
			p.connection.send(new ServerboundMovePlayerPacket.StatusOnly(true, p.horizontalCollision));
		}
		if (!mode.is("Packet")) p.fallDistance = 0; // client side reset, so the next trigger starts counting from zero
	}
}
