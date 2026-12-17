package net.nexoria.client.modules;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Placer;
import net.nexoria.client.core.Targets;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Places TNT around the nearest player and lights it with flint and steel or a fire charge. Chaos mode. */
public class TntAura extends Module {
	private final NumberSetting range = num("Range", 4.5, 2.0, 6.0, 0.5);
	private final NumberSetting targetRange = num("Target Range", 8, 3, 20, 1);
	private final NumberSetting count = num("TNT Blocks", 3, 1, 10, 1);
	private final NumberSetting minSelf = num("Min Self Distance", 6.0, 3.0, 15.0, 0.5);
	private final NumberSetting delay = num("Delay (ticks)", 3, 0, 20, 1);
	private final BoolSetting ignite = bool("Ignite", true);
	private int timer;

	public TntAura() {
		super("TntAura", "Places TNT next to the nearest player and lights it. Needs TNT and flint & steel (or a fire charge) in your hotbar.", Category.COMBAT);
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
		Vec3 eye = p.getEyePosition();
		double r = range.get();

		// light TNT that is already placed near the target, but only from a safe distance
		List<BlockPos> tnt = new ArrayList<>();
		BlockPos tp = t.blockPosition();
		AABB zone = new AABB(tp).inflate(4);
		for (int x = (int) zone.minX; x <= (int) zone.maxX; x++) {
			for (int y = (int) zone.minY; y <= (int) zone.maxY; y++) {
				for (int z = (int) zone.minZ; z <= (int) zone.maxZ; z++) {
					BlockPos pos = new BlockPos(x, y, z);
					if (mc.level.getBlockState(pos).is(Blocks.TNT)) tnt.add(pos);
				}
			}
		}
		if (ignite.get() && !tnt.isEmpty()) {
			int lighter = Placer.findHotbar(s -> s.is(Items.FLINT_AND_STEEL) || s.is(Items.FIRE_CHARGE));
			if (lighter != -1) {
				for (BlockPos pos : tnt) {
					Vec3 c = Vec3.atCenterOf(pos);
					if (c.distanceToSqr(eye) > r * r || c.distanceToSqr(p.position()) < minSelf.get() * minSelf.get()) continue;
					p.getInventory().setSelectedSlot(lighter);
					mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, new BlockHitResult(c, Direction.UP, pos, false));
					p.swing(InteractionHand.MAIN_HAND);
					timer = delay.getInt();
					return;
				}
			}
		}

		if (tnt.size() >= count.getInt()) return;
		int slot = Placer.findHotbar(s -> s.is(Items.TNT));
		if (slot == -1) return;
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos pos = tp.relative(d);
			Vec3 c = Vec3.atCenterOf(pos);
			if (c.distanceToSqr(eye) > r * r || c.distanceToSqr(p.position()) < minSelf.get() * minSelf.get()) continue;
			if (Placer.place(pos, slot)) {
				timer = delay.getInt();
				return;
			}
		}
	}
}
