package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Switches to your best sword (or axe) right before an attack. Used by KillAura, TriggerBot and AutoClicker. */
public class AutoWeapon extends Module {
	public static AutoWeapon INSTANCE;
	private final BoolSetting preferAxe = bool("Prefer Axe", false);
	private final BoolSetting useMace = bool("Include Mace", true);
	private final BoolSetting useTrident = bool("Include Trident", true);
	private final BoolSetting switchBack = bool("Switch Back", false);
	private final NumberSetting backDelay = num("Switch Back Delay (ticks)", 10, 1, 60, 1);
	private int prevSlot = -1;
	private int idle;

	public AutoWeapon() {
		super("AutoWeapon", "Switches to the best weapon in your hotbar before attacking.", Category.COMBAT);
		INSTANCE = this;
	}

	public static void apply(LocalPlayer p) {
		AutoWeapon w = INSTANCE;
		if (w == null || !w.isEnabled()) return;
		Inventory inv = p.getInventory();
		int best = inv.getSelectedSlot();
		int bestScore = w.score(inv.getItem(best));
		for (int i = 0; i < 9; i++) {
			int sc = w.score(inv.getItem(i));
			if (sc > bestScore) {
				bestScore = sc;
				best = i;
			}
		}
		if (best != inv.getSelectedSlot()) {
			if (w.switchBack.get() && w.prevSlot < 0) w.prevSlot = inv.getSelectedSlot();
			inv.setSelectedSlot(best);
		}
		w.idle = 0;
	}

	@Override
	public void onTick() {
		if (prevSlot < 0 || mc.player == null) return;
		if (++idle > backDelay.getInt()) {
			mc.player.getInventory().setSelectedSlot(prevSlot);
			prevSlot = -1;
		}
	}

	@Override
	protected void onDisable() {
		if (prevSlot >= 0 && mc.player != null) mc.player.getInventory().setSelectedSlot(prevSlot);
		prevSlot = -1;
	}

	@Override
	public void onWorldLeave() {
		prevSlot = -1;
	}

	private int score(ItemStack st) {
		if (st.isEmpty()) return 0;
		String id = BuiltInRegistries.ITEM.getKey(st.getItem()).getPath();
		int base;
		if (id.endsWith("_sword")) base = preferAxe.get() ? 30 : 40;
		else if (id.endsWith("_axe")) base = preferAxe.get() ? 40 : 30;
		else if (id.contains("mace") && useMace.get()) base = 25;
		else if (id.contains("trident") && useTrident.get()) base = 24;
		else return 0;
		if (id.startsWith("netherite")) return base + 6;
		if (id.startsWith("diamond")) return base + 5;
		if (id.startsWith("iron")) return base + 4;
		if (id.startsWith("copper")) return base + 3;
		if (id.startsWith("stone")) return base + 3;
		if (id.startsWith("golden")) return base + 2;
		return base + 1;
	}
}
