package net.nexoria.client.modules;

import net.nexoria.client.core.PacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.nexoria.client.core.Damage;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class AutoTotem extends Module implements PacketListener {
	private final ModeSetting mode = mode("Mode", "Offhand", "Offhand", "Hotbar");
	private final NumberSetting hotbarSlot = num("Hotbar Slot", 9, 1, 9, 1);
	private final NumberSetting health = num("Equip Below Health", 20, 1, 20, 1);
	private final NumberSetting delay = num("Delay (ticks)", 1, 0, 20, 1);
	private final NumberSetting delayJitter = num("Delay Jitter (ticks)", 0, 0, 10, 1);
	private final BoolSetting predictFall = bool("Predict Fall Damage", true);
	private final BoolSetting onlyEmpty = bool("Only If Offhand Empty", false);
	private final BoolSetting pauseUsing = bool("Pause While Using Item", false);
	private final BoolSetting instantReequip = bool("Instant Re-equip After Pop", true);
	private final BoolSetting predictCrystal = bool("Predict Crystal Damage", true);
	private final BoolSetting preStage = bool("Pre-Stage In Combat", false);
	private final NumberSetting preStageRange = num("Combat Range", 6.0, 2.0, 16.0, 0.5);
	private volatile boolean popped;
	private int extra;
	private int timer;

	@Override
	protected void onDisable() {
		reset();
	}

	@Override
	public void onWorldLeave() {
		reset();
	}

	/** A pop or delay from a previous session must not carry over. */
	private void reset() {
		popped = false;
		timer = 0;
		extra = 0;
	}

	public AutoTotem() {
		super("AutoTotem", "Keeps a Totem of Undying in your offhand (or a hotbar slot).", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (mc.gameMode == null || p.containerMenu != p.inventoryMenu) return;

		if (mode.is("Hotbar")) {
			int target = hotbarSlot.getInt() - 1;
			Inventory inv = p.getInventory();
			if (inv.getItem(target).is(Items.TOTEM_OF_UNDYING)) return;
			if (!ready()) return;
			for (int i = 9; i <= 44; i++) {
				if (i == 36 + target) continue;
				if (p.inventoryMenu.slots.get(i).getItem().is(Items.TOTEM_OF_UNDYING)) {
					// SWAP with button = hotbar index puts it into that hotbar slot
					mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, i, target, ClickType.SWAP, p);
					timer = 0;
					return;
				}
			}
			return;
		}

		if (p.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
			timer = 0;
			return;
		}
		if (pauseUsing.get() && p.isUsingItem()) return;
		if (onlyEmpty.get() && !p.getOffhandItem().isEmpty()) return;
		float hp = p.getHealth() + p.getAbsorptionAmount();
		boolean lowHealth = hp <= health.get();
		// a fall that would kill you counts as "low" too
		boolean deadlyFall = predictFall.get() && p.fallDistance > 3.0 && hp <= (float) (p.fallDistance - 3.0);
		// staged early means zero delay the instant you actually need it, instead of a reactive swap mid-combo
		boolean nearCombat = preStage.get() && nearEnemy(p, preStageRange.get());
		if (!lowHealth && !deadlyFall && !popped && !nearCombat && !(predictCrystal.get() && crystalThreat(p, hp))) return;
		if (!ready()) return;

		for (int i = 9; i <= 44; i++) { // 9-35 main inventory, 36-44 hotbar
			if (p.inventoryMenu.slots.get(i).getItem().is(Items.TOTEM_OF_UNDYING)) {
				mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, i, 40, ClickType.SWAP, p); // 40 = offhand
				timer = 0;
				return;
			}
		}
	}

	private boolean nearEnemy(LocalPlayer p, double range) {
		for (net.minecraft.world.entity.player.Player other : mc.level.players()) {
			if (other != p && other.isAlive() && !Friends.is(other) && other.distanceTo(p) <= range) return true;
		}
		return false;
	}

	/** Is there an end crystal close enough to kill us from this health? */
	private boolean crystalThreat(LocalPlayer p, float hp) {
		for (Entity c : mc.level.getEntities((Entity) null, p.getBoundingBox().inflate(10), e -> e instanceof EndCrystal && e.isAlive() && e.distanceToSqr(p) < 100)) {
			if (Damage.crystal(c.position(), p) >= hp) return true;
		}
		return false;
	}

	/** Our own totem popped (event 35): the next totem goes in with no delay at all. */
	@Override
	public boolean onReceive(Packet<?> packet) {
		if (instantReequip.get() && packet instanceof ClientboundEntityEventPacket e && e.getEventId() == 35 && mc.level != null && mc.player != null
			&& e.getEntity(mc.level) == mc.player) {
			popped = true;
		}
		return true;
	}

	private boolean ready() {
		if (popped) {
			popped = false;
			return true;
		}
		if (timer < delay.getInt() + extra) {
			timer++;
			return false;
		}
		extra = delayJitter.getInt() > 0 ? Humanize.between(0, delayJitter.getInt()) : 0;
		return true;
	}
}
