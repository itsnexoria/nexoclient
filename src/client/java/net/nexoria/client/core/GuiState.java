package net.nexoria.client.core;

import java.util.EnumMap;
import java.util.Map;

/** Remembers where each ClickGUI panel is and whether it is collapsed. */
public final class GuiState {
	public static final class Panel {
		public int x = -1;
		public int y = -1;
		public boolean collapsed;
		public float anim = 1f;
	}

	private static final Map<Category, Panel> PANELS = new EnumMap<>(Category.class);

	private GuiState() {}

	public static Panel get(Category c) {
		return PANELS.computeIfAbsent(c, k -> new Panel());
	}
}
