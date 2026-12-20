package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.ItemStack;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.UserLists;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/** Open a chest or shulker box and it moves your items in. Pick items with .stash add <item>. */
public class AutoStash extends Module {
	private final ModeSetting what = mode("What To Store", "My List", "My List", "Everything Except Hotbar");
	private final NumberSetting perTick = num("Items/Tick", 2, 1, 27, 1);
	private final NumberSetting delay = num("Delay (ticks)", 1, 0, 20, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final BoolSetting autoClose = bool("Auto Close", false);
	private int timer;
	private int backoff;

	public AutoStash() {
		super("AutoStash", "Moves your chosen items into the chest or shulker box you open. Set them with .stash add <item>.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		AbstractContainerMenu menu = p.containerMenu;
		if (mc.gameMode == null || !(menu instanceof ChestMenu || menu instanceof ShulkerBoxMenu)) {
			backoff = 0;
			return;
		}
		if (backoff > 0) {
			backoff--;
			return;
		}
		if (timer-- > 0) return;
		timer = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);

		int containerSlots = menu.slots.size() - 36; // the player's 27 + 9 slots come last
		int hotbarStart = menu.slots.size() - 9;
		int moved = 0;
		boolean any = false;
		for (int i = containerSlots; i < menu.slots.size() && moved < perTick.getInt(); i++) {
			ItemStack st = menu.getSlot(i).getItem();
			if (st.isEmpty()) continue;
			if (what.is("My List") ? !UserLists.hasItem(UserLists.STASH, st) : i >= hotbarStart) continue;
			any = true;
			ItemStack before = st.copy();
			mc.gameMode.handleInventoryMouseClick(menu.containerId, i, 0, ClickType.QUICK_MOVE, p);
			if (ItemStack.matches(before, menu.getSlot(i).getItem())) {
				backoff = 40; // the container is full: stop hammering the server
				if (autoClose.get()) p.closeContainer();
				return;
			}
			moved++;
		}
		if (!any && autoClose.get()) p.closeContainer();
	}
}
