package net.nexoria.client.modules;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Friends;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class Hitboxes extends Module {
	public static Hitboxes INSTANCE;

	private final NumberSetting expand = num("Expand", 0.25, 0.05, 3.0, 0.05);
	private final BoolSetting players = bool("Players", true);
	private final BoolSetting mobs = bool("Mobs", false);
	private final BoolSetting animals = bool("Animals", false);
	private final BoolSetting skipFriends = bool("Skip Friends", true);
	private final BoolSetting skipTeammates = bool("Skip Teammates", false);

	public Hitboxes() {
		super("Hitboxes", "Bigger target hitboxes for aiming. The server still checks the real hitbox.", Category.COMBAT);
		INSTANCE = this;
	}

	public static boolean active() {
		return INSTANCE != null && INSTANCE.isEnabled();
	}

	/** Whether this entity gets the bigger hitbox. */
	public static boolean applies(Entity e) {
		Hitboxes h = INSTANCE;
		if (h == null || !h.isEnabled() || e == mc.player || !(e instanceof LivingEntity)) return false;
		if (h.skipFriends.get() && Friends.is(e)) return false;
		if (h.skipTeammates.get() && mc.player != null && mc.player.isAlliedTo(e)) return false;
		if (e instanceof Player) return h.players.get();
		if (e instanceof Animal) return h.animals.get();
		return h.mobs.get();
	}

	public float expand() {
		return expand.getFloat();
	}
}
