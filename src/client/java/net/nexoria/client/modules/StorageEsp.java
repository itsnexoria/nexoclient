package net.nexoria.client.modules;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class StorageEsp extends Module implements Renderable {
	private record Entry(BlockPos pos, int color) {}

	private final BoolSetting chests = bool("Chests/Barrels", true);
	private final BoolSetting trapped = bool("Trapped Chests", true);
	private final BoolSetting shulkers = bool("Shulkers", true);
	private final BoolSetting ender = bool("Ender Chests", true);
	private final BoolSetting spawners = bool("Spawners", true);
	private final BoolSetting hoppers = bool("Hoppers", false);
	private final BoolSetting furnaces = bool("Furnaces", false);
	private final BoolSetting dispensers = bool("Dispensers/Droppers", false);
	private final BoolSetting brewing = bool("Brewing Stands", false);
	private final BoolSetting beacons = bool("Beacons", false);
	private final BoolSetting pots = bool("Decorated Pots", false);
	private final BoolSetting signs = bool("Signs", false);
	private final BoolSetting filled = bool("Filled Boxes", false);
	private final NumberSetting chunks = num("Chunk Range", 5, 1, 32, 1);
	private final NumberSetting scanEvery = num("Scan Interval (ticks)", 20, 2, 200, 1);
	private final NumberSetting maxBoxes = num("Max Boxes", 300, 20, 2000, 20);
	private final NumberSetting drawDistance = num("Draw Distance (0 = all)", 0, 0, 512, 16);

	private final List<Entry> found = new ArrayList<>();
	private final double[] rect = new double[4];
	private int timer;

	public StorageEsp() {
		super("StorageEsp", "Boxes around storage blocks and spawners, through walls.", Category.RENDER);
	}

	@Override
	public void onTick() {
		if (timer-- > 0) return;
		timer = scanEvery.getInt();

		List<Entry> next = new ArrayList<>();
		int radius = chunks.getInt();
		for (ChunkPos cp : (Iterable<ChunkPos>) ChunkPos.rangeClosed(mc.player.chunkPosition(), radius)::iterator) {
			if (!mc.level.hasChunk(cp.x, cp.z)) continue;
			LevelChunk chunk = mc.level.getChunk(cp.x, cp.z);
			if (chunk == null) continue;
			for (BlockEntity be : chunk.getBlockEntities().values()) {
				int color = colorOf(be);
				if (color != 0 && next.size() < maxBoxes.getInt()) next.add(new Entry(be.getBlockPos(), color));
			}
		}
		found.clear();
		found.addAll(next);
	}

	private int colorOf(BlockEntity be) {
		if (be instanceof TrappedChestBlockEntity) return trapped.get() ? 0xFFFF6B3D : 0;
		if (be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity) return chests.get() ? 0xFFFFA928 : 0;
		if (be instanceof ShulkerBoxBlockEntity) return shulkers.get() ? 0xFFB06BFF : 0;
		if (be instanceof EnderChestBlockEntity) return ender.get() ? 0xFF6B4DFF : 0;
		if (be instanceof SpawnerBlockEntity) return spawners.get() ? 0xFFFF5566 : 0;
		if (be instanceof HopperBlockEntity) return hoppers.get() ? 0xFF9AA0A6 : 0;
		if (be instanceof AbstractFurnaceBlockEntity) return furnaces.get() ? 0xFFE8743B : 0;
		if (be instanceof DispenserBlockEntity) return dispensers.get() ? 0xFF7A7A8C : 0;
		if (be instanceof BrewingStandBlockEntity) return brewing.get() ? 0xFF55D0A0 : 0;
		if (be instanceof BeaconBlockEntity) return beacons.get() ? 0xFF55FFFF : 0;
		if (be instanceof DecoratedPotBlockEntity) return pots.get() ? 0xFFC9835A : 0;
		if (be instanceof SignBlockEntity) return signs.get() ? 0xFFD9C27A : 0;
		return 0;
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		double dd = drawDistance.get() * drawDistance.get();
		for (Entry e : found) {
			BlockPos p = e.pos();
			if (dd > 0 && p.distSqr(mc.player.blockPosition()) > dd) continue;
			if (!Projector.projectBox(new AABB(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1), rect)) continue;
			int x1 = (int) rect[0];
			int y1 = (int) rect[1];
			int x2 = (int) rect[2];
			int y2 = (int) rect[3];
			if (x2 - x1 < 2 || y2 - y1 < 2) continue;
			if (filled.get()) g.fill(x1, y1, x2, y2, (0x28 << 24) | (e.color() & 0xFFFFFF));
			Draw.outline(g, x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xC0000000);
			Draw.outline(g, x1, y1, x2, y2, e.color());
		}
	}

	@Override
	public void onWorldLeave() {
		found.clear();
	}
}
