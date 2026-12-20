package net.nexoria.client.gui;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.nexoria.client.core.Config;

/** A simple screen for switching between saved profiles: load one, overwrite one, or save the current setup as a new one. */
public class ProfileScreen extends Screen {
	private final Screen parent;
	private String status = "";

	public ProfileScreen(Screen parent) {
		super(Component.literal("Profiles"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		List<String> names = Config.profiles();
		int w = 220;
		int x = width / 2 - w / 2;
		int y = 44;
		int shown = Math.min(names.size(), 8);
		for (int i = 0; i < shown; i++) {
			String name = names.get(i);
			int rowY = y + i * 24;
			addRenderableWidget(Button.builder(Component.literal("Load  " + name), b -> {
				status = Config.loadProfile(name) ? "Loaded " + name : "Could not load " + name;
			}).bounds(x, rowY, w - 54, 20).build());
			addRenderableWidget(Button.builder(Component.literal("Save"), b -> {
				status = Config.saveProfile(name) ? "Saved over " + name : "Could not save " + name;
			}).bounds(x + w - 50, rowY, 50, 20).build());
		}
		int bottom = y + shown * 24 + 8;
		addRenderableWidget(Button.builder(Component.literal("Save current setup as a new profile"), b -> {
			String name = "profile-" + (Config.profiles().size() + 1);
			status = Config.saveProfile(name) ? "Saved as " + name : "Could not save";
			Minecraft.getInstance().setScreen(new ProfileScreen(parent)); // reopen so the new profile shows up in the list
		}).bounds(x, bottom, w, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose()).bounds(x, bottom + 26, w, 20).build());
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float delta) {
		g.fill(0, 0, width, height, 0xB0000000);
		super.render(g, mx, my, delta);
		var font = Minecraft.getInstance().font;
		String title = "Profiles";
		g.drawString(font, title, width / 2 - font.width(title) / 2, 22, 0xFFFFFFFF, true);
		if (Config.profiles().isEmpty()) {
			String hint = "No profiles yet. Use the button below, or .config save <name>";
			g.drawString(font, hint, width / 2 - font.width(hint) / 2, 52, 0xFFB8B8CC, true);
		}
		if (!status.isEmpty()) g.drawString(font, status, width / 2 - font.width(status) / 2, height - 24, 0xFF9AD7FF, true);
	}

	@Override
	public void onClose() {
		Minecraft.getInstance().setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
