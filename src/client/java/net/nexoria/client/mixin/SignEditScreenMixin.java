package net.nexoria.client.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.nexoria.client.modules.AutoSign;

@Mixin(AbstractSignEditScreen.class)
public abstract class SignEditScreenMixin {
	@Shadow
	@Final
	private String[] messages;

	@Shadow
	private void onDone() {}

	/** AutoSign: fill in the four lines the moment the editor opens, then finish. */
	@Inject(method = "init()V", at = @At("HEAD"), require = 0)
	private void nexo$autoFill(CallbackInfo ci) {
		String[] text = AutoSign.text();
		if (text == null) return;
		for (int i = 0; i < 4; i++) messages[i] = text[i];
		onDone();
	}

	/** Remember what you wrote, for "Repeat Last Sign". */
	@Inject(method = "onDone()V", at = @At("HEAD"), require = 0)
	private void nexo$remember(CallbackInfo ci) {
		AutoSign.remember(messages);
	}
}
