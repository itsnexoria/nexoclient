package net.nexoria.client.modules;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.nexoria.client.core.BlockLists;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;

public class Xray extends Module {
	public static Xray INSTANCE;

	private final BoolSetting coal = bool("Coal", true);
	private final BoolSetting iron = bool("Iron", true);
	private final BoolSetting copper = bool("Copper", true);
	private final BoolSetting gold = bool("Gold", true);
	private final BoolSetting redstone = bool("Redstone", true);
	private final BoolSetting lapis = bool("Lapis", true);
	private final BoolSetting diamond = bool("Diamond", true);
	private final BoolSetting emerald = bool("Emerald", true);
	private final BoolSetting netherOres = bool("Nether Ores", true);
	private final BoolSetting debris = bool("Ancient Debris", true);
	private final BoolSetting chests = bool("Chests", true);
	private final BoolSetting spawners = bool("Spawners", true);
	private final BoolSetting lava = bool("Lava", false);
	private final BoolSetting custom = bool("Custom Blocks", true);
	private final BoolSetting customOnly = bool("Custom Blocks Only", false);
	private final BoolSetting nightVision = bool("Night Vision", true);

	private boolean addedVision;

	public Xray() {
		super("Xray", "Hides almost every block so you can see ores. Toggling reloads chunks.", Category.RENDER);
		INSTANCE = this;
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}

	/** Called from mesher threads, keep it cheap and side-effect free. */
	public static boolean isVisible(BlockState s) {
		Xray x = INSTANCE;
		if (x == null) return true;
		// blocks you chose with ".xray add <block>"
		if (x.custom.get() && BlockLists.get(BlockLists.XRAY).contains(s.getBlock())) return true;
		if (x.customOnly.get()) return false;
		if (x.coal.get() && s.is(BlockTags.COAL_ORES)) return true;
		if (x.iron.get() && s.is(BlockTags.IRON_ORES)) return true;
		if (x.copper.get() && s.is(BlockTags.COPPER_ORES)) return true;
		if (x.gold.get() && s.is(BlockTags.GOLD_ORES)) return true;
		if (x.redstone.get() && s.is(BlockTags.REDSTONE_ORES)) return true;
		if (x.lapis.get() && s.is(BlockTags.LAPIS_ORES)) return true;
		if (x.diamond.get() && s.is(BlockTags.DIAMOND_ORES)) return true;
		if (x.emerald.get() && s.is(BlockTags.EMERALD_ORES)) return true;
		if (x.netherOres.get() && (s.is(Blocks.NETHER_QUARTZ_ORE) || s.is(Blocks.NETHER_GOLD_ORE))) return true;
		if (x.debris.get() && s.is(Blocks.ANCIENT_DEBRIS)) return true;
		if (x.chests.get() && (s.is(Blocks.CHEST) || s.is(Blocks.TRAPPED_CHEST) || s.is(Blocks.ENDER_CHEST) || s.is(Blocks.BARREL))) return true;
		if (x.spawners.get() && s.is(Blocks.SPAWNER)) return true;
		return x.lava.get() && s.is(Blocks.LAVA);
	}

	@Override
	protected void onEnable() {
		reload();
	}

	@Override
	protected void onDisable() {
		reload();
		if (addedVision && mc.player != null) mc.player.removeEffect(MobEffects.NIGHT_VISION);
		addedVision = false;
	}

	@Override
	public void onTick() {
		// Ores in a dark cave are hard to see, so keep night vision on while Xray is active.
		if (!nightVision.get()) {
			if (addedVision) {
				mc.player.removeEffect(MobEffects.NIGHT_VISION);
				addedVision = false;
			}
			return;
		}
		MobEffectInstance cur = mc.player.getEffect(MobEffects.NIGHT_VISION);
		if (cur == null || (addedVision && cur.getDuration() < 400)) {
			mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 100000, 0, false, false));
			addedVision = true;
		}
	}

	/** Called when the .xray list changes: re-mesh so the change shows up right away. */
	public static void refresh() {
		if (active()) INSTANCE.reload();
	}

	/** Re-mesh everything. Settings changes only apply after a reload, so toggling Xray off and on refreshes it. */
	private void reload() {
		if (mc.levelRenderer != null) mc.levelRenderer.allChanged();
	}
}
