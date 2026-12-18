package net.nexoria.client.modules;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.PacketListener;
import net.nexoria.client.core.Renderable;
import net.nexoria.client.gui.Draw;
import net.nexoria.client.gui.Projector;
import net.nexoria.client.gui.Theme;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Shows which blocks other players are breaking right now, how far along they are, and who is doing it. */
public class BreakEsp extends Module implements PacketListener, Renderable {
	private record Crack(BlockPos pos, int progress, long time) {}

	private final BoolSetting showName = bool("Show Name", true);
	private final BoolSetting showPercent = bool("Show Progress", true);
	private final BoolSetting ignoreSelf = bool("Ignore Yourself", true);
	private final NumberSetting range = num("Range", 64, 8, 256, 8);
	private final NumberSetting fadeSeconds = num("Forget After (sec)", 8, 2, 30, 1);

	private final Map<Integer, Crack> cracks = new ConcurrentHashMap<>();
	private final double[] rect = new double[4];

	public BreakEsp() {
		super("BreakEsp", "Highlights blocks other players are mining, with a progress bar.", Category.RENDER);
	}

	@Override
	public boolean onReceive(Packet<?> packet) {
		if (packet instanceof ClientboundBlockDestructionPacket d) {
			int p = d.getProgress();
			if (p < 0 || p > 9) cracks.remove(d.getId()); // progress outside 0-9 means the mining stopped
			else cracks.put(d.getId(), new Crack(d.getPos(), p, System.currentTimeMillis()));
		}
		return true;
	}

	@Override
	public void render2D(GuiGraphics g, float pt) {
		long now = System.currentTimeMillis();
		long maxAge = fadeSeconds.getInt() * 1000L;
		double r2 = range.get() * range.get();
		for (Map.Entry<Integer, Crack> e : cracks.entrySet()) {
			Crack c = e.getValue();
			if (now - c.time() > maxAge) {
				cracks.remove(e.getKey());
				continue;
			}
			if (ignoreSelf.get() && e.getKey() == mc.player.getId()) continue;
			BlockPos p = c.pos();
			if (p.distSqr(mc.player.blockPosition()) > r2) continue;
			if (!Projector.projectBox(new AABB(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1), rect)) continue;

			int x1 = (int) rect[0];
			int y1 = (int) rect[1];
			int x2 = (int) rect[2];
			int y2 = (int) rect[3];
			if (x2 - x1 < 2 || y2 - y1 < 2) continue;
			float frac = (c.progress() + 1) / 10f;
			int color = Theme.lerp(0xFF44FF66, 0xFFFF4455, frac);
			int fillH = Math.round((y2 - y1) * frac);
			g.fill(x1, y2 - fillH, x2, y2, (0x50 << 24) | (color & 0xFFFFFF)); // fills from the bottom as it breaks
			Draw.outline(g, x1, y1, x2, y2, color);

			StringBuilder label = new StringBuilder();
			Entity who = mc.level.getEntity(e.getKey());
			if (showName.get() && who != null) label.append(who.getName().getString());
			if (showPercent.get()) label.append(label.length() > 0 ? "  " : "").append(Math.round(frac * 100)).append('%');
			if (label.length() > 0) g.drawString(mc.font, label.toString(), x1, y1 - 10, 0xFFFFFFFF, true);
		}
	}

	@Override
	protected void onDisable() {
		cracks.clear();
	}

	@Override
	public void onWorldLeave() {
		cracks.clear();
	}
}
