package net.nexoria.client.core;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import net.minecraft.world.level.block.Block;

/**
 * Reads building files: Sponge schematics (.schem, v2 and v3), Litematica (.litematic) and vanilla structures (.nbt).
 * It has its own small NBT reader, so it doesn't depend on any game classes for parsing.
 * Only the block TYPE is kept; rotation and other block properties are ignored.
 */
public final class Schematic {
	public record Entry(int x, int y, int z, Block block) {}

	// Limits, because these files come from strangers: a tiny file must not be able to freeze or crash the game.
	private static final long MAX_FILE_BYTES = 16L * 1024 * 1024;
	private static final long MAX_UNPACKED_BYTES = 64L * 1024 * 1024;
	private static final int MAX_DIMENSION = 512;
	private static final long MAX_VOLUME = 8_000_000L;
	private static final int MAX_BLOCKS = 500_000;
	private static final int MAX_DEPTH = 32;
	private static final int MAX_ELEMENTS = 8_000_000;

	public final String name;
	public final List<Entry> blocks = new ArrayList<>();
	public int sizeX;
	public int sizeY;
	public int sizeZ;

	private Schematic(String name) {
		this.name = name;
	}

	// ---------------------------------------------------------------- loading

	public static Schematic load(Path file) throws IOException {
		if (Files.size(file) > MAX_FILE_BYTES) throw new IOException("File is too large (limit 16 MB)");
		try {
			return parse(file);
		} catch (RuntimeException e) {
			throw new IOException("Broken or unsupported schematic (" + e.getClass().getSimpleName() + ")", e);
		} catch (StackOverflowError e) {
			throw new IOException("Schematic is nested too deeply");
		}
	}

	@SuppressWarnings("unchecked")
	private static Schematic parse(Path file) throws IOException {
		Object root;
		try (InputStream raw = new BufferedInputStream(Files.newInputStream(file))) {
			raw.mark(4);
			int b1 = raw.read();
			int b2 = raw.read();
			raw.reset();
			InputStream in = (b1 == 0x1f && b2 == 0x8b) ? new GZIPInputStream(raw) : raw; // schematics are normally gzipped
			DataInputStream data = new DataInputStream(new Capped(in, MAX_UNPACKED_BYTES));
			int type = data.readUnsignedByte();
			if (type != 10) throw new IOException("Not an NBT file");
			data.readUTF();
			root = readPayload(data, 10, 0);
		}

		Map<String, Object> top = (Map<String, Object>) root;
		Schematic s = new Schematic(file.getFileName().toString());
		if (top.containsKey("Regions")) readLitematic(s, top);
		else if (top.containsKey("palette") && top.containsKey("blocks")) readStructure(s, top);
		else readSponge(s, top.containsKey("Schematic") ? (Map<String, Object>) top.get("Schematic") : top);
		if (s.blocks.isEmpty()) throw new IOException("No blocks found (unsupported or empty file)");
		return s;
	}

	/** Width, height and length, rejected if absurd. */
	private static long volume(int x, int y, int z) throws IOException {
		if (x <= 0 || y <= 0 || z <= 0 || x > MAX_DIMENSION || y > MAX_DIMENSION || z > MAX_DIMENSION) {
			throw new IOException("Unsupported size " + x + "x" + y + "x" + z + " (limit " + MAX_DIMENSION + " per side)");
		}
		long v = (long) x * y * z;
		if (v > MAX_VOLUME) throw new IOException("Schematic is too large (" + v + " cells, limit " + MAX_VOLUME + ")");
		return v;
	}

	private void add(int x, int y, int z, Block b) throws IOException {
		if (blocks.size() >= MAX_BLOCKS) throw new IOException("Too many blocks (limit " + MAX_BLOCKS + ")");
		blocks.add(new Entry(x, y, z, b));
	}

