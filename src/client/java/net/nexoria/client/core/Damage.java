package net.nexoria.client.core;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Estimates end-crystal explosion damage (vanilla formula; ignores enchantments and potion effects). */
public final class Damage {
	private Damage() {}

	/** Fraction (0..1) of the entity's hitbox that the explosion centre can "see". */
	public static float exposure(Vec3 center, Entity e) {
		Minecraft mc = Minecraft.getInstance();
		AABB b = e.getBoundingBox();
		double dx = 1.0 / ((b.maxX - b.minX) * 2.0 + 1.0);
		double dy = 1.0 / ((b.maxY - b.minY) * 2.0 + 1.0);
		double dz = 1.0 / ((b.maxZ - b.minZ) * 2.0 + 1.0);
		double ox = (1.0 - Math.floor(1.0 / dx) * dx) / 2.0;
		double oz = (1.0 - Math.floor(1.0 / dz) * dz) / 2.0;

		int seen = 0;
		int total = 0;
		for (double x = 0; x <= 1.0; x += dx) {
			for (double y = 0; y <= 1.0; y += dy) {
				for (double z = 0; z <= 1.0; z += dz) {
					Vec3 p = new Vec3(Mth.lerp(x, b.minX, b.maxX) + ox, Mth.lerp(y, b.minY, b.maxY), Mth.lerp(z, b.minZ, b.maxZ) + oz);
					if (mc.level.clip(new ClipContext(p, center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e)).getType() == HitResult.Type.MISS) seen++;
					total++;
				}
			}
		}
		return total == 0 ? 0f : (float) seen / total;
	}

	/** Estimated damage an end crystal exploding at `center` deals to `e`. */
	public static float crystal(Vec3 center, LivingEntity e) {
		double dist = Math.sqrt(e.distanceToSqr(center)) / 12.0;
		if (dist > 1.0) return 0f;
		double impact = (1.0 - dist) * exposure(center, e);
		float dmg = (float) ((impact * impact + impact) / 2.0 * 7.0 * 12.0 + 1.0);

		if (e instanceof Player) {
			Difficulty d = Minecraft.getInstance().level.getDifficulty();
			if (d == Difficulty.PEACEFUL) return 0f;
			if (d == Difficulty.EASY) dmg = Math.min(dmg / 2f + 1f, dmg);
			else if (d == Difficulty.HARD) dmg = dmg * 3f / 2f;
		}

		float armor = e.getArmorValue();
		float tough = (float) e.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
		float f = 2f + tough / 4f;
		float g = Mth.clamp(armor - dmg / f, armor * 0.2f, 20f);
		dmg *= 1f - g / 25f;
		return Math.max(0f, dmg);
	}

	public static float effectiveHealth(LivingEntity e) {
		return e.getHealth() + e.getAbsorptionAmount();
	}
}
