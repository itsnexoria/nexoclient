package net.nexoria.client.modules;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Outlines entities through walls using the game's own glow outline.
 * The actual work happens in EntityMixin / MinecraftMixin, which ask shouldGlow() / colorFor().
 */
public class Esp extends Module {
	public static Esp INSTANCE;

	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);
	private final BoolSetting items = bool("Items", false);
	private final NumberSetting range = num("Range", 96, 16, 256, 16);

	public Esp() {
		super("Esp", "Outline players/mobs/items through walls (friends are green).", Category.RENDER);
		INSTANCE = this;
	}

	public static boolean shouldGlow(Entity e) {
		Esp esp = INSTANCE;
		if (esp == null || !esp.isEnabled() || mc.player == null || e == mc.player) return false;
		if (!e.isAlive()) return false;
		double r = esp.range.get();
		if (e.distanceToSqr(mc.player) > r * r) return false;
		if (e instanceof ItemEntity) return esp.items.get();
		if (e instanceof Player) return esp.players.get();
		if (e instanceof LivingEntity) return esp.mobs.get();
		return false;
	}

	/** RGB outline color (no alpha). */
	public static int colorFor(Entity e) {
		if (Friends.is(e)) return 0x55FF55;
		if (e instanceof Player) return 0xFF6BD6;
		if (e instanceof ItemEntity) return 0xFFD24D;
		return 0xFF5555;
	}
}
