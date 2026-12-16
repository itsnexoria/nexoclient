package net.nexoria.client.modules;

import java.util.concurrent.ConcurrentLinkedQueue;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Events;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.PacketListener;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Holds your movement packets back while enabled, then sends them all at once when you turn it off. */
public class Blink extends Module implements PacketListener {
	private final ConcurrentLinkedQueue<Packet<?>> queue = new ConcurrentLinkedQueue<>();
	private final NumberSetting maxSeconds = num("Max Seconds", 5, 1, 120, 1);
	private final NumberSetting pulse = num("Pulse (ticks, 0 = off)", 0, 0, 100, 1);
	private final BoolSetting stopOnHurt = bool("Release When Hurt", false);
	private int ticks;

	public Blink() {
		super("Blink", "Your movement is held back, then released all at once when you disable it.", Category.MOVEMENT);
	}

	@Override
	public boolean onSend(Packet<?> packet) {
		if (packet instanceof ServerboundMovePlayerPacket) {
			queue.add(packet);
			return false;
		}
		return true;
	}

	@Override
	public void onTick() {
		if (stopOnHurt.get() && mc.player.hurtTime > 0) {
			setEnabled(false);
			return;
		}
		// pulse mode: let the held movement out in bursts and keep blinking, which looks like lag instead of a freeze
		if (pulse.getInt() > 0 && ticks > 0 && ticks % pulse.getInt() == 0) flush();
		if (++ticks > maxSeconds.getInt() * 20) setEnabled(false); // auto-release
	}

	@Override
	protected void onEnable() {
		ticks = 0;
		queue.clear();
	}

	/** Held packets belong to the old world/server: never replay them on a new connection. */
	@Override
	public void onWorldLeave() {
		queue.clear();
		ticks = 0;
		if (isEnabled()) setEnabled(false);
	}

	@Override
	protected void onDisable() {
		flush();
	}

	private void flush() {
		Packet<?> p;
		while ((p = queue.poll()) != null) Events.sendRaw(p);
	}
}
