package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Equips the best armor from your inventory (netherite > diamond > iron > ...). */
public class AutoArmor extends Module {
	private final NumberSetting delay = num("Delay (ticks)", 3, 0, 40, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final BoolSetting preferElytra = bool("Prefer Elytra", false);
	private final NumberSetting minDurability = num("Ignore Pieces Below % Durability", 0, 0, 90, 5);
	private final BoolSetting pauseCombat = bool("Pause In Combat", false);
	private int timer;

	public AutoArmor() {
		super("AutoArmor", "Automatically puts on better armor from your inventory.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || p.isSpectator()) return;
		if (timer > 0) {
			timer--;
			return;
		}
		if (p.containerMenu != p.inventoryMenu) return;
		if (pauseCombat.get() && KillAura.lastTarget != null) return;

		Inventory inv = p.getInventory();
		EquipmentSlot[] order = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

		for (EquipmentSlot slot : order) {
			int bestScore = score(p.getItemBySlot(slot));
			int bestInv = -1;
			for (int i = 0; i < 36; i++) {
				ItemStack st = inv.getItem(i);
				if (slotOf(st) != slot) continue;
				int sc = score(st);
				if (sc > bestScore) {
					bestScore = sc;
					bestInv = i;
				}
			}
			if (bestInv == -1) continue;

			boolean hasOld = !p.getItemBySlot(slot).isEmpty();
			if (hasOld && inv.getFreeSlot() == -1) continue;

			int armorMenuSlot = 8 - slot.getIndex(); // HEAD=5, CHEST=6, LEGS=7, FEET=8
			int invMenuSlot = bestInv < 9 ? bestInv + 36 : bestInv;
			if (hasOld) click(armorMenuSlot);
			click(invMenuSlot);
			timer = delay.getInt() + (delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0);
			return;
		}
	}

	private void click(int menuSlot) {
		LocalPlayer p = mc.player;
		mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, menuSlot, 0, ClickType.QUICK_MOVE, p);
	}

	private static EquipmentSlot slotOf(ItemStack st) {
		if (st.isEmpty()) return null;
		Equippable eq = st.get(DataComponents.EQUIPPABLE);
		if (eq == null) return null;
		if (!isArmorPiece(st)) return null; // carved pumpkins and mob heads are "equippable" too, but you don't want them auto-worn
		EquipmentSlot s = eq.slot();
		return (s == EquipmentSlot.HEAD || s == EquipmentSlot.CHEST || s == EquipmentSlot.LEGS || s == EquipmentSlot.FEET) ? s : null;
	}

	private static boolean isArmorPiece(ItemStack st) {
		String id = BuiltInRegistries.ITEM.getKey(st.getItem()).getPath();
		return id.equals("elytra") || id.endsWith("_helmet") || id.endsWith("_chestplate")
			|| id.endsWith("_leggings") || id.endsWith("_boots");
	}

	private int score(ItemStack st) {
		if (st.isEmpty()) return 0;
		String id = BuiltInRegistries.ITEM.getKey(st.getItem()).getPath();
		if (minDurability.getInt() > 0 && st.isDamageableItem()
			&& 100 * (st.getMaxDamage() - st.getDamageValue()) / Math.max(1, st.getMaxDamage()) < minDurability.getInt()) return 0;
		if (id.contains("elytra")) return preferElytra.get() ? 200 : 1; // otherwise keep a chestplate over elytra unless the slot is empty
		int base;
		if (id.contains("netherite")) base = 70;
		else if (id.contains("diamond")) base = 60;
		else if (id.contains("iron")) base = 50;
		else if (id.contains("copper")) base = 40;
		else if (id.contains("chainmail")) base = 35;
		else if (id.contains("golden")) base = 30;
		else if (id.contains("turtle")) base = 25;
		else if (id.contains("leather")) base = 20;
		else base = 10;
		if (st.isEnchanted()) base += 3;
		return base;
	}
}
