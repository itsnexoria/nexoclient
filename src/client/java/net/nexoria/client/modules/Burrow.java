package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Commands;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Placer;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Puts a block inside your own feet space. It sends the packets of a jump so the server lets the block go where you
 * stand, places it, then moves you back. Needs two free blocks above you.
 */
public class Burrow extends Module {
	private static final double[] JUMP = {0.41999998688698, 0.7531999805212, 1.00133597911214, 1.16610926093821};

	private final ModeSetting block = mode("Block", "Obsidian", "Obsidian", "Ender Chest", "Any Block");
	private final NumberSetting rubberband = num("Rubberband Offset", 1.2, -2.0, 5.0, 0.1);
	private final BoolSetting autoDisable = bool("Turn Off After", true);

	public Burrow() {
		super("Burrow", "Places a block inside your own space (jump packets, place, then move back). Needs obsidian or an ender chest.", Category.COMBAT);
	}

	private BlockPos done; // spot we already burrowed into, so it isn't repeated every tick

	@Override
	protected void onEnable() {
		done = null;
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null) return;
		if (!p.onGround()) return;

		BlockPos feet = p.blockPosition();
		if (feet.equals(done) || !mc.level.getBlockState(feet).canBeReplaced()) return; // already in a block, or tried here
		if (!mc.level.getBlockState(feet.above(2)).isAir() || !mc.level.getBlockState(feet.above(3)).isAir()) {
			Commands.say("\u00a7cBurrow needs free space above your head.");
			setEnabled(false);
			return;
		}
		int slot;
		if (block.is("Ender Chest")) slot = Placer.findHotbar(s -> s.is(Items.ENDER_CHEST));
		else if (block.is("Any Block")) slot = Placer.findHotbar(s -> s.getItem() instanceof BlockItem);
		else slot = Placer.findHotbar(s -> s.is(Items.OBSIDIAN));
		if (slot == -1) {
			Commands.say("\u00a7cBurrow: no suitable block in your hotbar.");
			setEnabled(false);
			return;
		}

		double x = p.getX();
		double y = p.getY();
		double z = p.getZ();
		for (double step : JUMP) p.connection.send(new ServerboundMovePlayerPacket.Pos(x, y + step, z, false, p.horizontalCollision));
		Placer.place(feet, slot);
		done = feet;
		// finish with a packet at a different height so the server pulls you into the block's space
		p.connection.send(new ServerboundMovePlayerPacket.Pos(x, y + rubberband.get(), z, false, p.horizontalCollision));
		if (autoDisable.get()) setEnabled(false);
	}
}
