package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.NumberSetting;

/** Raises your shield (offhand) automatically while an enemy player is close. */
public class AutoBlock extends Module {
	private final NumberSetting range = num("Range", 5, 2, 8, 0.5);
	private boolean blocking;

	public AutoBlock() {
		super("AutoBlock", "Holds up your offhand shield when an enemy player is nearby.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		boolean shield = p.getOffhandItem().is(Items.SHIELD);
		boolean enemy = false;
		if (shield && mc.screen == null) {
			double r = range.get();
			for (Player o : mc.level.players()) {
				if (o != p && o.isAlive() && !o.isSpectator() && !Friends.is(o) && o.distanceToSqr(p) <= r * r) {
					enemy = true;
					break;
				}
			}
		}
		if (enemy) {
			mc.options.keyUse.setDown(true);
			blocking = true;
		} else if (blocking) {
			mc.options.keyUse.setDown(false);
			blocking = false;
		}
	}

	@Override
	protected void onDisable() {
		if (blocking) mc.options.keyUse.setDown(false);
		blocking = false;
	}
}
