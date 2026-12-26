package net.nexoria.client.gui;

import net.nexoria.client.core.Commands;
import net.nexoria.client.setting.ActionSetting;
import net.nexoria.client.setting.ColorSetting;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lwjgl.glfw.GLFW;

import net.minecraft.util.Mth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Config;
import net.nexoria.client.core.GuiState;
import net.nexoria.client.core.License;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.ModuleManager;
import net.nexoria.client.core.Tips;
import net.nexoria.client.modules.ClientModule;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;
import net.nexoria.client.setting.Setting;

/**
 * Wurst/Meteor style GUI (Right Ctrl). One draggable, collapsible window per category plus a settings window.
 * Input is polled from GLFW each frame (independent of Screen input-event signatures).
 *
 *  Left click = toggle, right click or the arrow = settings, middle click = bind a key.
 *  Drag a title bar to move it, right click it (or the arrow) to collapse. Wheel scrolls the window under the cursor.
 *  Type anywhere to search all modules; Enter toggles the first result.
 */
public class WindowGuiScreen extends Screen {
	private static final int TITLE = 15;
	private static final int ROW = 14;
	private static final int SET_W = 156;
	private static final int H_BOOL = 20, H_MODE = 20, H_NUM = 30, H_COLOR = 52, H_ACTION = 24;

	private static final List<Category> ORDER = new ArrayList<>(List.of(Category.values())); // last = on top
	private static final Map<Category, Float> SCROLL = new EnumMap<>(Category.class);
	private static Module selected; // module whose settings window is open, or null
	private static int setX = -1, setY = -1;
	private static float setScroll, searchScroll;
	private static final Map<Object, float[]> ANIM = new HashMap<>();
	private static final int[] TYPE_KEYS = buildTypeKeys();

	private boolean left, leftClick, rightClick, midClick;
	private boolean leftWas, rightWas, midWas;
	private boolean firstFrame = true;
	private boolean ctrlReleased;
	private boolean consumed;

	private String tipText;
	private Object tipOwner, lastTipOwner;
	private long tipSince;
	private final boolean[] keyState = new boolean[GLFW.GLFW_KEY_LAST + 1];

	private Module listening;
	private NumberSetting dragging;
	private ColorSetting dragColor;
	private int dragStrip;
	private int dragX, dragW;
	private GuiState.Panel dragPanel;
	private boolean dragSet;
	private int dwx, dwy;
	private int lastMx, lastMy;

	// which window the mouse is over, and how tall each one was last frame
	private final Map<Category, Integer> heights = new EnumMap<>(Category.class);
	private final Map<Category, Float> maxScroll = new EnumMap<>(Category.class);
	private int setH, PW;
	private float setMax, searchMax;

	private String query = "";
	private float open;
	private float af = 1f;

	public WindowGuiScreen() {
		super(Component.literal("Nexo Client"));
	}

	private static int[] buildTypeKeys() {
		List<Integer> l = new ArrayList<>();
		for (int k = GLFW.GLFW_KEY_A; k <= GLFW.GLFW_KEY_Z; k++) l.add(k);
		for (int k = GLFW.GLFW_KEY_0; k <= GLFW.GLFW_KEY_9; k++) l.add(k);
		l.add(GLFW.GLFW_KEY_SPACE);
		l.add(GLFW.GLFW_KEY_MINUS);
		l.add(GLFW.GLFW_KEY_BACKSPACE);
		int[] out = new int[l.size()];
		for (int i = 0; i < out.length; i++) out[i] = l.get(i);
		return out;
	}

	private int c(int color) {
		return af >= 0.99f ? color : Theme.mulAlpha(color, af);
	}

	private void text(GuiGraphics g, Font font, String s, int x, int y, int color) {
		if (af < 0.08f) return; // tiny alpha would be drawn fully opaque by the font renderer
		g.drawString(font, s, x, y, c(color), true);
	}

	/** Favorites is a virtual tab holding every module you ticked "Favorite" on. */
	private static boolean inTab(Module m, Category c) {
		return c == Category.FAVORITES ? m.favorite.get() : m.category == c;
	}

	/** A module matches a search by its name, category, description or the name of any of its settings. */
	private static boolean matches(Module m, String q) {
		if (m.name.toLowerCase().contains(q) || m.category.label.toLowerCase().contains(q) || m.description.toLowerCase().contains(q)) return true;
		for (Setting s : m.settings) {
			if (s.name.toLowerCase().contains(q)) return true;
		}
		return false;
	}

	private static String sortMode() {
		return ClientModule.INSTANCE == null ? "Default" : ClientModule.INSTANCE.guiOrder.get();
	}

