package net.nexoria.client.core;

import net.minecraft.client.gui.GuiGraphics;

/** Modules implementing this get drawn on the HUD layer every frame while enabled (2D overlay: boxes, tracers, radar...). */
public interface Renderable {
	void render2D(GuiGraphics g, float partialTick);
}
