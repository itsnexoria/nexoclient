package net.nexoria.client.modules;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Commands;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Placer;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.core.Schematic;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.gui.Theme;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Builds a schematic (.schem, .litematic or .nbt) from your inventory. Put files in the "schematics" folder of
 * your game directory, then: .printer load <file>, stand where it should start, .printer here, turn Printer on.
 * Only block types are placed: stairs, logs and other directional blocks may face the wrong way.
 */
public class Printer extends Module implements Renderable {
	private static final int PULLING = -2;
	private static Printer instance;
	private static Schematic loaded;
	private static BlockPos origin;

	private final NumberSetting reach = num("Reach", 4.5, 2.0, 6.0, 0.5);
	private final NumberSetting perTick = num("Blocks/Tick", 2, 1, 8, 1);
	private final NumberSetting delay = num("Delay (ticks)", 1, 0, 10, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final ModeSetting order = mode("Build Order", "Bottom Up", "Bottom Up", "Top Down", "Nearest First");
	private final BoolSetting pull = bool("Pull Blocks From Inventory", true);
	private final BoolSetting ghost = bool("Show Missing Blocks", true);
	private final NumberSetting ghostCount = num("Ghost Blocks Shown", 120, 20, 400, 20);

	private final List<BlockPos> todo = new ArrayList<>();
	private final List<Block> todoBlocks = new ArrayList<>();
	private final Set<Block> missing = new HashSet<>();
	private int wait;
	private int rescan;
	private int placedTotal;
	private int unloaded;
	private final double[] rect = new double[4];

	public Printer() {
		super("Printer", "Builds a loaded schematic. Use .printer load <file> and .printer here, then turn this on.", Category.PLAYER);
		instance = this;
	}

	private static Path folder() {
		return FabricLoader.getInstance().getGameDir().resolve("schematics");
	}

	/** ".printer ..." */
	public static void command(String[] a) {
		var mc = net.minecraft.client.Minecraft.getInstance();
		String sub = a.length > 1 ? a[1].toLowerCase() : "";
		switch (sub) {
			case "list": {
				try {
					Files.createDirectories(folder());
					try (Stream<Path> s = Files.list(folder())) {
						List<String> names = s.map(p -> p.getFileName().toString())
							.filter(n -> n.endsWith(".schem") || n.endsWith(".litematic") || n.endsWith(".nbt")).sorted().toList();
						Commands.say(names.isEmpty() ? "No schematics in " + folder() : "Schematics: " + String.join(", ", names));
					}
				} catch (IOException e) {
					Commands.say("\u00a7cCould not read the schematics folder.");
				}
				break;
			}
			case "load": {
				if (a.length < 3) {
					Commands.say("Usage: .printer load <file name>   (files go in " + folder() + ")");
					break;
				}
				String file = String.join(" ", java.util.Arrays.copyOfRange(a, 2, a.length));
				try {
					loaded = Schematic.load(folder().resolve(file));
					Commands.say("Loaded " + loaded.name + ": " + loaded.blocks.size() + " blocks, " + loaded.sizeX + "x" + loaded.sizeY + "x" + loaded.sizeZ
						+ ". Stand where it should start and use .printer here");
					if (instance != null) instance.reset();
				} catch (Exception e) {
					Commands.say("\u00a7cCould not load that file: " + e.getMessage());
				}
				break;
			}
			case "here":
				if (mc.player == null) break;
				origin = mc.player.blockPosition();
				Commands.say("Build origin set to " + origin.getX() + " " + origin.getY() + " " + origin.getZ() + " (the schematic's corner goes here).");
				if (instance != null) instance.reset();
				break;
			case "origin":
				try {
					origin = new BlockPos(Integer.parseInt(a[2]), Integer.parseInt(a[3]), Integer.parseInt(a[4]));
					Commands.say("Build origin set.");
					if (instance != null) instance.reset();
				} catch (RuntimeException e) {
					Commands.say("Usage: .printer origin <x> <y> <z>");
				}
				break;
			case "info":
				if (loaded == null) Commands.say("Nothing loaded. Use .printer load <file>");
				else Commands.say(loaded.name + ": " + loaded.blocks.size() + " blocks. Origin: " + (origin == null ? "not set (.printer here)" : origin.toShortString()));
				break;
			case "unload":
				loaded = null;
				origin = null;
				if (instance != null) instance.reset();
				Commands.say("Unloaded.");
				break;
			default:
				Commands.say("Usage: .printer list | load <file> | here | origin <x y z> | info | unload");
		}
	}

	private void reset() {
		todo.clear();
		todoBlocks.clear();
		missing.clear();
		rescan = 0;
		placedTotal = 0;
	}

	@Override
	protected void onEnable() {
		reset();
		if (loaded == null || origin == null) {
			Commands.say("\u00a7cPrinter needs .printer load <file> and .printer here first.");
			setEnabled(false);
		}
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null || loaded == null || origin == null) return;

		if (rescan-- <= 0) {
			rescan = 20;
			rebuildTodo(p);
		}
		if (wait > 0) {
			wait--;
			return;
		}
		if (todo.isEmpty()) {
			if (rescan == 19) Commands.say(unloaded > 0 ? "Printer: " + unloaded + " block(s) are in chunks that aren't loaded. Walk closer to continue." : "Printer: nothing left to place" + (missing.isEmpty() ? "." : ", but you're missing " + missing.size() + " block type(s): " + names(missing)));
			return;
		}

		int placed = 0;
		for (int i = 0; i < todo.size() && placed < perTick.getInt(); i++) {
			BlockPos pos = todo.get(i);
			if (!Placer.inReach(pos, reach.get()) || !mc.level.getBlockState(pos).canBeReplaced()) continue;
			Block b = todoBlocks.get(i);
			int slot = slotFor(p, b.asItem());
			if (slot == PULLING) break; // the block is on its way into the hotbar; place it next tick
			if (slot == -1) {
				missing.add(b);
				continue;
			}
			if (Placer.place(pos, slot)) {
				placed++;
				placedTotal++;
			}
		}
		if (placed > 0) wait = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);
	}

	/** Everything in the schematic that isn't built yet, in the chosen order. */
	private void rebuildTodo(LocalPlayer p) {
		List<int[]> idx = new ArrayList<>(); // {entry index}
		unloaded = 0;
		for (int i = 0; i < loaded.blocks.size(); i++) {
			Schematic.Entry e = loaded.blocks.get(i);
			BlockPos pos = origin.offset(e.x(), e.y(), e.z());
			if (!mc.level.hasChunkAt(pos)) {
				unloaded++;
				continue;
			}
			if (mc.level.getBlockState(pos).getBlock() == e.block()) continue; // already built
			if (!mc.level.getBlockState(pos).canBeReplaced()) continue;        // something else is there
			idx.add(new int[] {i});
		}
		Vec3 me = p.position();
		Comparator<int[]> cmp;
		if (order.is("Top Down")) cmp = Comparator.comparingInt((int[] a) -> -loaded.blocks.get(a[0]).y());
		else if (order.is("Nearest First")) cmp = Comparator.comparingDouble((int[] a) -> Vec3.atCenterOf(origin.offset(loaded.blocks.get(a[0]).x(), loaded.blocks.get(a[0]).y(), loaded.blocks.get(a[0]).z())).distanceToSqr(me));
		else cmp = Comparator.comparingInt((int[] a) -> loaded.blocks.get(a[0]).y());
		idx.sort(cmp.thenComparingDouble((int[] a) -> Vec3.atCenterOf(origin.offset(loaded.blocks.get(a[0]).x(), loaded.blocks.get(a[0]).y(), loaded.blocks.get(a[0]).z())).distanceToSqr(me)));

		todo.clear();
		todoBlocks.clear();
		missing.clear(); // re-judged on every rebuild, so restocked blocks stop showing as missing
		for (int[] a : idx) {
			Schematic.Entry e = loaded.blocks.get(a[0]);
			todo.add(origin.offset(e.x(), e.y(), e.z()));
			todoBlocks.add(e.block());
		}
	}

	/** A hotbar slot holding this item, pulling it from the inventory into the last hotbar slot if needed. */
	private int slotFor(LocalPlayer p, Item item) {
		int slot = Placer.findHotbar(s -> s.is(item));
		if (slot != -1 || !pull.get() || p.containerMenu != p.inventoryMenu) return slot;
		for (int i = 9; i < 36; i++) {
			if (p.getInventory().getItem(i).is(item)) {
				mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, i, 8, ClickType.SWAP, p);
				return PULLING;
			}
		}
		return -1;
	}

	private static String names(Set<Block> blocks) {
		List<String> out = new ArrayList<>();
		for (Block b : blocks) out.add(b.getName().getString());
		return String.join(", ", out);
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		if (loaded == null || origin == null) return;
		int total = loaded.blocks.size();
		int left = todo.size();
		g.drawString(mc.font, "Printer: " + (total - left) + " / " + total + (missing.isEmpty() ? "" : "   missing: " + names(missing)), 6, Projector.height() - 32, 0xFFFFFFFF, true);
		if (!ghost.get()) return;
		int shown = 0;
		for (BlockPos p : todo) {
			if (shown >= ghostCount.getInt()) break;
			if (p.distSqr(mc.player.blockPosition()) > 24 * 24) continue;
			if (!Projector.projectBox(new AABB(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1), rect)) continue;
			Draw.outline(g, (int) rect[0], (int) rect[1], (int) rect[2], (int) rect[3], Theme.withAlpha(Theme.accent(), 0xA0));
			shown++;
		}
	}

	@Override
	protected void onDisable() {
		todo.clear();
		todoBlocks.clear();
	}

	@Override
	public void onWorldLeave() {
		todo.clear();
		todoBlocks.clear();
	}
}
