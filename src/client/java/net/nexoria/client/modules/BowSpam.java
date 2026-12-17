package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Hold right-click with a bow and it fires over and over as soon as the arrow reaches the charge you chose. */
public class BowSpam extends Module {
	private final NumberSetting charge = num("Charge Ticks", 5, 3, 20, 1);
	private final NumberSetting jitter = num("Charge Jitter (ticks)", 0, 0, 5, 1);
	private final BoolSetting needArrows = bool("Only With Arrows", true);
	private int goal = -1;

	public BowSpam() {
		super("BowSpam", "Hold right-click with a bow to shoot arrows rapidly at a low charge.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.screen != null || !mc.options.keyUse.isDown()) {
			goal = -1;
			return;
		}
		if (!p.isUsingItem() || !p.getUseItem().is(Items.BOW)) return;
		if (needArrows.get() && !p.getAbilities().instabuild && p.getProjectile(p.getUseItem()).isEmpty()) return;

		if (goal < 0) goal = charge.getInt() + (jitter.getInt() > 0 ? Humanize.between(0, jitter.getInt()) : 0);
		if (p.getTicksUsingItem() >= goal) {
			mc.gameMode.releaseUsingItem(p); // the held right-click starts the next draw by itself
			goal = -1;
		}
	}

	@Override
	protected void onDisable() {
		goal = -1;
	}
}
