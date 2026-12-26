package net.nexoria.client.gui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.nexoria.client.core.Category;
import net.nexoria.client.NexoClient;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.core.ModuleManager;
import net.nexoria.client.core.Tps;
import net.nexoria.client.modules.ClientModule;

public final class Hud {
	private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");
	private static final Map<Module, Float> ANIM = new HashMap<>();

	private Hud() {}

	public static void register() {
		HudElementRegistry.attachElementAfter(
			VanillaHudElements.MISC_OVERLAYS,
			Identifier.fromNamespaceAndPath(NexoClient.MOD_ID, "hud"),
			Hud::render);
	}

	private static void render(GuiGraphics g, DeltaTracker tracker) {
		Minecraft mc = Minecraft.getInstance();
		ClientModule cm = ClientModule.INSTANCE;
		if (mc.player == null || mc.level == null || mc.options.hideGui) return;

		// 2D overlay modules (ESP boxes, tracers, nametags, waypoints, radar...)
		float pt = tracker.getGameTimeDeltaPartialTick(true);
		boolean began = false;
		for (Module m : ModuleManager.MODULES) {
			if (m.isEnabled() && m instanceof Renderable r) {
				if (!began) {
					Projector.begin(pt);
					began = true;
				}
				try {
					long t0 = System.nanoTime();
					r.render2D(g, pt);
					m.renderMicros = m.renderMicros * 0.95 + ((System.nanoTime() - t0) / 1000.0) * 0.05;
				} catch (Throwable t) {
					ModuleManager.LOGGER.error("Overlay {} crashed, disabling it", m.name, t);
					m.setEnabled(false);
				}
			}
		}

		if (cm == null || !cm.isEnabled()) {
			Notifications.render(g, mc);
			return;
		}
		Font font = mc.font;
		LocalPlayer p = mc.player;
		int lh = font.lineHeight;
		int acc = Theme.accent();
		int acc2 = Theme.accent2();

		int y = 5;
		if (cm.watermark.get()) {
			String a = "Nexo";
			String b = " Client";
			int w = font.width(a) + font.width(b) + 16;
			int h = lh + 8;
			Draw.shadow(g, 5, y, w, h, 5, 0x10);
			Draw.round(g, 5, y, w, h, 5, 0xC0101018);
			Draw.round(g, 5, y, 3, h, 1, acc, acc2, Draw.LEFT);
			g.drawString(font, a, 13, y + 4, acc, true);
			g.drawString(font, b, 13 + font.width(a), y + 4, 0xFFFFFFFF, true);
			y += h + 4;
		}

		List<String> lines = new ArrayList<>();
		if (cm.coords.get()) {
			lines.add(String.format("XYZ  %.0f  %.0f  %.0f   %s", p.getX(), p.getY(), p.getZ(), p.getDirection().getName()));
		}
		if (cm.info.get()) {
			double dx = p.getX() - p.xo;
			double dz = p.getZ() - p.zo;
			double bps = Math.sqrt(dx * dx + dz * dz) * 20.0;
			ClientPacketListener conn = mc.getConnection();
			PlayerInfo pi = conn == null ? null : conn.getPlayerInfo(p.getUUID());
			String ping = pi == null ? "--" : pi.getLatency() + "ms";
			lines.add(String.format("Ping %s    %.1f b/s", ping, bps));
		}
		if (cm.otherDim.get()) {
			boolean nether = mc.level.dimension() == Level.NETHER;
			double k = nether ? 8.0 : 1.0 / 8.0;
			lines.add(String.format("%s  %.0f  %.0f", nether ? "Overworld" : "Nether", p.getX() * k, p.getZ() * k));
		}
		if (cm.tps.get() && !mc.hasSingleplayerServer()) {
			float tps = Tps.get();
			lines.add(tps < 0 ? "TPS  --" : String.format("TPS  %.1f", tps));
			if (Tps.silence() > 2000) lines.add(String.format("Server not responding  %.1fs", Tps.silence() / 1000.0));
		}
		if (cm.fps.get()) lines.add("FPS  " + mc.getFps());
		if (cm.clock.get()) lines.add(LocalTime.now().format(CLOCK));
		int panelColor = (Math.round(255 * cm.hudOpacity.getInt() / 100f) << 24) | 0x101018;
		for (String s : lines) {
			int w = font.width(s) + 12;
			int h = lh + 5;
			Draw.round(g, 5, y, w, h, 4, panelColor);
			Draw.round(g, 5, y + 3, 2, h - 6, 1, acc);
			g.drawString(font, s, 11, y + 3, 0xFFC8C8DC, true);
			y += h + 2;
		}

		if (cm.arrayList.get()) drawArrayList(g, mc, font, lh, cm.listSide.is("Left"), y + 2);
		HudExtras.render(g, mc, cm);
		Notifications.render(g, mc);
	}

