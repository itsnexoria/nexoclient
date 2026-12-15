package net.nexoria.client.modules;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.PacketListener;
import net.nexoria.client.setting.NumberSetting;

/** Reels in when the bobber splashes, then recasts. Hold a fishing rod. */
public class AutoFish extends Module implements PacketListener {
	private final NumberSetting recastDelay = num("Recast Delay (ticks)", 14, 5, 60, 1);
	private volatile boolean bite;
	private int recast = -1;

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
		boolean rod = mc.player.getMainHandItem().is(Items.FISHING_ROD);

		if (bite) {
			bite = false;
			if (rod) {
				mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
				mc.player.swing(InteractionHand.MAIN_HAND);
				recast = recastDelay.getInt();
			}
		}
		if (recast > 0 && --recast == 0) {
			if (rod && mc.player.fishing == null) {
				mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
				mc.player.swing(InteractionHand.MAIN_HAND);
			}
			recast = -1;
		}
	}

	@Override
	protected void onDisable() {
		bite = false;
		recast = -1;
	}
}
