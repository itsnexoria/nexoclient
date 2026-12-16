package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class Criticals extends Module {
	private static Criticals instance;

	private final ModeSetting mode = mode("Mode", "Packet", "Packet", "Tiny", "NCP");
	private final NumberSetting chance = num("Chance %", 100, 0, 100, 5);
	private final NumberSetting minDelay = num("Min Delay (ticks)", 0, 0, 20, 1);
	private final BoolSetting onlySprint = bool("Skip While Sprinting", false);
	private final BoolSetting skipEffects = bool("Skip While Blind", true);

	private long lastTick = -100;

	public Criticals() {
		super("Criticals", "Your hits count as critical hits (used by KillAura, TriggerBot and AutoClicker).", Category.COMBAT);
		instance = this;
	}

	/** Called right before an attack. Does nothing unless the module is on. */
	public static void tryCrit(LocalPlayer p) {
		Criticals c = instance;
		if (c == null || !c.isEnabled()) return;
		if (!p.onGround() || p.isInWater() || p.isInLava() || p.onClimbable() || p.isPassenger()) return;
		if (c.onlySprint.get() && p.isSprinting()) return;
		if (c.skipEffects.get() && p.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)) return;
		long now = mc.level != null ? mc.level.getGameTime() : 0;
		if (now - c.lastTick < c.minDelay.getInt()) return;
		if (!Humanize.chance(c.chance.get())) return;
		c.lastTick = now;

		if (c.mode.is("Tiny")) {
			send(p, 0.011, true);
			send(p, 0.0, false);
		} else if (c.mode.is("NCP")) {
			send(p, 0.11, true);
			send(p, 0.0, false);
		} else {
			send(p, 0.0625, true);
			send(p, 0.0, false);
		}
	}

	private static void send(LocalPlayer p, double offset, boolean onGround) {
		p.connection.send(new ServerboundMovePlayerPacket.Pos(p.getX(), p.getY() + offset, p.getZ(), onGround, p.horizontalCollision));
	}
}
