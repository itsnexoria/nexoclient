package net.nexoria.client.modules;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.gui.Theme;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class Esp extends Module {
	public static Esp INSTANCE;

	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);
	private final BoolSetting animals = bool("Animals", false);
	private final BoolSetting items = bool("Items", false);
	private final BoolSetting invisible = bool("Invisible", true);
	private final BoolSetting teams = bool("Ignore Teammates", false);
	private final ModeSetting colorMode = mode("Color", "Type", "Type", "Health", "Distance", "Rainbow", "Chams");
	private final NumberSetting range = num("Range", 96, 16, 512, 16);

	public Esp() {
		super("Esp", "Outline players/mobs/items through walls (friends are green).", Category.RENDER);
		INSTANCE = this;
	}

	public static boolean shouldGlow(Entity e) {
		Esp esp = INSTANCE;
		if (esp == null || !esp.isEnabled() || mc.player == null || e == mc.player) return false;
		if (!e.isAlive()) return false;
		if (!esp.invisible.get() && e.isInvisible()) return false;
		double r = esp.range.get();
		if (e.distanceToSqr(mc.player) > r * r) return false;
		if (esp.teams.get() && mc.player.isAlliedTo(e)) return false;
		if (e instanceof ItemEntity) return esp.items.get();
		if (e instanceof Player) return esp.players.get();
		if (e instanceof Animal) return esp.animals.get();
		if (e instanceof LivingEntity) return esp.mobs.get();
		return false;
	}

	/** RGB outline color (no alpha). Also used by BoxEsp, Tracers and Radar so they all match. */
	public static int colorFor(Entity e) {
		if (Friends.is(e)) return 0x55FF55;
		Esp esp = INSTANCE;
		if (esp != null && esp.isEnabled()) {
			if (esp.colorMode.is("Health") && e instanceof LivingEntity le && le.getMaxHealth() > 0) {
				float f = Mth.clamp(le.getHealth() / le.getMaxHealth(), 0f, 1f);
				return Theme.lerp(0xFFFF4444, 0xFF44FF66, f) & 0xFFFFFF;
			}
			if (esp.colorMode.is("Distance") && mc.player != null) {
				float f = (float) Mth.clamp(e.distanceTo(mc.player) / esp.range.get(), 0.0, 1.0);
				return Theme.lerp(0xFFFF4444, 0xFF44FF66, f) & 0xFFFFFF;
			}
			if (esp.colorMode.is("Rainbow")) {
				return Mth.hsvToRgb((System.currentTimeMillis() % 3000L) / 3000f, 0.7f, 1f) & 0xFFFFFF;
			}
			// the glow outline already renders straight through walls - what a real chams view adds on top
			// is telling you AT A GLANCE whether that's because there's a wall in the way or they're just right there
			if (esp.colorMode.is("Chams") && mc.player != null) {
				return mc.player.hasLineOfSight(e) ? 0xFF55FF55 : 0xFFFF5555;
			}
		}
		if (e instanceof Player) return 0xFF6BD6;
		if (e instanceof ItemEntity) return 0xFFD24D;
		return 0xFF5555;
	}
}
