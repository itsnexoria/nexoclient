package net.nexoria.client.gui;

import net.nexoria.client.core.Commands;
import net.nexoria.client.setting.ActionSetting;
import net.nexoria.client.setting.ColorSetting;
import java.util.ArrayList;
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
 * ClickGUI v3: one window. Left = category tabs, middle = modules, right = settings of the selected module.
 * Input is polled from GLFW each frame (independent of Screen input-event signatures).
 *
 *  Type anywhere to search all modules.
 *  Middle list: click = select, switch (or right click) = toggle, middle click = bind a key.
 *  Right pane: change settings, drag sliders, set keybind. Mouse wheel scrolls the pane under the cursor.
 *  Drag the logo area (top-left) to move the window.
 */
public class ClickGuiScreen extends Screen {
	private static final int SW = 110;
	private static final int ROW = 22;
	private static final int FOOT = 20;
	private static final int PAD = 8;
	private static final int H_BOOL = 20, H_MODE = 20, H_NUM = 30, H_BIND = 20, H_COLOR = 52, H_RESET = 26, H_ACTION = 24;

	private static Category tab = Category.COMBAT;
	private static Module selected;
	private static float listScroll, listTarget, setScroll, setTarget;
	private static int winX = Integer.MIN_VALUE, winY;
	private static final Map<Object, float[]> ANIM = new HashMap<>();
	private static final int[] TYPE_KEYS = buildTypeKeys();

	private static Module fitMod;
	private static int fitW;
	private static String fitStr = "";

	// per-frame geometry
	private int x0, y0, W, H, midX, MW, rightX, RW;

	private boolean left, leftClick, rightClick, midClick;
	private boolean leftWas, rightWas, midWas;
	private boolean firstFrame = true;
	private boolean shiftReleased;
	private boolean consumed;

	// tooltip for whatever row the mouse is on (drawn last, on top of everything)
	private String tipText;
	private Object tipOwner, lastTipOwner;
	private long tipSince;
	private final boolean[] keyState = new boolean[GLFW.GLFW_KEY_LAST + 1];

	private Module listening;
	private NumberSetting dragging;
	private ColorSetting dragColor;
	private int dragStrip;
	private int dragX, dragW;
	private boolean draggingWin;
	private int dwx, dwy;
	private int lastMx, lastMy;

	private String query = "";
	private String cacheKey = "";
	private final List<Module> cache = new ArrayList<>();
	private float open;
	private float af = 1f;

