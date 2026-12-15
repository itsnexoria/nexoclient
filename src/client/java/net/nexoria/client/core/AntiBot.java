package net.nexoria.client.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class AntiBot {
	private AntiBot() {}

	/** Fake "players" (NPC plugins, bot spam) usually are not in the tab list. */
	public static boolean isBot(Entity e) {
		if (!(e instanceof Player pl)) return false;
		ClientPacketListener c = Minecraft.getInstance().getConnection();
		return c != null && c.getPlayerInfo(pl.getUUID()) == null;
	}
}