	private List<Module> modules(Category cat) {
		String q = query.toLowerCase();
		List<Module> out = new ArrayList<>();
		for (Module m : ModuleManager.MODULES) {
			if (cat == null ? matches(m, q) : inTab(m, cat)) out.add(m);
		}
		if ("Alphabetical".equals(sortMode())) out.sort(java.util.Comparator.comparing((Module m) -> m.name));
		else if ("Enabled First".equals(sortMode())) out.sort(java.util.Comparator.comparing((Module m) -> !m.isEnabled()));
		return out;
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float delta) {
		Minecraft mc = Minecraft.getInstance();
		Font font = mc.font;
		long handle = mc.getWindow().handle();
		lastMx = mx;
		lastMy = my;

		boolean animate = ClientModule.INSTANCE == null || ClientModule.INSTANCE.menuAnimations.get();
		open = animate ? open + (1f - open) * 0.25f : 1f;
		af = open;

		left = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
		boolean right = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
		boolean mid = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
		leftClick = left && !leftWas && !firstFrame;
		rightClick = right && !rightWas && !firstFrame;
		midClick = mid && !midWas && !firstFrame;
		leftWas = left;
		rightWas = right;
		midWas = mid;
		consumed = false;
		tipText = null;
		tipOwner = null;

		if (!left) {
			if (dragging != null || dragColor != null || dragPanel != null) Config.save();
			dragging = null;
			dragColor = null;
			dragPanel = null;
			dragSet = false;
		}

		for (int k : TYPE_KEYS) {
			boolean down = GLFW.glfwGetKey(handle, k) == GLFW.GLFW_PRESS;
			if (down && !keyState[k] && !firstFrame && listening == null) type(k);
			keyState[k] = down;
		}
		boolean enter = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_ENTER) == GLFW.GLFW_PRESS;
		if (enter && !keyState[GLFW.GLFW_KEY_ENTER] && !firstFrame && listening == null && !query.isEmpty()) {
			List<Module> found = modules(null);
			if (!found.isEmpty()) found.get(0).toggle();
		}
		keyState[GLFW.GLFW_KEY_ENTER] = enter;