	public ClickGuiScreen() {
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

	/** Module order in the middle column, from Client > GUI Module Order. */
	/** Changes whenever a module is switched on or off, so the "Enabled First" order stays current. */
	private static int enabledSignature() {
		int h = 0;
		for (Module m : ModuleManager.MODULES) h = h * 31 + (m.isEnabled() ? 1 : 0);
		return h;
	}

	private static String sortMode() {
		return ClientModule.INSTANCE == null ? "Default" : ClientModule.INSTANCE.guiOrder.get();
	}

	private List<Module> visible() {
		String key = tab.name() + "|" + query + "|" + sortMode() + "|" + ("Enabled First".equals(sortMode()) ? enabledSignature() : "");
		if (!key.equals(cacheKey)) {
			cacheKey = key;
			cache.clear();
			String q = query.toLowerCase();
			for (Module m : ModuleManager.MODULES) {
				if (q.isEmpty() ? inTab(m, tab) : matches(m, q)) cache.add(m);
			}
			if ("Alphabetical".equals(sortMode())) cache.sort(java.util.Comparator.comparing((Module m) -> m.name));
			else if ("Enabled First".equals(sortMode())) cache.sort(java.util.Comparator.comparing((Module m) -> !m.isEnabled()));
		}
		return cache;
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float delta) {
		Minecraft mc = Minecraft.getInstance();
		Font font = mc.font;
		long handle = mc.getWindow().handle();
		lastMx = mx;
		lastMy = my;

		open += (1f - open) * 0.25f;
		af = open;

		// ---- input polling ----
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
			if (dragging != null || dragColor != null) {
				dragging = null;
				dragColor = null;
				Config.save();
			}
			draggingWin = false;
		}

		// typing = search
		for (int k : TYPE_KEYS) {
			boolean down = GLFW.glfwGetKey(handle, k) == GLFW.GLFW_PRESS;
			if (down && !keyState[k] && !firstFrame && listening == null) type(k);
			keyState[k] = down;
		}

		// keybind capture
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

		// ---- geometry ----
		W = Math.min(580, this.width - 16);
		H = Math.min(350, this.height - 16);
		if (winX == Integer.MIN_VALUE) {
			winX = (this.width - W) / 2;
			winY = (this.height - H) / 2;
		}
		if (draggingWin && left) {
			winX = mx - dwx;
			winY = my - dwy;
		}
		winX = Math.max(0, Math.min(Math.max(0, this.width - W), winX));
		winY = Math.max(0, Math.min(Math.max(0, this.height - H), winY));
		x0 = winX;
		y0 = winY;
		MW = (W - SW) * 45 / 100;
		midX = x0 + SW;
		rightX = midX + MW;
		RW = W - SW - MW;

		int acc = Theme.accent();
		int acc2 = Theme.accent2();

		List<Module> list = visible();
		if (selected == null || !list.contains(selected)) {
			selected = list.isEmpty() ? null : list.get(0);
			setScroll = 0;
			setTarget = 0;
		}

		// ---- window ----
		g.fill(0, 0, this.width, this.height, c(0x98000000));
		Draw.round(g, x0 - 1, y0 - 1, W + 2, H + 2, 5, c(Theme.withAlpha(acc, 0x70)));
		Draw.round(g, x0, y0, W, H, 4, c(0xF20D0D16));
		Draw.round(g, x0, y0, SW, H, 4, c(0xF2090910), c(0xF2090910), Draw.LEFT);
		g.fill(midX - 1, y0 + 6, midX, y0 + H - 6, c(0x26FFFFFF));
		g.fill(rightX - 1, y0 + 8, rightX, y0 + H - FOOT - 4, c(0x1CFFFFFF));

		drawSidebar(g, font, mx, my, acc, acc2);
		drawMiddle(g, font, mx, my, list, acc);
		drawRight(g, font, mx, my, acc, acc2);
		drawFooter(g, font, acc);
		drawTip(g, font, mx, my, acc);

		// ---- slider drag ----
		if (dragging != null && left && dragW > 0) {
			double frac = Math.max(0, Math.min(1, (mx - dragX) / (double) dragW));
			dragging.set(dragging.min + frac * (dragging.max - dragging.min));
		}

		if (dragColor != null && left && dragW > 0) {
			dragColor.setComponent(dragStrip, (float) Math.max(0, Math.min(1, (mx - dragX) / (double) dragW)));
		}

		// ---- close with right shift (after it was released once since opening) ----
		boolean shift = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
		if (!shift) shiftReleased = true;
		if (shift && shiftReleased && listening == null) this.onClose();
	}

	private void type(int k) {
		if (k == GLFW.GLFW_KEY_BACKSPACE) {
			if (!query.isEmpty()) query = query.substring(0, query.length() - 1);
		} else if (query.length() < 24) {
			if (k >= GLFW.GLFW_KEY_A && k <= GLFW.GLFW_KEY_Z) query += (char) ('a' + (k - GLFW.GLFW_KEY_A));
			else if (k >= GLFW.GLFW_KEY_0 && k <= GLFW.GLFW_KEY_9) query += (char) ('0' + (k - GLFW.GLFW_KEY_0));
			else if (k == GLFW.GLFW_KEY_SPACE) query += ' ';
			else if (k == GLFW.GLFW_KEY_MINUS) query += '-';
		}
		listTarget = 0;
		listScroll = 0;
	}

	// ------------------------------------------------------------------ sidebar

