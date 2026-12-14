package net.nexoria.client.mixin;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.DeltaTracker;
import net.nexoria.client.modules.Timer;

@Mixin(DeltaTracker.Timer.class)
public abstract class DeltaTrackerTimerMixin {
	@Shadow
	public float deltaTicks;

	/** Timer: speeds the whole game clock up/down. */
	@Inject(method = "advanceGameTime(J)I",
		at = @At(value = "FIELD", target = "Lnet/minecraft/client/DeltaTracker$Timer;lastMs:J",
			opcode = Opcodes.PUTFIELD, ordinal = 0))
	private void nexo$advance(long timeMillis, CallbackInfoReturnable<Integer> cir) {
		if (Timer.active()) deltaTicks *= Timer.INSTANCE.speed();
	}
}