	@SuppressWarnings("unchecked")
	private static void readSponge(Schematic s, Map<String, Object> t) throws IOException {
		s.sizeX = ((Number) t.get("Width")).intValue();
		s.sizeY = ((Number) t.get("Height")).intValue();
		s.sizeZ = ((Number) t.get("Length")).intValue();
		Map<String, Object> paletteTag;
		byte[] data;
		if (t.containsKey("Blocks")) { // version 3
			Map<String, Object> bl = (Map<String, Object>) t.get("Blocks");
			paletteTag = (Map<String, Object>) bl.get("Palette");
			data = (byte[]) bl.get("Data");
		} else { // version 2
			paletteTag = (Map<String, Object>) t.get("Palette");
			data = (byte[]) t.get("BlockData");
		}
		if (paletteTag == null || data == null) throw new IOException("Unsupported schematic layout");

		Map<Integer, Block> palette = new HashMap<>();
		for (Map.Entry<String, Object> e : paletteTag.entrySet()) {
			String id = e.getKey();
			int br = id.indexOf('[');
			Block b = BlockLists.parse(br >= 0 ? id.substring(0, br) : id);
			if (b != null) palette.put(((Number) e.getValue()).intValue(), b);
		}

		int pos = 0;
		int index = 0;
		long total = volume(s.sizeX, s.sizeY, s.sizeZ);
		while (pos < data.length && index < total) {
			int value = 0;
			int shift = 0;
			while (true) { // variable-length integer
				if (pos >= data.length || shift > 28) throw new IOException("Damaged block data");
				int b = data[pos++] & 0xFF;
				value |= (b & 0x7F) << shift;
				if ((b & 0x80) == 0) break;
				shift += 7;
			}
			Block b = palette.get(value);
			if (b != null) {
				int x = index % s.sizeX;
				int z = (index / s.sizeX) % s.sizeZ;
				int y = index / (s.sizeX * s.sizeZ);
				s.add(x, y, z, b);
			}
			index++;
		}
	}

	@SuppressWarnings("unchecked")
	private static void readStructure(Schematic s, Map<String, Object> t) throws IOException {
		List<Object> size = (List<Object>) t.get("size");
		s.sizeX = ((Number) size.get(0)).intValue();
		s.sizeY = ((Number) size.get(1)).intValue();
		s.sizeZ = ((Number) size.get(2)).intValue();
		volume(s.sizeX, s.sizeY, s.sizeZ);
		List<Object> palette = (List<Object>) t.get("palette");
		List<Block> blocks = new ArrayList<>();
		for (Object o : palette) blocks.add(BlockLists.parse((String) ((Map<String, Object>) o).get("Name")));
		for (Object o : (List<Object>) t.get("blocks")) {
			Map<String, Object> e = (Map<String, Object>) o;
			List<Object> p = (List<Object>) e.get("pos");
			Block b = blocks.get(((Number) e.get("state")).intValue());
			if (b != null) s.add(((Number) p.get(0)).intValue(), ((Number) p.get(1)).intValue(), ((Number) p.get(2)).intValue(), b);
		}
	}

	@SuppressWarnings("unchecked")
	private static void readLitematic(Schematic s, Map<String, Object> t) throws IOException {
		Map<String, Object> regions = (Map<String, Object>) t.get("Regions");
		int minX = Integer.MAX_VALUE;
		int minY = Integer.MAX_VALUE;
		int minZ = Integer.MAX_VALUE;
		List<int[]> pending = new ArrayList<>(); // {x, y, z, blockIndexInList}
		List<Block> blockList = new ArrayList<>();

		for (Object ro : regions.values()) {
			Map<String, Object> r = (Map<String, Object>) ro;
			Map<String, Object> pos = (Map<String, Object>) r.get("Position");
			Map<String, Object> size = (Map<String, Object>) r.get("Size");
			int px = num(pos, "x");
			int py = num(pos, "y");
			int pz = num(pos, "z");
			int sx = num(size, "x");
			int sy = num(size, "y");
			int sz = num(size, "z");
			// a negative size means the region extends backwards from its position
			int ox = sx < 0 ? px + sx + 1 : px;
			int oy = sy < 0 ? py + sy + 1 : py;
			int oz = sz < 0 ? pz + sz + 1 : pz;
			sx = Math.abs(sx);
			sy = Math.abs(sy);
			sz = Math.abs(sz);
			minX = Math.min(minX, ox);
			minY = Math.min(minY, oy);
			minZ = Math.min(minZ, oz);

			List<Object> palette = (List<Object>) r.get("BlockStatePalette");
			long[] states = (long[]) r.get("BlockStates");
			if (palette == null || states == null) throw new IOException("Unsupported litematic layout");
			int[] paletteIndex = new int[palette.size()];
			for (int i = 0; i < palette.size(); i++) {
				Block b = BlockLists.parse((String) ((Map<String, Object>) palette.get(i)).get("Name"));
				paletteIndex[i] = -1;
				if (b != null) {
					paletteIndex[i] = blockList.size();
					blockList.add(b);
				}
			}

			int bits = Math.max(2, 32 - Integer.numberOfLeadingZeros(palette.size() - 1));
			long mask = (1L << bits) - 1;
			int total = (int) volume(sx, sy, sz);
			if (palette.isEmpty()) throw new IOException("Empty palette");
			if (states.length < (total * (long) bits + 63) / 64) throw new IOException("Damaged block data");
			for (int i = 0; i < total; i++) {
				long bitIndex = (long) i * bits;
				int start = (int) (bitIndex >> 6);
				int offset = (int) (bitIndex & 63);
				long value = (states[start] >>> offset) & mask;
				if (offset + bits > 64 && start + 1 < states.length) value |= (states[start + 1] << (64 - offset)) & mask;
				int idx = paletteIndex[(int) Math.min(value, paletteIndex.length - 1)];
				if (idx < 0) continue;
				int x = i % sx;
				int z = (i / sx) % sz;
				int y = i / (sx * sz);
				if (pending.size() >= MAX_BLOCKS) throw new IOException("Too many blocks (limit " + MAX_BLOCKS + ")");
				pending.add(new int[] {ox + x, oy + y, oz + z, idx});
			}
		}
		if (pending.isEmpty()) return;
		int maxX = 0;
		int maxY = 0;
		int maxZ = 0;
		for (int[] p : pending) {
			int x = p[0] - minX;
			int y = p[1] - minY;
			int z = p[2] - minZ;
			maxX = Math.max(maxX, x);
			maxY = Math.max(maxY, y);
			maxZ = Math.max(maxZ, z);
			s.add(x, y, z, blockList.get(p[3]));
		}
		s.sizeX = maxX + 1;
		s.sizeY = maxY + 1;
		s.sizeZ = maxZ + 1;
	}

