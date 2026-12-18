package net.nexoria.client.modules;

import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.nexoria.client.core.BlockLists;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Highlights the blocks you chose with ".search add <block>" through walls, without hiding anything else.
 * Chunks are scanned a few per tick, so even a big range doesn't cause a lag spike.
 */
public class BlockSearch extends Module implements Renderable {
	private record Hit(BlockPos pos, int color) {}

	private static BlockSearch instance;

	private final NumberSetting range = num("Range (chunks)", 4, 1, 12, 1);
	private final NumberSetting maxResults = num("Max Results", 500, 50, 5000, 50);
	private final NumberSetting chunksPerTick = num("Chunks/Tick", 4, 1, 16, 1);
	private final NumberSetting rescan = num("Rescan Every (ticks)", 60, 5, 400, 5);
	private final NumberSetting moveThreshold = num("Skip Rescans Until You Move (blocks)", 6, 0, 64, 1);
	private final ModeSetting style = mode("Style", "Outline", "Outline", "Filled");
	private final ModeSetting colors = mode("Color", "By Block", "By Block", "Accent");
	private final BoolSetting exposedOnly = bool("Exposed Only", false);
	private final BoolSetting tracers = bool("Tracers", false);
	private final BoolSetting showCount = bool("Show Count", true);

	private volatile List<Hit> found = new ArrayList<>();
	private final List<ChunkPos> pending = new ArrayList<>();
	private List<Hit> building = new ArrayList<>();
	private int cooldown;
	private Vec3 lastScanPos;
	private int skipped;
	private boolean forceRescan;
	private final double[] rect = new double[4];
	private final double[] pt3 = new double[3];

	public BlockSearch() {
		super("BlockSearch", "Highlights the blocks you pick with .search add <block> through walls.", Category.RENDER);
		instance = this;
	}

	/** Called when the .search list changes. */
	public static void refresh() {
		if (instance != null) instance.forceRescan = true;
	}

	@Override
	public void onTick() {
		Set<Block> wanted = BlockLists.get(BlockLists.SEARCH);
		if (wanted.isEmpty()) {
			found = new ArrayList<>();
			pending.clear();
			return;
		}

		if (pending.isEmpty()) {
			if (forceRescan) {
				forceRescan = false;
				cooldown = 0;
			}
			if (cooldown-- > 0) return;
			cooldown = rescan.getInt();
			// standing still? the blocks around you haven't changed much, so don't redo the whole scan every time
			boolean still = lastScanPos != null && moveThreshold.getInt() > 0
				&& mc.player.position().distanceToSqr(lastScanPos) < moveThreshold.get() * moveThreshold.get();
			if (still && !forceRescan && ++skipped < 6) return;
			skipped = 0;
			lastScanPos = mc.player.position();
			building = new ArrayList<>();
			ChunkPos me = mc.player.chunkPosition();
			for (ChunkPos cp : (Iterable<ChunkPos>) ChunkPos.rangeClosed(me, range.getInt())::iterator) pending.add(cp);
			pending.sort((a, b) -> Integer.compare(dist2(a, me), dist2(b, me))); // nearest chunks first
		}

		int budget = chunksPerTick.getInt();
		while (budget-- > 0 && !pending.isEmpty()) scanChunk(pending.remove(0), wanted);
		if (pending.isEmpty()) found = building; // publish a finished scan in one go, so results never flicker
	}

	private static int dist2(ChunkPos a, ChunkPos b) {
		int dx = a.x - b.x;
		int dz = a.z - b.z;
		return dx * dx + dz * dz;
	}

	private void scanChunk(ChunkPos cp, Set<Block> wanted) {
		if (!mc.level.hasChunk(cp.x, cp.z)) return;
		LevelChunk chunk = mc.level.getChunk(cp.x, cp.z);
		if (chunk == null) return;
		LevelChunkSection[] sections = chunk.getSections();
		for (int i = 0; i < sections.length; i++) {
			LevelChunkSection sec = sections[i];
			// the section's palette tells us cheaply whether any of our blocks can be in it at all
			if (sec == null || sec.hasOnlyAir() || !sec.maybeHas(s -> wanted.contains(s.getBlock()))) continue;
			int baseY = (chunk.getMinSectionY() + i) << 4;
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						BlockState st = sec.getBlockState(x, y, z);
						if (!wanted.contains(st.getBlock())) continue;
						BlockPos pos = new BlockPos(cp.getMinBlockX() + x, baseY + y, cp.getMinBlockZ() + z);
						if (exposedOnly.get() && !exposed(pos)) continue;
						if (building.size() >= maxResults.getInt()) return;
						building.add(new Hit(pos, colorOf(st.getBlock())));
					}
				}
			}
		}
	}

	private boolean exposed(BlockPos pos) {
		for (Direction d : Direction.values()) {
			if (!mc.level.getBlockState(pos.relative(d)).isSolidRender()) return true;
		}
		return false;
	}

	private int colorOf(Block b) {
		if (colors.is("Accent")) return 0xFF000000 | (net.nexoria.client.gui.Theme.accent() & 0xFFFFFF);
		int h = BuiltInRegistries.BLOCK.getKey(b).hashCode() * 0x9E3779B1;
		return 0xFF000000 | (Mth.hsvToRgb(((h >>> 8) & 0xFFFF) / 65535f, 0.7f, 1f) & 0xFFFFFF);
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		List<Hit> list = found;
		if (BlockLists.get(BlockLists.SEARCH).isEmpty()) {
			g.drawString(mc.font, "BlockSearch: no blocks chosen. Use .search add <block>", 6, Projector.height() - 20, 0xFFFFAA55, true);
			return;
		}
		float sx = Projector.width() / 2f;
		float sy = Projector.height();
		for (Hit h : list) {
			BlockPos p = h.pos();
			if (!Projector.projectBox(new AABB(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1), rect)) continue;
			int x1 = (int) rect[0];
			int y1 = (int) rect[1];
			int x2 = (int) rect[2];
			int y2 = (int) rect[3];
			if (x2 - x1 < 2 || y2 - y1 < 2) continue;
			if (style.is("Filled")) g.fill(x1, y1, x2, y2, (0x30 << 24) | (h.color() & 0xFFFFFF));
			Draw.outline(g, x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xC0000000);
			Draw.outline(g, x1, y1, x2, y2, h.color());
			if (tracers.get() && Projector.project(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, pt3)) {
				Draw.line(g, sx, sy, (float) pt3[0], (float) pt3[1], h.color(), 1);
			}
		}
		if (showCount.get()) g.drawString(mc.font, "BlockSearch: " + list.size() + " found", 6, Projector.height() - 20, 0xFFFFFFFF, true);
	}

	@Override
	protected void onDisable() {
		found = new ArrayList<>();
		pending.clear();
	}

	@Override
	public void onWorldLeave() {
		found = new ArrayList<>();
		pending.clear();
	}
}
