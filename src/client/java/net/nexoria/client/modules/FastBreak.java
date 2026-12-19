package net.nexoria.client.modules;

import net.nexoria.client.core.Commands;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.mixin.MultiPlayerGameModeAccessor;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Breaks blocks faster. Remove Break Delay skips the pause between blocks, Speed Multiplier boosts how quickly the
 * crack progress fills, and Instant Finish At completes the block once it's far enough along.
 * Servers with a mining-speed check may put the block back, so keep the multiplier modest there.
 */
public class FastBreak extends Module {
	private final BoolSetting removeDelay = bool("Remove Break Delay", true);
	private final NumberSetting delayTicks = num("Break Delay (ticks)", 0, 0, 5, 1);
	private final NumberSetting multiplier = num("Speed Multiplier", 2.0, 1.0, 20.0, 0.5);
	private final NumberSetting randomize = num("Randomize %", 0, 0, 50, 5);
	private final NumberSetting finishAt = num("Instant Finish At %", 100, 30, 100, 5);
	private final NumberSetting maxHardness = num("Skip Blocks Harder Than (0 = no limit)", 0, 0, 60, 1);
	private final BoolSetting onlyWithTool = bool("Only While Holding A Tool", false);

	private float last;

	public FastBreak() {
		super("FastBreak", "Break blocks faster: no delay between blocks, boosted mining speed, optional instant finish.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		if (mc.gameMode == null || mc.player == null) return;
		if (!(mc.gameMode instanceof MultiPlayerGameModeAccessor gm)) {
			Commands.say("\u00a7cFastBreak can't work: its game hook didn't load (check .debug mixins).");
			setEnabled(false);
			return;
		}

		if (removeDelay.get() && gm.nexo$getDestroyDelay() > delayTicks.getInt()) gm.nexo$setDestroyDelay(delayTicks.getInt());

		if (!mc.options.keyAttack.isDown() || mc.screen != null || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
			last = 0f;
			return;
		}
		if (onlyWithTool.get() && !mc.player.getMainHandItem().isDamageableItem()) {
			last = 0f;
			return;
		}

		float prog = gm.nexo$getDestroyProgress();
		if (prog <= 0f || prog >= 1f) {
			last = prog;
			return;
		}

		BlockState state = mc.level.getBlockState(hit.getBlockPos());
		boolean tooHard = maxHardness.getInt() > 0 && state.getDestroySpeed(mc.level, hit.getBlockPos()) > maxHardness.getInt();

		// "delta" is what vanilla just added this tick; add the extra on top of it
		float delta = prog - last;
		if (!tooHard && delta > 0f && multiplier.get() > 1.0) {
			double m = multiplier.get();
			if (randomize.get() > 0) m *= 1.0 + Humanize.between(-randomize.get(), randomize.get()) / 100.0;
			prog = Math.min(0.999f, prog + delta * (float) (Math.max(1.0, m) - 1.0));
			gm.nexo$setDestroyProgress(prog);
		}
		if (!tooHard && finishAt.getInt() < 100 && prog * 100f >= finishAt.getInt()) {
			prog = 1.0f; // the next break check sees a finished block
			gm.nexo$setDestroyProgress(prog);
		}
		last = prog;
	}

	@Override
	protected void onDisable() {
		last = 0f;
	}

	@Override
	public void onWorldLeave() {
		last = 0f;
	}
}
