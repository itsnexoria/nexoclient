package net.nexoria.client.modules;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.PacketListener;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class AutoFish extends Module implements PacketListener {
	private final NumberSetting minReel = num("Reel Delay Min (ticks)", 0, 0, 20, 1);
	private final NumberSetting maxReel = num("Reel Delay Max (ticks)", 3, 0, 20, 1);
	private final NumberSetting recastDelay = num("Recast Delay (ticks)", 14, 5, 100, 1);
	private final NumberSetting recastJitter = num("Recast Jitter (ticks)", 4, 0, 20, 1);
	private final BoolSetting autoRecast = bool("Auto Recast", true);
	private final NumberSetting maxWait = num("Recast If No Bite (sec, 0 = never)", 0, 0, 120, 5);
	private final BoolSetting pauseScreens = bool("Pause In Screens", true);
	private volatile boolean bite;
	private int reel = -1;
	private int recast = -1;
	private int idle;

	public AutoFish() {
		super("AutoFish", "Automatically reels in and recasts your fishing rod.", Category.PLAYER);
	}

	@Override
	public boolean onReceive(Packet<?> packet) {
		if (packet instanceof ClientboundSoundPacket s && SoundEvents.FISHING_BOBBER_SPLASH.equals(s.getSound().value())) {
			FishingHook hook = mc.player == null ? null : mc.player.fishing;
			if (hook != null && hook.distanceToSqr(s.getX(), s.getY(), s.getZ()) < 9.0) bite = true;
		}
		return true;
	}

	@Override
	public void onTick() {
		if (mc.gameMode == null) return;
		if (pauseScreens.get() && mc.screen != null) return;
		boolean rod = mc.player.getMainHandItem().is(Items.FISHING_ROD);

		if (bite) {
			bite = false;
			// a person needs a moment to react to the splash
			if (rod && reel < 0) reel = Humanize.between(minReel.getInt(), maxReel.getInt());
		}
		if (reel >= 0 && reel-- == 0) {
			reel = -1;
			if (rod) {
				useRod();
				recast = autoRecast.get() ? recastDelay.getInt() + (recastJitter.getInt() > 0 ? Humanize.between(0, recastJitter.getInt()) : 0) : -1;
			}
		}
		if (recast > 0 && --recast == 0) {
			if (rod && mc.player.fishing == null) useRod();
			recast = -1;
		}

		// safety net: nothing bit for a long time, so reel in and cast again
		if (mc.player.fishing != null) idle++;
		else idle = 0;
		if (maxWait.getInt() > 0 && idle > maxWait.getInt() * 20 && rod && reel < 0) {
			idle = 0;
			useRod();
			recast = recastDelay.getInt();
		}
	}

	private void useRod() {
		mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
		mc.player.swing(InteractionHand.MAIN_HAND);
	}

	@Override
	protected void onDisable() {
		bite = false;
		reel = -1;
		recast = -1;
		idle = 0;
	}

	@Override
	public void onWorldLeave() {
		bite = false;
		reel = -1;
		recast = -1;
		idle = 0;
	}
}
