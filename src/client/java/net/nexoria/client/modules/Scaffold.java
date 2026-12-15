package net.nexoria.client.modules;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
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
		int slot = -1;
		for (int i = 0; i < 9; i++) {
			ItemStack s = inv.getItem(i);
			if (!s.isEmpty() && s.getItem() instanceof BlockItem) {
				slot = i;
				break;
			}
		}
		if (slot == -1) return;

		for (Direction d : Direction.values()) {
			BlockPos neighbor = below.relative(d);
			if (mc.level.getBlockState(neighbor).canBeReplaced()) continue;

			Direction face = d.getOpposite();
			Vec3 hitPos = Vec3.atCenterOf(neighbor).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
			BlockHitResult hit = new BlockHitResult(hitPos, face, neighbor, false);

			int prev = inv.getSelectedSlot();
			inv.setSelectedSlot(slot);
			mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, hit);
			p.swing(InteractionHand.MAIN_HAND);
			inv.setSelectedSlot(prev);
			return;
		}
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		if (!counter.get()) return;
		Inventory inv = mc.player.getInventory();
		int total = 0;
		for (int i = 0; i < 9; i++) {
			ItemStack s = inv.getItem(i);
			if (!s.isEmpty() && s.getItem() instanceof BlockItem) total += s.getCount();
		}
		String text = total + " blocks";
		int x = Projector.width() / 2 - mc.font.width(text) / 2;
		int y = Projector.height() / 2 + 14;
		g.drawString(mc.font, text, x, y, total < 16 ? 0xFFFF5566 : 0xFFFFFFFF, true);
	}
}
