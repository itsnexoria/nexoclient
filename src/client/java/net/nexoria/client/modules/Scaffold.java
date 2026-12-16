package net.nexoria.client.modules;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Move;
import net.nexoria.client.core.Placer;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class Scaffold extends Module implements Renderable {
	private final BoolSetting tower = bool("Tower", true);
	private final NumberSetting towerSpeed = num("Tower Speed", 0.42, 0.2, 1.0, 0.02);
	private final BoolSetting towerMoving = bool("Tower While Moving", false);
	private final BoolSetting safeWalk = bool("Safe Walk", true);
	private final BoolSetting counter = bool("Block Counter", true);
	private final ModeSetting pick = mode("Block Pick", "Selected", "Selected", "Largest Stack", "First");
	private final NumberSetting expand = num("Expand", 0, 0, 6, 1);
	private final BoolSetting sameY = bool("Keep Same Height", false);
	private final NumberSetting delay = num("Delay (ticks)", 0, 0, 10, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final BoolSetting noSprint = bool("Stop Sprinting", false);

	private int wait;
	private int baseY = Integer.MIN_VALUE;

	public Scaffold() {
		super("Scaffold", "Places blocks under your feet. Hold Space to tower upward.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null) return;

		if (safeWalk.get()) SafeWalk.stopAtEdge(p);
		if (noSprint.get() && p.isSprinting()) p.setSprinting(false);

		if (tower.get() && mc.options.keyJump.isDown() && p.onGround() && (towerMoving.get() || !Move.moving())) {
			Vec3 v = p.getDeltaMovement();
			p.setDeltaMovement(v.x, towerSpeed.get(), v.z);
		}
		if (wait > 0) {
			wait--;
			return;
		}

		// where to place: under you, or a few blocks ahead in the direction you're walking
		double bx = p.getX();
		double bz = p.getZ();
		if (expand.getInt() > 0) {
			double[] d = Move.direction(p);
			if (d != null) {
				bx += d[0] * expand.getInt();
				bz += d[1] * expand.getInt();
			}
		}
		int by = BlockPos.containing(p.getX(), p.getY() - 1.0, p.getZ()).getY();
		if (sameY.get()) {
			// stay on the height you started at, unless you jump (then re-anchor)
			if (baseY == Integer.MIN_VALUE || mc.options.keyJump.isDown()) baseY = by;
			by = baseY;
		}
		BlockPos below = new BlockPos(Mth.floor(bx), by, Mth.floor(bz));
		if (!mc.level.getBlockState(below).canBeReplaced()) return;

		int slot = findBlockSlot(p.getInventory(), below);
		if (slot == -1) return;

		// 1) directly under the feet, 2) next to it so the bridge can grow sideways / diagonally
		boolean placed = Placer.place(below, slot);
		if (!placed) {
			for (Direction d : Direction.values()) {
				if (d == Direction.UP) continue;
				if (Placer.place(below.relative(d), slot)) {
					placed = true;
					break;
				}
			}
		}
		if (placed) wait = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);
	}

	private int findBlockSlot(Inventory inv, BlockPos below) {
		int sel = inv.getSelectedSlot();
		if (pick.is("Selected") && usable(inv.getItem(sel), below)) return sel;
		int best = -1;
		int bestCount = -1;
		for (int i = 0; i < 9; i++) {
			ItemStack s = inv.getItem(i);
			if (!usable(s, below)) continue;
			if (pick.is("Largest Stack")) {
				if (s.getCount() > bestCount) {
					bestCount = s.getCount();
					best = i;
				}
			} else {
				return i;
			}
		}
		return best;
	}

	/** Only solid full blocks: no chests, TNT, slabs, torches, or sand/gravel that would just fall into the void. */
	private static boolean usable(ItemStack s, BlockPos below) {
		if (s.isEmpty() || !(s.getItem() instanceof BlockItem bi)) return false;
		Block b = bi.getBlock();
		if (b instanceof BaseEntityBlock || b instanceof TntBlock) return false;
		BlockState st = b.defaultBlockState();
		if (!st.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) return false;
		return !(b instanceof FallingBlock && below != null && FallingBlock.isFree(mc.level.getBlockState(below.below())));
	}

	@Override
	protected void onDisable() {
		baseY = Integer.MIN_VALUE;
		wait = 0;
	}

	@Override
	public void onWorldLeave() {
		baseY = Integer.MIN_VALUE;
		wait = 0;
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		if (!counter.get()) return;
		Inventory inv = mc.player.getInventory();
		int total = 0;
		for (int i = 0; i < 9; i++) {
			ItemStack s = inv.getItem(i);
			if (usable(s, null)) total += s.getCount();
		}
		String text = total + " blocks";
		int x = Projector.width() / 2 - mc.font.width(text) / 2;
		int y = Projector.height() / 2 + 14;
		g.drawString(mc.font, text, x, y, total < 16 ? 0xFFFF5566 : 0xFFFFFFFF, true);
	}
}
