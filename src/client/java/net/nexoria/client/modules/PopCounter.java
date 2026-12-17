package net.nexoria.client.modules;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Commands;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.PacketListener;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Tells you in chat every time a player pops a totem, and how many they have popped. */
public class PopCounter extends Module implements PacketListener {
	private static final byte TOTEM_EVENT = 35;

	private final BoolSetting self = bool("Include Yourself", true);
	private final BoolSetting others = bool("Include Others", true);
	private final BoolSetting onlyFriendsAndFoes = bool("Skip Players Far Away", true);
	private final NumberSetting maxDistance = num("Max Distance", 64, 8, 256, 8);
	private final NumberSetting forgetAfter = num("Forget Count After (sec)", 120, 10, 900, 10);

	private final Map<UUID, int[]> counts = new HashMap<>(); // {pops, last tick}

	public PopCounter() {
		super("PopCounter", "Announces every totem pop in chat with a running count per player.", Category.COMBAT);
	}

	@Override
	public boolean onReceive(Packet<?> packet) {
		if (packet instanceof ClientboundEntityEventPacket e && e.getEventId() == TOTEM_EVENT) {
			// this runs on the network thread, so hand the work to the game thread
			mc.execute(() -> handle(e));
		}
		return true;
	}

	private void handle(ClientboundEntityEventPacket packet) {
		if (mc.level == null || mc.player == null) return;
		Entity e = packet.getEntity(mc.level);
		if (!(e instanceof Player pl)) return;
		boolean me = pl == mc.player;
		if (me && !self.get()) return;
		if (!me && !others.get()) return;
		if (!me && onlyFriendsAndFoes.get() && pl.distanceTo(mc.player) > maxDistance.get()) return;

		int now = (int) (mc.level.getGameTime() & 0x7FFFFFFF);
		int[] c = counts.computeIfAbsent(pl.getUUID(), k -> new int[] {0, now});
		if (now - c[1] > forgetAfter.getInt() * 20) c[0] = 0; // it's been a while: a fresh fight
		c[0]++;
		c[1] = now;
		String color = me ? "\u00a7c" : Friends.is(pl) ? "\u00a7a" : "\u00a7e";
		Commands.say(color + pl.getName().getString() + "\u00a7f popped a totem \u00a77(" + c[0] + ")");
	}

	@Override
	protected void onEnable() {
		counts.clear();
	}

	@Override
	public void onWorldLeave() {
		counts.clear();
	}
}
