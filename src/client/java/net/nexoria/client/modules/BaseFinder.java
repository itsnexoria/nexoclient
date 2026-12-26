package net.nexoria.client.modules;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Set;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.ItemValue;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.ModuleManager;
import net.nexoria.client.gui.Notifications;
import net.nexoria.client.gui.Sounds;
import net.nexoria.client.setting.NumberSetting;

/** Alerts you when loaded chunks hold lots of storage, and logs the spot to config/nexoclient-bases.txt. */
public class BaseFinder extends Module {
	private final NumberSetting threshold = num("Min Storage Blocks", 8, 2, 64, 1);
	private final NumberSetting chunks = num("Chunk Range", 8, 2, 32, 1);
	private final Set<Long> reported = new HashSet<>();
	private int timer;

	public BaseFinder() {
		super("BaseFinder", "Finds likely player bases by counting storage blocks, and saves their coordinates.", Category.RENDER);
	}

	@Override
	public void onTick() {
		if (timer-- > 0) return;
		timer = 40;
		int r = chunks.getInt();
		int px = mc.player.chunkPosition().x;
		int pz = mc.player.chunkPosition().z;
		for (int cx = px - r; cx <= px + r; cx++) {
			for (int cz = pz - r; cz <= pz + r; cz++) {
				if (!mc.level.hasChunk(cx, cz)) continue;
				LevelChunk chunk = mc.level.getChunk(cx, cz);
				int count = 0;
				int value = 0;
				BlockPos spot = null;
				for (BlockEntity be : chunk.getBlockEntities().values()) {
					if (!storage(be)) continue;
					count++;
					if (be instanceof net.minecraft.world.Container c) value += ItemValue.of(c);
					spot = be.getBlockPos();
				}
				// one report per 4x4 chunk area, so a big base isn't announced over and over
				long area = ((long) (cx >> 2) << 32) ^ ((cz >> 2) & 0xFFFFFFFFL);
				if (count >= threshold.getInt() && reported.add(area)) report(spot, count, value);
			}
		}
	}

	private static boolean storage(BlockEntity be) {
		return be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity || be instanceof ShulkerBoxBlockEntity
			|| be instanceof EnderChestBlockEntity || be instanceof HopperBlockEntity || be instanceof AbstractFurnaceBlockEntity
			|| be instanceof BrewingStandBlockEntity || be instanceof BeaconBlockEntity;
	}

	private void report(BlockPos pos, int count, int value) {
		String where = pos.getX() + " " + pos.getY() + " " + pos.getZ();
		String tag = value >= 60 ? " \u2605 high value" : value > 0 ? " (value " + value + ")" : "";
		Notifications.push("Possible base: " + where + " (" + count + " blocks)" + tag, value >= 60 ? 0xFFFFD24D : 0xFFC8C8DC);
		Sounds.alert();
		String server = mc.getCurrentServer() == null ? "singleplayer" : mc.getCurrentServer().ip;
		String line = server + "  " + mc.level.dimension() + "  " + where + "  storage=" + count + "  value=" + value + "\n";
		try {
			Path file = FabricLoader.getInstance().getConfigDir().resolve("nexoclient-bases.txt");
			Files.writeString(file, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException e) {
			ModuleManager.LOGGER.warn("Could not save base location", e);
		}
	}

	@Override
	public void onWorldLeave() {
		reported.clear();
	}

	@Override
	protected void onDisable() {
		reported.clear();
	}
}
