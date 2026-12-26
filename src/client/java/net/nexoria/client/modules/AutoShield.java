package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Targets;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/** Raises your offhand shield when an enemy closes in or something is flying at you. */
public class AutoShield extends Module {
	private final NumberSetting range = num("Enemy Range", 4.0, 2.0, 8.0, 0.5);
	private final BoolSetting melee = bool("Block Melee", true);
	private final BoolSetting projectiles = bool("Block Projectiles", true);

	public AutoShield() {
		super("AutoShield", "Blocks with your offhand shield when you are threatened (weapon in main hand).", Category.COMBAT);
	}

	@Override
	public boolean pausesInScreens() {
		return true;
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		ItemStack main = p.getMainHandItem();
		// with food or blocks in hand, holding "use" would eat or build instead
		boolean ready = p.getOffhandItem().is(Items.SHIELD)
			&& (main.is(ItemTags.SWORDS) || main.is(ItemTags.AXES) || main.is(Items.MACE));
		press(mc.options.keyUse, ready && threatened(p));
	}

	private boolean threatened(LocalPlayer p) {
		if (melee.get()) {
			Player t = Targets.nearestPlayer(range.get());
			if (t != null && (t.getMainHandItem().is(ItemTags.SWORDS) || t.getMainHandItem().is(ItemTags.AXES))) return true;
		}
		if (!projectiles.get()) return false;
		for (Entity e : mc.level.getEntities((Entity) null, p.getBoundingBox().inflate(8), x -> x instanceof Projectile)) {
			Vec3 v = e.getDeltaMovement();
			if (((Projectile) e).getOwner() != p && v.lengthSqr() > 0.25 && v.dot(p.getEyePosition().subtract(e.position())) > 0) return true;
		}
		return false;
	}
}
