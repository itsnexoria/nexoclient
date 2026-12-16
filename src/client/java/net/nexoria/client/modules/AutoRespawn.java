package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;

import net.nexoria.client.core.Category;
import net.nexoria.client.core.Commands;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class AutoRespawn extends Module {
	private final NumberSetting delay = num("Delay (ticks)", 0, 0, 100, 1);
	private final NumberSetting jitter = num("Delay Jitter (ticks)", 0, 0, 40, 1);
	private final BoolSetting logDeath = bool("Log Death Coordinates", true);
	private int wait = -1;

	public AutoRespawn() {
		super("AutoRespawn", "Respawns instantly when you die.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (!p.isDeadOrDying()) {
			wait = -1;
			return;
		}
		if (wait < 0) {
			wait = delay.getInt() + (jitter.getInt() > 0 ? Humanize.between(0, jitter.getInt()) : 0);
			if (logDeath.get()) {
				Commands.say("You died at " + (int) p.getX() + " " + (int) p.getY() + " " + (int) p.getZ());
			}
		}
		if (wait-- <= 0) {
			p.respawn();
			wait = -1;
		}
	}
}