	private void drawSidebar(GuiGraphics g, Font font, int mx, int my, int acc, int acc2) {
		// logo + window drag handle
		if (af > 0.08f) {
			Draw.scaledText(g, font, "NEXO", x0 + 14, y0 + 10, 1.6f, c(acc));
			g.drawString(font, "CLIENT", x0 + 15, y0 + 28, c(0xFF8E8EA8), true);
		}
		if (!consumed && leftClick && inside(mx, my, x0, y0, SW, 40)) {
			draggingWin = true;
			dwx = mx - winX;
			dwy = my - winY;
			consumed = true;
		}

		boolean searching = !query.isEmpty();
		int ty = y0 + 48;
		for (Category cat : Category.values()) {
			boolean sel = !searching && cat == tab;
			boolean hover = !consumed && inside(mx, my, x0 + 6, ty, SW - 12, 21);
			if (sel) {
				Draw.round(g, x0 + 6, ty, SW - 12, 21, 4, c(Theme.withAlpha(acc, 0x48)));
				g.fill(x0 + 6, ty + 4, x0 + 8, ty + 17, c(acc));
			} else if (hover) {
				Draw.round(g, x0 + 6, ty, SW - 12, 21, 4, c(0x1CFFFFFF));
			}
			text(g, font, cat.label, x0 + 16, ty + 6, sel ? 0xFFFFFFFF : 0xFF9A9AB4);

			int on = 0;
			for (Module m : ModuleManager.MODULES) if (inTab(m, cat) && m.isEnabled()) on++;
			if (on > 0) {
				String n = String.valueOf(on);
				int cw = font.width(n) + 8;
				Draw.round(g, x0 + SW - 8 - cw, ty + 5, cw, 11, 5, c(Theme.withAlpha(acc, 0x70)));
				text(g, font, n, x0 + SW - 8 - cw + 4, ty + 6, 0xFFFFFFFF);
			}

			if (hover && leftClick) {
				tab = cat;
				query = "";
				listTarget = 0;
				listScroll = 0;
				consumed = true;
			}
			ty += 24;
		}

		// theme chip
		int cy = y0 + H - FOOT - 26;
		boolean hover = !consumed && inside(mx, my, x0 + 6, cy, SW - 12, 22);
		Draw.round(g, x0 + 6, cy, SW - 12, 22, 4, c(hover ? 0x30FFFFFF : 0x1CFFFFFF));
		Draw.circle(g, x0 + 18, cy + 11, 5, c(acc));
		Draw.circle(g, x0 + 18, cy + 11, 3, c(acc2));
		text(g, font, Theme.name(), x0 + 28, cy + 7, 0xFFE4E4F4);
		if (hover && leftClick && ClientModule.INSTANCE != null) {
			ClientModule.INSTANCE.theme.next();
			Config.save();
			consumed = true;
		}
	}

	// ------------------------------------------------------------------ middle (module list)

	private void drawMiddle(GuiGraphics g, Font font, int mx, int my, List<Module> list, int acc) {
		// search box
		int bx = midX + PAD;
		int bw = MW - 2 * PAD;
		int by = y0 + 8;
		Draw.round(g, bx - 1, by - 1, bw + 2, 19, 5, c(Theme.withAlpha(acc, query.isEmpty() ? 0x28 : 0x90)));
		Draw.round(g, bx, by, bw, 17, 4, c(0xF0121220));
		if (query.isEmpty()) {
			text(g, font, "Type to search...", bx + 7, by + 5, 0xFF6E6E8A);
		} else {
			boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
			text(g, font, query + (blink ? "_" : ""), bx + 7, by + 5, 0xFFFFFFFF);
		}

		int listTop = y0 + 32;
		int listBottom = y0 + H - FOOT - 2;
		int viewH = listBottom - listTop;
		int contentH = list.size() * ROW;
		float maxScroll = Math.max(0, contentH - viewH);
		listTarget = Math.max(0, Math.min(maxScroll, listTarget));
		listScroll += (listTarget - listScroll) * 0.35f;
		int scroll = Math.round(listScroll);

		if (list.isEmpty()) {
			boolean emptyFavorites = tab == Category.FAVORITES && query.isEmpty();
			text(g, font, emptyFavorites ? "Nothing pinned yet" : "No modules found", midX + PAD + 4, listTop + 8, 0xFF6E6E8A);
			if (emptyFavorites) text(g, font, "Tick Favorite in a module's options", midX + PAD + 4, listTop + 20, 0xFF6E6E8A);
			return;
		}

		int rx = midX + PAD;
		int rw = MW - 2 * PAD;
		g.enableScissor(midX, listTop, rightX - 1, listBottom);
		for (int i = 0; i < list.size(); i++) {
			int ry = listTop + i * ROW - scroll;
			if (ry + ROW < listTop || ry > listBottom) continue;
			Module m = list.get(i);
			boolean sel = m == selected;
			boolean hover = !consumed && my >= listTop && my < listBottom && inside(mx, my, rx, ry, rw, ROW - 3);
			float t = smooth(m, m.isEnabled() ? 1f : 0f);

			if (sel) {
				Draw.round(g, rx, ry, rw, ROW - 3, 4, c(Theme.withAlpha(acc, 0x3C)));
				g.fill(rx, ry + 3, rx + 2, ry + ROW - 6, c(acc));
			} else if (hover) {
				Draw.round(g, rx, ry, rw, ROW - 3, 4, c(0x1CFFFFFF));
			}
			text(g, font, m.name, rx + 9, ry + 5, Theme.lerp(0xFF8E8EA8, 0xFFFFFFFF, t));

			int sx = rx + rw - 28;
			int sy = ry + 4;
			drawSwitch(g, sx, sy, t, acc);

			String kn = listening == m ? "..." : (m.getKey() >= 0 ? keyName(m.getKey()) : null);
			if (kn != null) {
				int kw = font.width(kn) + 6;
				Draw.round(g, sx - kw - 6, ry + 4, kw, 11, 4, c(0x55000000));
				text(g, font, kn, sx - kw - 3, ry + 5, listening == m ? acc : 0xFFB8B8D0);
			}

			if (hover) {
				if (leftClick) {
					if (inside(mx, my, sx - 3, sy - 3, 28, 16)) {
						m.toggle();
					} else if (selected != m) {
						selected = m;
						setScroll = 0;
						setTarget = 0;
					}
					consumed = true;
				} else if (rightClick) {
					m.toggle();
					consumed = true;
				} else if (midClick) {
					listening = m;
					consumed = true;
				}
			}
		}
		g.disableScissor();

		if (contentH > viewH) {
			int barH = Math.max(18, viewH * viewH / contentH);
			int barY = listTop + (int) ((viewH - barH) * (listScroll / maxScroll));
			Draw.round(g, rightX - 5, barY, 2, barH, 1, c(Theme.withAlpha(acc, 0x80)));
		}
	}

