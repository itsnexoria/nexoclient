package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.ModuleManager;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Leaves the server before you die. Turns itself off after firing so you can rejoin. */
public class AutoLog extends Module {
	private final NumberSetting health = num("Below Health", 6, 1, 19, 1);
	private final BoolSetting onlyNoTotem = bool("Only Without Totems", true);

	public AutoLog() {
		super("AutoLog", "Disconnects when your health gets dangerously low.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.getConnection() == null || mc.hasSingleplayerServer() || p.isCreative() || p.isSpectator() || !p.isAlive()) return;
		float hp = p.getHealth() + p.getAbsorptionAmount();
		if (hp > health.get()) return;
		if (onlyNoTotem.get() && hasTotem(p)) return;
		var connection = mc.getConnection().getConnection();
		setEnabled(false);
		// otherwise AutoReconnect would drop you straight back into the fight
		Module reconnect = ModuleManager.get("AutoReconnect");
		if (reconnect != null) reconnect.setEnabled(false);
		connection.disconnect(Component.literal("AutoLog: you were at " + Math.round(hp) + " health (AutoReconnect was turned off)"));
	}

	private boolean hasTotem(LocalPlayer p) {
		if (p.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return true;
		for (int i = 0; i < 36; i++) {
			if (p.getInventory().getItem(i).is(Items.TOTEM_OF_UNDYING)) return true;
		}
		return false;
	}
}
