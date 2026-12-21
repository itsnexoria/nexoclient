package net.nexoria.client.gui;

import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A small dialog with one or more text boxes. Used by the menu's action buttons to ask for coordinates, names and so on. */
public class PromptScreen extends Screen {
	private final Screen parent;
	private final String heading;
	private final String[] labels;
	private final String[] hints;
	private final Consumer<String[]> onOk;
	private EditBox[] boxes;

	private PromptScreen(Screen parent, String heading, String[] labels, String[] hints, Consumer<String[]> onOk) {
		super(Component.literal(heading));
		this.parent = parent;
		this.heading = heading;
		this.labels = labels;
		this.hints = hints;
		this.onOk = onOk;
	}

	/** Opens the dialog on top of whatever screen is showing; closing it returns there. */
	public static void open(String heading, String[] labels, String[] hints, Consumer<String[]> onOk) {
		Minecraft mc = Minecraft.getInstance();
		mc.setScreen(new PromptScreen(mc.screen, heading, labels, hints, onOk));
	}

	@Override
	protected void init() {
		int w = 240;
		int x = width / 2 - w / 2;
		int y = 52;
		boxes = new EditBox[labels.length];
		for (int i = 0; i < labels.length; i++) {
			EditBox box = new EditBox(minecraft.font, x, y + i * 38 + 12, w, 20, Component.literal(labels[i]));
			box.setMaxLength(256);
			if (i < hints.length && hints[i] != null) box.setHint(Component.literal(hints[i]));
			addRenderableWidget(box);
			boxes[i] = box;
		}
		if (boxes.length > 0) {
			setFocused(boxes[0]);
			boxes[0].setFocused(true);
		}
		int by = y + labels.length * 38 + 10;
		addRenderableWidget(Button.builder(Component.literal("OK"), b -> submit()).bounds(x, by, w / 2 - 3, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose()).bounds(x + w / 2 + 3, by, w / 2 - 3, 20).build());
	}

	private void submit() {
		String[] values = new String[boxes.length];
		boolean any = false;
		for (int i = 0; i < boxes.length; i++) {
			values[i] = boxes[i].getValue().trim();
			if (!values[i].isEmpty()) any = true;
		}
		minecraft.setScreen(parent); // go back first, so a command that opens its own screen isn't overridden
		if (any) onOk.accept(values);
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float delta) {
		g.fill(0, 0, width, height, 0xC0000000);
		super.render(g, mx, my, delta);
		var font = Minecraft.getInstance().font;
		g.drawString(font, heading, width / 2 - font.width(heading) / 2, 28, 0xFFFFFFFF, true);
		int x = width / 2 - 120;
		for (int i = 0; i < labels.length; i++) g.drawString(font, labels[i], x, 52 + i * 38, 0xFFB8B8CC, true);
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
