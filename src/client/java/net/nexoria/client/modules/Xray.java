package net.nexoria.client.modules;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.ModuleManager;
import net.nexoria.client.setting.BoolSetting;

public class Xray extends Module {
	public static Xray INSTANCE;

	private final BoolSetting ores = bool("Ores", true);
	private final BoolSetting debris = bool("Ancient Debris", true);
	private final BoolSetting storage = bool("Chests/Spawners", true);
	private final BoolSetting liquids = bool("Lava", false);

	private static final Set<Block> STORAGE = new HashSet<>();

	static {
		STORAGE.add(Blocks.CHEST);
		STORAGE.add(Blocks.TRAPPED_CHEST);
		STORAGE.add(Blocks.ENDER_CHEST);
		STORAGE.add(Blocks.BARREL);
		STORAGE.add(Blocks.SPAWNER);
	}

	public Xray() {
		super("Xray", "Hides almost every block so you can see ores. Toggling reloads chunks.", Category.RENDER);
		INSTANCE = this;
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}

	public static boolean isVisible(BlockState s) {
		Xray x = INSTANCE;
		if (x == null) return true;
		if (x.ores.get() && (s.is(BlockTags.COAL_ORES) || s.is(BlockTags.IRON_ORES) || s.is(BlockTags.GOLD_ORES)
			|| s.is(BlockTags.DIAMOND_ORES) || s.is(BlockTags.REDSTONE_ORES) || s.is(BlockTags.LAPIS_ORES)
			|| s.is(BlockTags.COPPER_ORES) || s.is(BlockTags.EMERALD_ORES)
			|| s.is(Blocks.NETHER_QUARTZ_ORE) || s.is(Blocks.NETHER_GOLD_ORE))) return true;
		if (x.debris.get() && s.is(Blocks.ANCIENT_DEBRIS)) return true;
		if (x.storage.get() && STORAGE.contains(s.getBlock())) return true;
		return x.liquids.get() && s.is(Blocks.LAVA);
	}

	@Override
	protected void onEnable() {
		reload();
	}

	@Override
	protected void onDisable() {
		reload();
		Module fb = ModuleManager.get("Fullbright");
		if (mc.player != null && (fb == null || !fb.isEnabled())) mc.player.removeEffect(MobEffects.NIGHT_VISION);
	}

	@Override
	public void onTick() {
		// Xray is useless in the dark, so keep night vision on while it's active.
		MobEffectInstance cur = mc.player.getEffect(MobEffects.NIGHT_VISION);
		if (cur == null || cur.getDuration() < 400) {
			mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 100000, 0, false, false));
		}
	}

	private void reload() {
		if (mc.levelRenderer != null) mc.levelRenderer.allChanged();
	}
}
