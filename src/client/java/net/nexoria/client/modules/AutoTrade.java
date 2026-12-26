package net.nexoria.client.modules;

import net.nexoria.client.core.Commands;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.UserLists;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Trades with a villager for you while its screen is open. Choose what you want to receive with
 * ".trade add <item>" (for example emerald, enchanted_book), or trade anything you can pay for.
 */
public class AutoTrade extends Module {
	private final ModeSetting which = mode("Which Trades", "My List", "My List", "Anything I Can Afford");
	private final NumberSetting delay = num("Delay (ticks)", 3, 1, 40, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final NumberSetting maxTrades = num("Max Trades (0 = unlimited)", 0, 0, 500, 1);
	private final BoolSetting closeWhenDone = bool("Close When Nothing Left", true);

	private int timer;
	private int trades;
	private int waiting;
	private int lastOffer = -1;
	private boolean finished; // nothing more to do on this villager screen
	private boolean hinted;

	public AutoTrade() {
		super("AutoTrade", "Open a villager and it trades for you. Set wanted items with .trade add <item>.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || mc.getConnection() == null || !(mc.screen instanceof MerchantScreen scr)) {
			trades = 0;
			waiting = 0;
			lastOffer = -1;
			finished = false;
			return;
		}
		MerchantMenu menu = scr.getMenu();
		if (which.is("My List") && UserLists.get(UserLists.TRADE).isEmpty()) {
			if (!hinted) Commands.say("AutoTrade: your trade list is empty. Use .trade add <item> (for example emerald), or set Which Trades to Anything I Can Afford.");
			hinted = true;
			return;
		}
		hinted = false;
		if (finished || timer-- > 0) return;
		rearm();

		// step 2: the villager answered and the trade result is sitting in the output slot, so take it
		if (menu.getSlot(2).hasItem()) {
			mc.gameMode.handleInventoryMouseClick(menu.containerId, 2, 0, ClickType.QUICK_MOVE, p);
			trades++;
			waiting = 0;
			return;
		}
		if (waiting > 0 && waiting++ < 10) return; // still waiting for the server to fill the output slot
		waiting = 0;

		if (maxTrades.getInt() > 0 && trades >= maxTrades.getInt()) {
			finish(p);
			return;
		}
		if (p.getInventory().getFreeSlot() == -1) {
			finish(p);
			return;
		}

		var offers = menu.getOffers();
		for (int i = 0; i < offers.size(); i++) {
			var o = offers.get(i);
			if (o.isOutOfStock()) continue;
			if (which.is("My List") && !UserLists.hasItem(UserLists.TRADE, o.getResult())) continue;
			if (!canPay(p, o.getCostA()) || !(o.getCostB().isEmpty() || canPay(p, o.getCostB()))) continue;

			// step 1: pick the trade; the payment moves in and the result appears a moment later
			menu.setSelectionHint(i);
			mc.getConnection().send(new ServerboundSelectTradePacket(i));
			lastOffer = i;
			waiting = 1;
			return;
		}
		finish(p); // nothing affordable / wanted is left
	}

	private void finish(LocalPlayer p) {
		finished = true;
		if (closeWhenDone.get()) p.closeContainer();
	}

	private void rearm() {
		timer = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);
	}

	/** Do you carry enough of this item to pay? */
	private boolean canPay(LocalPlayer p, ItemStack cost) {
		if (cost.isEmpty()) return true;
		int have = 0;
		for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
			ItemStack s = p.getInventory().getItem(i);
			if (ItemStack.isSameItem(s, cost)) have += s.getCount();
		}
		return have >= cost.getCount();
	}

	@Override
	protected void onDisable() {
		finished = false;
		trades = 0;
		waiting = 0;
	}
}
