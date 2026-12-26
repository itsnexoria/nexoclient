package net.nexoria.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public final class Sounds {
	private Sounds() {}

	public static void toggle(boolean on) {
		play(on ? 1.4f : 0.9f);
	}

	public static void alert() {
		play(2.0f);
	}

	private static void play(float pitch) {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, pitch));
	}
}
