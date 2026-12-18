package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Placer;
import net.nexoria.client.core.Targets;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/** Drops cobwebs on the nearest player so they can't move. Needs cobwebs in your hotbar. */
public class AutoWeb extends Module {
	private final NumberSetting range = num("Range", 4.5, 2.0, 6.0, 0.5);
	private final NumberSetting targetRange = num("Target Range", 6, 2, 16, 1);
	private final ModeSetting where = mode("Place At", "Both", "Feet", "Head", "Both");
	private final NumberSetting minSelf = num("Min Self Distance", 1.5, 0.0, 6.0, 0.5);
	private final NumberSetting delay = num("Delay (ticks)", 2, 0, 20, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private int timer;

	public AutoWeb() {
		super("AutoWeb", "Places cobwebs on the nearest player's feet and head.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null) return;
		if (timer > 0) {
			timer--;
			return;
		}
		Player t = Targets.nearestPlayer(targetRange.get());
		if (t == null) return;
		int slot = Placer.findHotbar(s -> s.is(Items.COBWEB));
		if (slot == -1) return;

		BlockPos feet = t.blockPosition();
		Vec3 eye = p.getEyePosition();
		// feet first: the head web needs the feet web to stand against
		if (!where.is("Head") && tryPlace(p, feet, slot, eye)) return;
		if (!where.is("Feet")) tryPlace(p, feet.above(), slot, eye);
	}

	private boolean tryPlace(LocalPlayer p, BlockPos pos, int slot, Vec3 eye) {
		if (!mc.level.getBlockState(pos).canBeReplaced()) return false;
		Vec3 c = Vec3.atCenterOf(pos);
		if (c.distanceToSqr(eye) > range.get() * range.get()) return false;
		if (c.distanceToSqr(p.position()) < minSelf.get() * minSelf.get()) return false;
		if (!Placer.place(pos, slot)) return false;
		timer = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);
		return true;
	}
}