	private static int num(Map<String, Object> m, String k) {
		return ((Number) m.get(k)).intValue();
	}

	// ---------------------------------------------------------------- NBT reader

	private static int length(DataInputStream in) throws IOException {
		int n = in.readInt();
		if (n < 0 || n > MAX_ELEMENTS) throw new IOException("Unreasonable array length " + n);
		return n;
	}

	private static Object readPayload(DataInputStream in, int type, int depth) throws IOException {
		if (depth > MAX_DEPTH) throw new IOException("Schematic is nested too deeply");
		switch (type) {
			case 1: return in.readByte();
			case 2: return in.readShort();
			case 3: return in.readInt();
			case 4: return in.readLong();
			case 5: return in.readFloat();
			case 6: return in.readDouble();
			case 7: {
				byte[] a = new byte[length(in)];
				in.readFully(a);
				return a;
			}
			case 8: return in.readUTF();
			case 9: {
				int itemType = in.readUnsignedByte();
				int n = length(in);
				if (itemType == 0 && n > 0) throw new IOException("Damaged list");
				List<Object> list = new ArrayList<>(Math.min(n, 1 << 16));
				for (int i = 0; i < n; i++) list.add(readPayload(in, itemType, depth + 1));
				return list;
			}
			case 10: {
				Map<String, Object> map = new HashMap<>();
				while (true) {
					int t = in.readUnsignedByte();
					if (t == 0) break;
					String key = in.readUTF();
					map.put(key, readPayload(in, t, depth + 1));
				}
				return map;
			}
			case 11: {
				int[] a = new int[length(in)];
				for (int i = 0; i < a.length; i++) a[i] = in.readInt();
				return a;
			}
			case 12: {
				long[] a = new long[length(in)];
				for (int i = 0; i < a.length; i++) a[i] = in.readLong();
				return a;
			}
			default: throw new IOException("Unknown NBT tag " + type);
		}
	}

	/** Stops a "zip bomb": fails once more than the limit has been unpacked. */
	private static final class Capped extends FilterInputStream {
		private long left;

		Capped(InputStream in, long limit) {
			super(in);
			this.left = limit;
		}

		@Override
		public int read() throws IOException {
			int b = super.read();
			if (b >= 0 && --left < 0) throw new IOException("Schematic unpacks to more than 64 MB");
			return b;
		}

		@Override
		public int read(byte[] buf, int off, int len) throws IOException {
			int n = super.read(buf, off, len);
			if (n > 0 && (left -= n) < 0) throw new IOException("Schematic unpacks to more than 64 MB");
			return n;
		}
	}
}
