package net.nexoria.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;

/** Gives FastBreak access to the block-breaking delay and progress fields. */
@Mixin(MultiPlayerGameMode.class)
public interface MultiPlayerGameModeAccessor {
	@Accessor("destroyDelay")
	int nexo$getDestroyDelay();

	@Accessor("destroyDelay")
	void nexo$setDestroyDelay(int value);

	@Accessor("destroyProgress")
	float nexo$getDestroyProgress();

	@Accessor("destroyProgress")
	void nexo$setDestroyProgress(float value);
}
