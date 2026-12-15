package net.nexoria.client.modules;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Placer;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.setting.BoolSetting;

public class Scaffold extends Module implements Renderable {
	private final BoolSetting tower = bool("Tower", true);
	private final BoolSetting safeWalk = bool("Safe Walk", true);
	private final BoolSetting counter = bool("Block Counter", true);

	public Scaffold() {
		super("Scaffold", "Places blocks under your feet. Hold Space to tower upward.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null) return;

		if (safeWalk.get()) SafeWalk.stopAtEdge(p);

		if (tower.get() && mc.options.keyJump.isDown() && p.onGround()) {
			boolean moving = mc.options.keyUp.isDown() || mc.options.keyDown.isDown() || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown();
			if (!moving) {
				p.setDeltaMovement(0, 0.42, 0);
			}
		}

		BlockPos below = BlockPos.containing(p.getX(), p.getY() - 1.0, p.getZ());
		if (!mc.level.getBlockState(below).canBeReplaced()) return;

		Inventory inv = p.getInventory();
		int slot = findBlockSlot(inv, below);
		if (slot == -1) return;

		// 1) directly under the feet, 2) next to it so the bridge can grow sideways / diagonally
		if (Placer.place(below, slot)) return;
		for (Direction d : Direction.values()) {
			if (d == Direction.UP) continue;
			if (Placer.place(below.relative(d), slot)) return;
		}
	}

	/** Prefers the block already in hand, then the first usable hotbar block. */
	private static int findBlockSlot(Inventory inv, BlockPos below) {
		int sel = inv.getSelectedSlot();
		if (usable(inv.getItem(sel), below)) return sel;
		for (int i = 0; i < 9; i++) {
			if (usable(inv.getItem(i), below)) return i;
		}
		return -1;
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