	// ------------------------------------------------------------------ right (settings)

	private void drawRight(GuiGraphics g, Font font, int mx, int my, int acc, int acc2) {
		int rx = rightX + PAD;
		int rw = RW - 2 * PAD;
		Module m = selected;
		if (m == null) return;

		// shrink long module names instead of letting them run over the edge of the pane
		float titleScale = Math.min(1.4f, rw / (float) Math.max(1, font.width(m.name)));
		if (af > 0.08f) Draw.scaledText(g, font, m.name, rx, y0 + 10, titleScale, c(0xFFFFFFFF));
		text(g, font, fit(font, m, rw), rx, y0 + 28, 0xFF8E8EA8);

		// enabled row
		int ey = y0 + 44;
		boolean eh = !consumed && inside(mx, my, rx, ey, rw, 22);
		Draw.round(g, rx, ey, rw, 22, 4, c(eh ? 0x2CFFFFFF : 0x1CFFFFFF));
		if (eh) {
			tipText = "Turns this module on or off.";
			tipOwner = "enabled";
		}
		text(g, font, "Enabled", rx + 8, ey + 7, 0xFFE4E4F4);
		drawSwitch(g, rx + rw - 30, ey + 6, smooth(m, m.isEnabled() ? 1f : 0f), acc);
		if (eh && leftClick) {
			m.toggle();
			consumed = true;
		}

		// keybind row
		int ky = y0 + 70;
		boolean kh = !consumed && inside(mx, my, rx, ky, rw, 22);
		Draw.round(g, rx, ky, rw, 22, 4, c(kh ? 0x2CFFFFFF : 0x1CFFFFFF));
		if (kh) {
			tipText = "Click, then press a key to bind this module. Right-click clears the bind.";
			tipOwner = "bind";
		}
		text(g, font, "Keybind", rx + 8, ky + 7, 0xFFE4E4F4);
		String kn = listening == m ? "press a key..." : (m.getKey() >= 0 ? keyName(m.getKey()) : "NONE");
		int kw = font.width(kn) + 12;
		Draw.round(g, rx + rw - kw - 6, ky + 4, kw, 14, 5, c(listening == m ? Theme.withAlpha(acc, 0x90) : 0x55000000));
		text(g, font, kn, rx + rw - kw, ky + 7, 0xFFFFFFFF);
		if (kh) {
			if (leftClick) {
				listening = m;
				consumed = true;
			} else if (rightClick) {
				m.setKey(-1);
				Config.save();
				consumed = true;
			}
		}

		// settings
		int sTop = y0 + 98;
		int sBottom = y0 + H - FOOT - 2;
		if (m.settings.isEmpty()) {
			text(g, font, "No settings", rx + 4, sTop + 4, 0xFF6E6E8A);
			return;
		}
		text(g, font, "SETTINGS", rx + 2, sTop - 2, 0xFF6E6E8A);
		sTop += 12;

		int viewH = sBottom - sTop;
		int contentH = 0;
		for (Setting s : m.settings) contentH += rowHeight(s);
		contentH += H_RESET;
		float maxScroll = Math.max(0, contentH - viewH);
		setTarget = Math.max(0, Math.min(maxScroll, setTarget));
		setScroll += (setTarget - setScroll) * 0.35f;
		int scroll = Math.round(setScroll);

		g.enableScissor(rightX, sTop, rightX + RW - 2, sBottom);
		int y = sTop - scroll;
		for (Setting s : m.settings) {
			int h = rowHeight(s);
			if (y + h >= sTop && y <= sBottom) drawSetting(g, font, s, rx, y, rw, h, mx, my, sTop, sBottom, acc, acc2);
			y += h;
		}
		// last row: put every option of this module back to its default
		if (y + H_RESET >= sTop && y <= sBottom) {
			boolean rh = !consumed && my >= sTop && my < sBottom && inside(mx, my, rx, y + 2, rw, 18);
			Draw.round(g, rx, y + 2, rw, 18, 4, c(rh ? 0x38FF5566 : 0x1CFFFFFF));
			String label = "Reset all options";
			text(g, font, label, rx + rw / 2 - font.width(label) / 2, y + 7, rh ? 0xFFFFB0B8 : 0xFFB8B8CC);
			if (rh) {
				tipText = "Puts every option of this module back to its default value.";
				tipOwner = "resetall";
				if (leftClick) {
					for (Setting s2 : m.settings) s2.reset();
					Config.save();
					consumed = true;
				}
			}
		}
		g.disableScissor();

		if (contentH > viewH) {
			int barH = Math.max(18, viewH * viewH / contentH);
			int barY = sTop + (int) ((viewH - barH) * (setScroll / maxScroll));
			Draw.round(g, rightX + RW - 5, barY, 2, barH, 1, c(Theme.withAlpha(acc, 0x80)));
		}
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
			Draw.round(g, rx + 4, y + 2, rw - 8, h - 6, 5, c(hover ? 0x44FFFFFF : 0x22FFFFFF));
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
			text(g, font, v, re - font.width(v), y + 4, acc);

			int tw = re - lx;
			int ty = y + 19;
			float frac = (float) ((n.get() - n.min) / (n.max - n.min));
			float sf = smooth(s, frac);
			Draw.round(g, lx, ty, tw, 4, 2, c(0x55000000));
			int fw = Math.max(4, Math.round(tw * sf));
			Draw.round(g, lx, ty, fw, 4, 2, c(acc));
			Draw.circle(g, lx + Math.max(3, Math.min(tw - 3, fw)), ty + 2, 4, c(0xFFFFFFFF));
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

	// ------------------------------------------------------------------ footer + helpers

	private static final String[] HINTS = {
		"Click: select   Switch / RMB: toggle   MMB: bind / reset option   Wheel: scroll   Type: search",
		"Click: select   RMB: toggle   MMB: bind   Type: search",
		"RMB: toggle   MMB: bind",
		"RMB: toggle"
	};

	private void drawFooter(GuiGraphics g, Font font, int acc) {
		int fy = y0 + H - FOOT + 2;
		g.fill(x0 + 8, y0 + H - FOOT - 2, x0 + W - 8, y0 + H - FOOT - 1, c(0x1CFFFFFF));

		// right side first (module count or licence warning), then fit the key hints into what is left
		int active = 0;
		for (Module m : ModuleManager.MODULES) if (m.isEnabled()) active++;
		String right;
		int rightColor;
		if (License.enabled() && !License.isValid()) {
			right = "Unlicensed: .license <key>";
			rightColor = 0xFFFF5566;
		} else {
			right = active + " on";
			rightColor = acc;
		}
		int rightW = font.width(right);
		int rightX0 = x0 + W - rightW - 10;
		text(g, font, right, rightX0, fy + 2, rightColor);

		int avail = rightX0 - 12 - (midX + PAD);
		// the result of the last command (from a button or from chat) takes the place of the key hints for a few seconds
		String status = Commands.recent(7000);
		if (status != null) {
			String t = status;
			while (t.length() > 4 && font.width(t) > avail) t = t.substring(0, t.length() - 4) + "...";
			text(g, font, t, midX + PAD, fy + 2, 0xFF9AD7FF);
			return;
		}
		for (String h : HINTS) {
			if (font.width(h) <= avail) {
				text(g, font, h, midX + PAD, fy + 2, 0xFF6E6E8A);
				break;
			}
		}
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
		Draw.round(g, x, y, 22, 10, 5, c(Theme.lerp(0xFF2A2A3C, acc, t)));
		int kx = x + 1 + Math.round(t * 12);
		Draw.circle(g, kx + 4, y + 5, 4, c(0xFFFFFFFF));
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		float d = (float) (scrollY * 26);
		if (lastMx >= rightX) setTarget -= d;
		else if (lastMx >= midX) listTarget -= d;
		return true;
	}

	public boolean isPauseScreen() {
		return false;
	}

	private String fit(Font font, Module m, int w) {
		if (m == fitMod && w == fitW) return fitStr;
		String s = m.description;
		if (font.width(s) > w) {
			while (s.length() > 1 && font.width(s + "...") > w) s = s.substring(0, s.length() - 1);
			s = s + "...";
		}
		fitMod = m;
		fitW = w;
		fitStr = s;
		return s;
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