		if (listening != null) {
			for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
				if (k == GLFW.GLFW_KEY_ESCAPE) continue;
				if (GLFW.glfwGetKey(handle, k) == GLFW.GLFW_PRESS) {
					listening.setKey(k == GLFW.GLFW_KEY_BACKSPACE ? -1 : k);
					listening = null;
					Config.save();
					break;
				}
			}
		}
		firstFrame = false;

		int acc = Theme.accent();
		int acc2 = Theme.accent2();
		g.fill(0, 0, this.width, this.height, c(0x60000000));

		layout();

		if (dragPanel != null) {
			dragPanel.x = Math.max(0, Math.min(this.width - PW, mx - dwx));
			dragPanel.y = Math.max(0, Math.min(this.height - TITLE, my - dwy));
		}
		if (dragSet) {
			setX = mx - dwx;
			setY = my - dwy;
		}

		boolean searching = !query.isEmpty();
		boolean overSet = selected != null && inside(mx, my, setX, setY, SET_W, setH);

		// the top-most window under the cursor is the only one that reacts
		Category over = null;
		if (!overSet && !searching) {
			for (Category cat : ORDER) {
				GuiState.Panel p = GuiState.get(cat);
				if (inside(mx, my, p.x, p.y, PW, heights.getOrDefault(cat, TITLE))) over = cat;
			}
		}

		if (!searching) {
			for (Category cat : new ArrayList<>(ORDER)) {
				consumed = cat != over;
				drawPanel(g, font, cat, mx, my, acc, acc2);
			}
		} else {
			consumed = overSet;
			drawSearch(g, font, mx, my, acc, acc2);
		}

		consumed = false;
		if (selected != null) drawSettings(g, font, mx, my, acc, acc2);
		consumed = false;
		drawBar(g, font, mx, my, acc, acc2);
		drawTip(g, font, mx, my, acc);

		if (dragging != null && left && dragW > 0) {
			double frac = Math.max(0, Math.min(1, (mx - dragX) / (double) dragW));
			dragging.set(dragging.min + frac * (dragging.max - dragging.min));
		}
		if (dragColor != null && left && dragW > 0) {
			dragColor.setComponent(dragStrip, (float) Math.max(0, Math.min(1, (mx - dragX) / (double) dragW)));
		}

		boolean ctrl = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
		if (!ctrl) ctrlReleased = true;
		if (ctrl && ctrlReleased && listening == null) this.onClose();
	}

	/** Panel width follows GUI Size but always lets all categories fit side by side; unplaced panels get a default spot. */
	private void layout() {
		String size = ClientModule.INSTANCE == null ? "Normal" : ClientModule.INSTANCE.guiSize.get();
		int want = size.equals("Compact") ? 82 : size.equals("Large") ? 112 : size.equals("Fill") ? 140 : 96;
		int n = Category.values().length;
		PW = Math.max(68, Math.min(want, (this.width - 8) / n - 3));
		int i = 0;
		for (Category cat : Category.values()) {
			GuiState.Panel p = GuiState.get(cat);
			if (p.x < 0) {
				p.x = 5 + i * (PW + 3);
				p.y = 5;
			}
			p.x = Math.max(0, Math.min(Math.max(0, this.width - PW), p.x));
			p.y = Math.max(0, Math.min(Math.max(0, this.height - TITLE), p.y));
			i++;
		}
	}

	private void type(int k) {
		if (k == GLFW.GLFW_KEY_BACKSPACE) {
			if (!query.isEmpty()) query = query.substring(0, query.length() - 1);
		} else if (query.length() < 24) {
			if (k >= GLFW.GLFW_KEY_A && k <= GLFW.GLFW_KEY_Z) query += (char) ('a' + (k - GLFW.GLFW_KEY_A));
			else if (k >= GLFW.GLFW_KEY_0 && k <= GLFW.GLFW_KEY_9) query += (char) ('0' + (k - GLFW.GLFW_KEY_0));
			else if (k == GLFW.GLFW_KEY_SPACE && !query.isEmpty()) query += ' ';
			else if (k == GLFW.GLFW_KEY_MINUS) query += '-';
		}
		searchScroll = 0;
	}

	/** Tiny 8x8 pixel icons, one per category (same order as the Category enum). */
	private static final String[][] ICONS = {
		{"......##", ".....###", "....###.", "#..###..", "##.##...", ".###....", "..##....", ".#.#...."}, // combat: sword
		{"........", ".#..#...", "..#..#..", "...#..#.", "..#..#..", ".#..#...", "........", "........"}, // movement: arrows
		{"........", "..####..", ".#....#.", "#..##..#", "#..##..#", ".#....#.", "..####..", "........"}, // render: eye
		{"...##...", "..####..", "..####..", "...##...", ".######.", "########", "########", "........"}, // player
		{"...##...", ".#.##.#.", "..####..", "###..###", "###..###", "..####..", ".#.##.#.", "...##..."}, // client: gear
		{"...##...", "...##...", "#######.", ".#####..", "..###...", ".##.##..", ".#...#..", "........"} // favorites: star
	};

	private void drawIcon(GuiGraphics g, int index, int x, int y, int color) {
		String[] rows = ICONS[Math.min(Math.max(index, 0), ICONS.length - 1)];
		int col = c(color);
		for (int r = 0; r < rows.length; r++) {
			for (int k = 0; k < rows[r].length(); k++) {
				if (rows[r].charAt(k) == '#') g.fill(x + k, y + r, x + k + 1, y + r + 1, col);
			}
		}
	}

	// ------------------------------------------------------------------ windows

	private void frame(GuiGraphics g, int x, int y, int w, int h, int acc, int acc2) {
		Draw.shadow(g, x, y, w, h, 6, (int) (0x60 * af));
		Draw.round(g, x - 1, y - 1, w + 2, h + 2, 7, c(Theme.withAlpha(acc, 0x60)));
		Draw.round(g, x, y, w, h, 6, c(0xF4151528), c(0xF40B0B15), Draw.ALL);
		Draw.round(g, x, y, w, Math.min(h, TITLE), 6, c(Theme.withAlpha(acc, 0x48)), c(Theme.withAlpha(acc2, 0x18)), h > TITLE ? Draw.TOP : Draw.ALL);
		if (h > TITLE) Draw.hGradient(g, x + 4, y + TITLE - 1, w - 8, 1, c(acc), c(acc2));
	}

	/** Text shrunk to fit the given width. */
	private void label(GuiGraphics g, Font font, String s, int x, int y, int w, int color) {
		if (af < 0.08f) return;
		float scale = Math.min(1f, w / (float) Math.max(1, font.width(s)));
		if (scale >= 1f) text(g, font, s, x, y, color);
		else Draw.scaledText(g, font, s, x, y + Math.round(4 * (1 - scale)), scale, c(color));
	}

	private void drawPanel(GuiGraphics g, Font font, Category cat, int mx, int my, int acc, int acc2) {
		GuiState.Panel p = GuiState.get(cat);
		List<Module> list = modules(cat);
		int content = Math.max(1, list.size()) * ROW;
		int full = Math.max(0, Math.min(content, this.height - p.y - TITLE - 18));
		boolean animate = ClientModule.INSTANCE == null || ClientModule.INSTANCE.menuAnimations.get();
		p.anim = animate ? p.anim + ((p.collapsed ? 0f : 1f) - p.anim) * 0.3f : p.collapsed ? 0f : 1f;
		int view = Math.round(full * p.anim);
		float max = Math.max(0, content - view);
		maxScroll.put(cat, max);
		float scroll = Math.max(0, Math.min(max, SCROLL.getOrDefault(cat, 0f)));
		SCROLL.put(cat, scroll);
		int h = TITLE + view;
		heights.put(cat, h);

		frame(g, p.x, p.y, PW, h, acc, acc2);
		drawIcon(g, cat.ordinal(), p.x + 4, p.y + 4, acc);
		int on = 0;
		for (Module m : list) if (m.isEnabled()) on++;
		String count = on > 0 ? String.valueOf(on) : "";
		int cw = font.width(count);
		label(g, font, cat.label, p.x + 15, p.y + 4, PW - 30 - cw, 0xFFFFFFFF);
		text(g, font, count, p.x + PW - 14 - cw, p.y + 4, 0xFF8E8EA8);
		text(g, font, p.collapsed ? "+" : "-", p.x + PW - 10, p.y + 4, acc);

		boolean onTitle = !consumed && inside(mx, my, p.x, p.y, PW, TITLE);
		if (!consumed && (leftClick || rightClick) && inside(mx, my, p.x, p.y, PW, h)) {
			ORDER.remove(cat);
			ORDER.add(cat);
		}
		if (onTitle && (rightClick || leftClick && mx >= p.x + PW - 14)) {
			p.collapsed = !p.collapsed;
			Config.save();
			consumed = true;
		} else if (onTitle && leftClick) {
			dragPanel = p;
			dwx = mx - p.x;
			dwy = my - p.y;
			consumed = true;
		}
		if (view <= 0) return;

		g.enableScissor(p.x + 1, p.y + TITLE, p.x + PW - 1, p.y + h - 1);
		if (list.isEmpty()) label(g, font, "Empty", p.x + 5, p.y + TITLE + 2, PW - 10, 0xFF6E6E8A);
		drawRows(g, font, list, p.x, p.y + TITLE - Math.round(scroll), PW, p.y + TITLE, p.y + h, mx, my, acc, acc2);
		g.disableScissor();
		if (max > 0 && !p.collapsed) {
			int bar = Math.max(8, view * view / content);
			int by = p.y + TITLE + Math.round((view - bar) * (scroll / max));
			g.fill(p.x + PW - 2, by, p.x + PW - 1, by + bar, c(acc));
		}
	}

	private void drawRows(GuiGraphics g, Font font, List<Module> list, int x, int y, int w, int top, int bottom, int mx, int my, int acc, int acc2) {
		for (Module m : list) {
			if (y + ROW >= top && y < bottom) {
				boolean hover = !consumed && my >= top && my < bottom && inside(mx, my, x, y, w, ROW);
				float t = smooth(m, m.isEnabled() ? 1f : 0f);
				if (t > 0.02f) Draw.round(g, x + 3, y, w - 6, ROW - 1, 4, c(Theme.withAlpha(acc, (int) (0xA0 * t))), c(Theme.withAlpha(acc2, (int) (0x60 * t))), Draw.ALL);
				float hv = smooth(m.name + "~hover", hover ? 1f : 0f);
				if (hv > 0.02f) Draw.round(g, x + 3, y, w - 6, ROW - 1, 4, c(((int) (0x30 * hv) << 24) | 0xFFFFFF));
				if (m.isEnabled()) g.fill(x + 3, y + 3, x + 5, y + ROW - 4, c(0xFFFFFFFF));
				if (!net.nexoria.client.core.License.allowed(m)) g.fill(x + w - 15, y + 5, x + w - 12, y + 8, c(0xFFFFD24D)); // gold dot = Pro
				String name = listening == m ? "press a key..." : m.name;
				String key = m.getKey() >= 0 ? keyName(m.getKey()) : "";
				int kw = key.isEmpty() || font.width(name) + font.width(key) + 20 > w ? 0 : font.width(key);
				if (kw > 0) text(g, font, key, x + w - 13 - kw, y + 3, 0xFF8E8EA8);
				label(g, font, name, x + 8 + Math.round(hv * 2), y + 3, w - 19 - (kw > 0 ? kw + 4 : 0), m.isEnabled() ? 0xFFFFFFFF : 0xFFB0B0C8);
				text(g, font, selected == m ? "<" : ">", x + w - 9, y + 3, selected == m ? 0xFFFFFFFF : acc);
				if (hover) {
					tipText = m.description + (m.getKey() >= 0 ? " [" + keyName(m.getKey()) + "]" : "");
					tipOwner = m;
					if (rightClick || leftClick && mx >= x + w - 13) {
						selected = selected == m ? null : m;
						setScroll = 0;
						if (setX < 0 || inside(x + w / 2, y, setX, setY, SET_W, setH)) {
							setX = x + w + 4 + SET_W <= this.width ? x + w + 4 : x - SET_W - 4;
							setY = Math.min(y, this.height / 4);
						}
						consumed = true;
					} else if (leftClick) {
						m.toggle();
						consumed = true;
					} else if (midClick) {
						listening = m;
						consumed = true;
					}
				}
			}
			y += ROW;
		}
	}

	private void drawSearch(GuiGraphics g, Font font, int mx, int my, int acc, int acc2) {
		List<Module> list = modules(null);
		int w = 140;
		int x = (this.width - w) / 2;
		int y = 24;
		int content = Math.max(1, list.size()) * ROW;
		int view = Math.min(content, this.height - y - TITLE - 24);
		searchMax = Math.max(0, content - view);
		searchScroll = Math.max(0, Math.min(searchMax, searchScroll));
		frame(g, x, y, w, TITLE + view, acc, acc2);
		label(g, font, "Search: " + query + "_", x + 5, y + 4, w - 10, 0xFFFFFFFF);
		g.enableScissor(x + 1, y + TITLE, x + w - 1, y + TITLE + view - 1);
		if (list.isEmpty()) text(g, font, "No modules found", x + 5, y + TITLE + 2, 0xFF6E6E8A);
		drawRows(g, font, list, x, y + TITLE - Math.round(searchScroll), w, y + TITLE, y + TITLE + view, mx, my, acc, acc2);
		g.disableScissor();
	}

	private void drawSettings(GuiGraphics g, Font font, int mx, int my, int acc, int acc2) {
		Module m = selected;
		List<String> desc = wrap(font, m.description, SET_W - 14);
		int content = 36 + desc.size() * 10 + 4; // description, keybind, favorite
		for (Setting s : m.settings) content += rowHeight(s);
		content += 20; // reset
		int view = Math.max(0, Math.min(content, this.height - TITLE - 30));
		setH = TITLE + view;
		setX = Math.max(0, Math.min(this.width - SET_W, setX));
		setY = Math.max(0, Math.min(this.height - setH - 14, setY));
		setMax = Math.max(0, content - view);
		setScroll = Math.max(0, Math.min(setMax, setScroll));

		int x = setX, y0 = setY;
		frame(g, x, y0, SET_W, setH, acc, acc2);
		label(g, font, m.name, x + 5, y0 + 4, SET_W - 22, 0xFFFFFFFF);
		text(g, font, "x", x + SET_W - 10, y0 + 3, 0xFFFF7080);
		if (leftClick && inside(mx, my, x, y0, SET_W, TITLE)) {
			if (mx >= x + SET_W - 14) {
				selected = null;
				listening = null;
				return;
			}
			dragSet = true;
			dwx = mx - x;
			dwy = my - y0;
			consumed = true;
		}

		int top = y0 + TITLE, bottom = y0 + setH - 1;
		int rx = x + 3, rw = SET_W - 6;
		g.enableScissor(x + 1, top, x + SET_W - 1, bottom);
		int y = top + 2 - Math.round(setScroll);
		for (String line : desc) {
			text(g, font, line, rx + 5, y + 2, 0xFF8E8EA8);
			y += 10;
		}
		y += 4;

		boolean kh = !consumed && my >= top && my < bottom && inside(mx, my, rx, y, rw, 16);
		if (kh) g.fill(rx, y, rx + rw, y + 16, c(0x20FFFFFF));
		text(g, font, "Keybind", rx + 5, y + 4, 0xFFE4E4F4);
		String kn = listening == m ? "..." : m.getKey() >= 0 ? keyName(m.getKey()) : "NONE";
		text(g, font, kn, rx + rw - 5 - font.width(kn), y + 4, acc);
		if (kh && leftClick) {
			listening = m;
			consumed = true;
		} else if (kh && rightClick) {
			m.setKey(-1);
			Config.save();
			consumed = true;
		}
		y += 17;

		boolean fh = !consumed && my >= top && my < bottom && inside(mx, my, rx, y, rw, 16);
		if (fh) g.fill(rx, y, rx + rw, y + 16, c(0x20FFFFFF));
		text(g, font, "Favorite", rx + 5, y + 4, 0xFFE4E4F4);
		drawSwitch(g, rx + rw - 27, y + 3, smooth(m.name + "~fav", m.favorite.get() ? 1f : 0f), acc);
		if (fh && leftClick) {
			m.favorite.toggle();
			Config.save();
			consumed = true;
		}
		y += 19;

		for (Setting s : m.settings) {
			int h = rowHeight(s);
			if (y + h >= top && y <= bottom) drawSetting(g, font, s, rx, y, rw, h, mx, my, top, bottom, acc, acc2);
			y += h;
		}

		boolean rh = !consumed && my >= top && my < bottom && inside(mx, my, rx, y + 2, rw, 16);
		g.fill(rx, y + 2, rx + rw, y + 18, c(rh ? 0x38FF5566 : 0x1CFFFFFF));
		String reset = "Reset all options";
		text(g, font, reset, rx + rw / 2 - font.width(reset) / 2, y + 6, 0xFFB8B8CC);
		if (rh && leftClick) {
			for (Setting s : m.settings) s.reset();
			Config.save();
			consumed = true;
		}
		g.disableScissor();
	}

	private void drawSetting(GuiGraphics g, Font font, Setting s, int rx, int y, int rw, int h, int mx, int my, int clipTop, int clipBottom, int acc, int acc2) {
		boolean hover = !consumed && my >= clipTop && my < clipBottom && inside(mx, my, rx, y, rw, h - 2);
		if (hover) {
			Draw.round(g, rx, y, rw, h - 2, 4, c(0x18FFFFFF));
			tipText = Tips.get(selected, s);
			tipOwner = s;
		}
		int lx = rx + 8;
		int re = rx + rw - 8;

		// middle click on any option puts it back to its default
		if (hover && midClick) {
			s.reset();
			Config.save();
			consumed = true;
		}

		if (s instanceof ActionSetting act) {
			// a button: runs a command (or opens a dialog that asks for its input)
			if (hover) Draw.round(g, rx + 3, y + 1, rw - 6, h - 4, 7, c(Theme.withAlpha(acc, 0x90))); // accent ring
			Draw.round(g, rx + 4, y + 2, rw - 8, h - 6, 6, c(hover ? 0xF22A2A48 : 0xF21D1D32));
			int lw = font.width(act.name);
			text(g, font, act.name, rx + rw / 2 - lw / 2, y + h / 2 - 5, hover ? 0xFFFFFFFF : 0xFFD0D0E4);
			if (hover && leftClick && !consumed) {
				consumed = true;
				Minecraft.getInstance().execute(act.run); // after this frame, so a dialog opening can't interfere with drawing
			}
		} else if (s instanceof BoolSetting b) {
			float t = smooth(s, b.get() ? 1f : 0f);
			text(g, font, s.name, lx, y + 5, 0xFFE4E4F4);
			drawSwitch(g, re - 22, y + 4, t, acc);
			if (hover && leftClick) {
				b.toggle();
				Config.save();
				consumed = true;
			}
		} else if (s instanceof NumberSetting n) {
			text(g, font, s.name, lx, y + 4, 0xFFE4E4F4);
			String v = fmt(n.get());
			int vw = font.width(v) + 8;
			Draw.round(g, re - vw, y + 2, vw, 12, 5, c(Theme.withAlpha(acc, 0x38)));
			text(g, font, v, re - vw + 4, y + 4, 0xFFFFFFFF);

			int tw = re - lx;
			int ty = y + 19;
			float frac = (float) ((n.get() - n.min) / (n.max - n.min));
			float sf = smooth(s, frac);
			Draw.round(g, lx, ty, tw, 5, 2, c(0x66000000));
			int fw = Math.max(4, Math.round(tw * sf));
			Draw.hGradient(g, lx, ty, fw, 5, c(acc), c(acc2));
			int kx = lx + Math.max(4, Math.min(tw - 4, fw));
			if (hover || dragging == n) Draw.circle(g, kx, ty + 2, 7, c(Theme.withAlpha(acc, 0x55)));
			Draw.circle(g, kx, ty + 2, 5, c(0xFFFFFFFF));
			Draw.circle(g, kx, ty + 2, 2, c(acc));
			if (hover && leftClick) {
				dragging = n;
				dragX = lx;
				dragW = tw;
				consumed = true;
			}
		} else if (s instanceof ColorSetting cs) {
			text(g, font, s.name, lx, y + 4, 0xFFE4E4F4);
			Draw.round(g, re - 28, y + 3, 28, 12, 3, 0xFF000000 | cs.rgb());
			int tw = re - lx;
			float[] marks = {cs.hue(), cs.saturation(), cs.brightness()};
			for (int strip = 0; strip < 3; strip++) {
				int sy = y + 19 + strip * 10;
				int segs = 40;
				for (int i = 0; i < segs; i++) {
					float f = i / (float) (segs - 1);
					int rgb = strip == 0 ? Mth.hsvToRgb(f, 1f, 1f) : strip == 1 ? Mth.hsvToRgb(cs.hue(), f, cs.brightness()) : Mth.hsvToRgb(cs.hue(), cs.saturation(), f);
					g.fill(lx + tw * i / segs, sy, lx + tw * (i + 1) / segs, sy + 6, 0xFF000000 | (rgb & 0xFFFFFF));
				}
				int mx2 = lx + Math.round(tw * marks[strip]);
				g.fill(mx2 - 1, sy - 1, mx2 + 1, sy + 7, 0xFFFFFFFF);
				if (!consumed && leftClick && inside(mx, my, lx, sy - 2, tw, 10) && my >= clipTop && my < clipBottom) {
					dragColor = cs;
					dragStrip = strip;
					dragX = lx;
					dragW = tw;
					consumed = true;
				}
			}
		} else if (s instanceof ModeSetting md) {
			text(g, font, s.name, lx, y + 5, 0xFFE4E4F4);
			int chipsWidth = 0;
			for (String mode : md.modes) chipsWidth += font.width(mode) + 10;
			if (md.modes.length >= 2 && md.modes.length <= 4 && chipsWidth <= re - lx - font.width(s.name) - 10) {
				int cx = re - chipsWidth;
				Draw.round(g, cx - 2, y + 2, chipsWidth + 2, 15, 6, c(0x55000000));
				for (String mode : md.modes) {
					int cw = font.width(mode) + 8;
					boolean chosen = md.is(mode);
					boolean chipHover = !consumed && my >= clipTop && my < clipBottom && inside(mx, my, cx, y + 3, cw, 13);
					if (chosen) Draw.round(g, cx, y + 3, cw, 13, 5, c(Theme.withAlpha(acc, 0xD0)));
					else if (chipHover) Draw.round(g, cx, y + 3, cw, 13, 5, c(0x30FFFFFF));
					text(g, font, mode, cx + 4, y + 5, chosen ? 0xFFFFFFFF : 0xFFB0B0C8);
					if (chipHover && leftClick) {
						md.set(mode);
						Config.save();
						consumed = true;
					}
					cx += cw + 2;
				}
				return;
			}
			String v = md.get();
			int vw = font.width(v) + 22;
			Draw.round(g, re - vw, y + 3, vw, 13, 5, c(Theme.withAlpha(acc, 0x48)));
			text(g, font, "<", re - vw + 4, y + 5, 0xFFC8C8DC);
			text(g, font, v, re - vw + 11, y + 5, 0xFFFFFFFF);
			text(g, font, ">", re - 9, y + 5, 0xFFC8C8DC);
			if (hover && (leftClick || rightClick)) {
				if (leftClick) md.next(); else md.prev();
				Config.save();
				consumed = true;
			}
		}
	}

	// ------------------------------------------------------------------ bottom bar + helpers

	private void drawBar(GuiGraphics g, Font font, int mx, int my, int acc, int acc2) {
		int y = this.height - 13;
		g.fill(0, y, this.width, this.height, c(0xD80B0B15));

		String theme = "Theme: " + Theme.name();
		int tw = font.width(theme) + 8;
		boolean th = inside(mx, my, 0, y, tw, 13);
		if (th) g.fill(0, y, tw, this.height, c(Theme.withAlpha(acc, 0x60)));
		text(g, font, theme, 4, y + 3, acc);
		if (th && leftClick && ClientModule.INSTANCE != null) {
			ClientModule.INSTANCE.theme.next();
			Config.save();
		}

		String msg;
		int color = 0xFF8E8EA8;
		if (License.enabled() && !License.isValid()) {
			msg = "Unlicensed: .license <key>";
			color = 0xFFFF5566;
		} else if (Commands.recent(7000) != null) {
			msg = Commands.recent(7000);
			color = 0xFFFFFFFF;
		} else {
			msg = "LMB toggle  RMB settings  MMB bind  Type to search";
		}
		String reset = "Reset layout";
		int rw = font.width(reset) + 8;
		int rx = this.width - rw;
		boolean rh = inside(mx, my, rx, y, rw, 13);
		if (rh) g.fill(rx, y, this.width, this.height, c(Theme.withAlpha(acc, 0x60)));
		text(g, font, reset, rx + 4, y + 3, acc);
		if (rh && leftClick) {
			for (Category cat : Category.values()) {
				GuiState.Panel p = GuiState.get(cat);
				p.x = -1;
				p.collapsed = false;
			}
			SCROLL.clear();
			selected = null;
			layout();
			Config.save();
		}
		label(g, font, msg, tw + 6, y + 3, this.width - tw - rw - 10, color);
	}

	/** Word-wrapped tooltip box next to the cursor; appears after the mouse rests on a row for a moment. */
	private void drawTip(GuiGraphics g, Font font, int mx, int my, int acc) {
		if (tipText == null || tipOwner == null) {
			lastTipOwner = null;
			return;
		}
		long now = System.currentTimeMillis();
		if (tipOwner != lastTipOwner) {
			lastTipOwner = tipOwner;
			tipSince = now;
		}
		if (now - tipSince < 300) return;

		int maxW = Math.max(80, Math.min(170, this.width - 24));
		java.util.List<String> lines = wrap(font, tipText, maxW);
		int w = 0;
		for (String l : lines) w = Math.max(w, font.width(l));
		int h = lines.size() * 10 + 8;
		int bw = w + 12;
		int bx = mx + 12;
		int by = my + 12;
		if (bx + bw > this.width - 4) bx = mx - bw - 8;
		if (by + h > this.height - 4) by = this.height - 4 - h;
		bx = Math.max(4, bx);
		by = Math.max(4, by);

		Draw.round(g, bx - 1, by - 1, bw + 2, h + 2, 4, c(Theme.withAlpha(acc, 0x90)));
		Draw.round(g, bx, by, bw, h, 4, c(0xF2101018));
		int ty = by + 4;
		for (String l : lines) {
			text(g, font, l, bx + 6, ty, 0xFFE4E4F4);
			ty += 10;
		}
	}

	private static java.util.List<String> wrap(Font font, String s, int maxW) {
		java.util.List<String> out = new java.util.ArrayList<>();
		StringBuilder line = new StringBuilder();
		for (String word : s.split(" ")) {
			String trial = line.length() == 0 ? word : line + " " + word;
			if (line.length() > 0 && font.width(trial) > maxW) {
				out.add(line.toString());
				line = new StringBuilder(word);
			} else {
				line = new StringBuilder(trial);
			}
		}
		if (line.length() > 0) out.add(line.toString());
		return out;
	}

	private void drawSwitch(GuiGraphics g, int x, int y, float t, int acc) {
		if (t > 0.05f) Draw.round(g, x - 2, y - 2, 26, 14, 7, c(Theme.withAlpha(acc, (int) (0x40 * t)))); // glow while on
		Draw.round(g, x, y, 22, 10, 5, c(Theme.lerp(0xFF2B2B40, acc, t)));
		int kx = x + 1 + Math.round(t * 12);
		Draw.circle(g, kx + 4, y + 6, 4, c(0x50000000)); // knob shadow
		Draw.circle(g, kx + 4, y + 5, 4, c(0xFFFFFFFF));
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		float d = (float) (scrollY * ROW * 2);
		if (selected != null && inside(lastMx, lastMy, setX, setY, SET_W, setH)) {
			setScroll = Math.max(0, Math.min(setMax, setScroll - d));
		} else if (!query.isEmpty()) {
			searchScroll = Math.max(0, Math.min(searchMax, searchScroll - d));
		} else {
			for (int i = ORDER.size() - 1; i >= 0; i--) {
				Category cat = ORDER.get(i);
				GuiState.Panel p = GuiState.get(cat);
				if (inside(lastMx, lastMy, p.x, p.y, PW, heights.getOrDefault(cat, TITLE))) {
					SCROLL.put(cat, Math.max(0, Math.min(maxScroll.getOrDefault(cat, 0f), SCROLL.getOrDefault(cat, 0f) - d)));
					break;
				}
			}
		}
		return true;
	}

	public boolean isPauseScreen() {
		return false;
	}

	private static float smooth(Object key, float target) {
		float[] a = ANIM.get(key);
		if (a == null) {
			a = new float[] {target};
			ANIM.put(key, a);
		}
		a[0] += (target - a[0]) * 0.3f;
		return a[0];
	}

	private static int rowHeight(Setting s) {
		if (s instanceof ActionSetting) return H_ACTION;
		if (s instanceof ColorSetting) return H_COLOR;
		if (s instanceof NumberSetting) return H_NUM;
		if (s instanceof ModeSetting) return H_MODE;
		return H_BOOL;
	}

	private static boolean inside(int mx, int my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	private static String fmt(double v) {
		return v == Math.floor(v) ? String.valueOf((int) v) : String.format("%.2f", v);
	}

	private static String keyName(int key) {
		switch (key) {
			case GLFW.GLFW_KEY_RIGHT_SHIFT: return "RSHIFT";
			case GLFW.GLFW_KEY_LEFT_SHIFT: return "LSHIFT";
			case GLFW.GLFW_KEY_RIGHT_CONTROL: return "RCTRL";
			case GLFW.GLFW_KEY_LEFT_CONTROL: return "LCTRL";
			case GLFW.GLFW_KEY_RIGHT_ALT: return "RALT";
			case GLFW.GLFW_KEY_LEFT_ALT: return "LALT";
			case GLFW.GLFW_KEY_SPACE: return "SPACE";
			case GLFW.GLFW_KEY_TAB: return "TAB";
			case GLFW.GLFW_KEY_ENTER: return "ENTER";
			case GLFW.GLFW_KEY_END: return "END";
			case GLFW.GLFW_KEY_HOME: return "HOME";
			case GLFW.GLFW_KEY_UP: return "UP";
			case GLFW.GLFW_KEY_DOWN: return "DOWN";
			case GLFW.GLFW_KEY_LEFT: return "LEFT";
			case GLFW.GLFW_KEY_RIGHT: return "RIGHT";
			default: break;
		}
		if (key >= GLFW.GLFW_KEY_F1 && key <= GLFW.GLFW_KEY_F12) return "F" + (key - GLFW.GLFW_KEY_F1 + 1);
		String n = GLFW.glfwGetKeyName(key, 0);
		return n != null ? n.toUpperCase() : "#" + key;
	}
}
