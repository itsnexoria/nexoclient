package net.nexoria.client.modules;

import net.minecraft.client.gui.GuiGraphics;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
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
public class PopCounter extends Module implements PacketListener, Renderable {
	private static final byte TOTEM_EVENT = 35;

	private final BoolSetting self = bool("Include Yourself", true);
	private final BoolSetting others = bool("Include Others", true);
	private final BoolSetting onlyFriendsAndFoes = bool("Skip Players Far Away", true);
	private final NumberSetting maxDistance = num("Max Distance", 64, 8, 256, 8);
	private final NumberSetting forgetAfter = num("Forget Count After (sec)", 120, 10, 900, 10);

	private final BoolSetting hud = bool("Show On Screen List", true);
	private final NumberSetting hudSeconds = num("List Shows Pops For (sec)", 20, 5, 120, 5);

	private final Map<UUID, int[]> counts = new HashMap<>(); // {pops, last tick}
	private final Map<UUID, String> names = new HashMap<>();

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

	private void prune(int now) {
		counts.entrySet().removeIf(e -> now - e.getValue()[1] > forgetAfter.getInt() * 20 * 4);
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
		prune(now);
		names.put(pl.getUUID(), pl.getName().getString());
		int[] c = counts.computeIfAbsent(pl.getUUID(), k -> new int[] {0, now});
		if (now - c[1] > forgetAfter.getInt() * 20) c[0] = 0; // it's been a while: a fresh fight
		c[0]++;
		c[1] = now;
		String color = me ? "\u00a7c" : Friends.is(pl) ? "\u00a7a" : "\u00a7e";
		Commands.say(color + pl.getName().getString() + "\u00a7f popped a totem \u00a77(" + c[0] + ")");
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		if (!hud.get() || mc.level == null) return;
		int now = (int) (mc.level.getGameTime() & 0x7FFFFFFF);
		int y = 44;
		for (Map.Entry<UUID, int[]> e : counts.entrySet()) {
			int age = now - e.getValue()[1];
			if (age > hudSeconds.getInt() * 20) continue;
			String line = names.getOrDefault(e.getKey(), "?") + "  x" + e.getValue()[0] + "  " + (age / 20) + "s";
			int w = mc.font.width(line) + 10;
			int x = Projector.width() - w - 6;
			Draw.round(g, x, y, w, 12, 3, 0xA0101018);
			g.drawString(mc.font, line, x + 5, y + 2, 0xFFFFD27A, true);
			y += 14;
		}
	}

	@Override
	protected void onEnable() {
		counts.clear();
		names.clear();
	}

	@Override
	public void onWorldLeave() {
		names.clear();
		counts.clear();
	}
}