	private static void drawArrayList(GuiGraphics g, Minecraft mc, Font font, int lh, boolean leftSide, int panelBottom) {
		// animate every module towards its on/off state
		List<Module> shown = new ArrayList<>();
		for (Module m : ModuleManager.MODULES) {
			if (m instanceof ClientModule || !m.showInList.get()) continue;
			if (ClientModule.INSTANCE != null && ClientModule.INSTANCE.hideRender.get() && m.category == Category.RENDER) continue;
			float cur = ANIM.getOrDefault(m, 0f);
			cur += ((m.isEnabled() ? 1f : 0f) - cur) * 0.2f;
			if (!m.isEnabled() && cur < 0.02f) cur = 0f;
			ANIM.put(m, cur);
			if (cur > 0f) shown.add(m);
		}
		if (ClientModule.INSTANCE != null && ClientModule.INSTANCE.listSort.is("Alphabetical")) shown.sort(Comparator.comparing((Module m) -> m.name));
		else shown.sort(Comparator.comparingInt((Module m) -> font.width(m.name) + font.width(suffix(m))).reversed());

		int screenW = mc.getWindow().getGuiScaledWidth();
		int rowH = lh + 4;
		// stay below the vanilla potion icons in the top-right corner
		float y = leftSide ? panelBottom : mc.player.getActiveEffects().isEmpty() ? 4 : 56;
		int i = 0;
		for (Module m : shown) {
			float t = ANIM.get(m);
			String info = suffix(m);
			int w = font.width(m.name) + font.width(info) + 10;
			int x = leftSide ? 3 - Math.round(w * (1f - t)) : screenW - Math.round(w * t) - 3;
			int yy = Math.round(y);
			int c1 = Theme.lerp(Theme.accent(i * 3), Theme.accent2(i * 3), 0.0f);
			int c2 = Theme.accent2(i * 3);

			Draw.round(g, x, yy, w, rowH, 4, Theme.mulAlpha(0xC0101018, t), Theme.mulAlpha(0xC0101018, t), leftSide ? Draw.RIGHT : Draw.LEFT);
			Draw.round(g, leftSide ? x : screenW - 5, yy, 2, rowH, 1, Theme.mulAlpha(c1, t), Theme.mulAlpha(c2, t), Draw.ALL);
			if (t > 0.1f) g.drawString(font, m.name, x + (leftSide ? 7 : 5), yy + 3, Theme.mulAlpha(c1, t), true);
			if (t > 0.1f && !info.isEmpty()) g.drawString(font, info, x + (leftSide ? 7 : 5) + font.width(m.name), yy + 3, Theme.mulAlpha(0xFF9A9AAE, t), true);

			y += rowH * t;
			i++;
		}
	}

	private static String suffix(Module m) {
		ClientModule cm = ClientModule.INSTANCE;
		if (cm == null || !cm.listInfo.get()) return "";
		String info = m.listInfo();
		return info.isEmpty() ? "" : " " + info;
	}
}
