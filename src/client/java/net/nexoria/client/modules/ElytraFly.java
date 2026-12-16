package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

public class ElytraFly extends Module {
	private final ModeSetting mode = mode("Mode", "Control", "Control", "Boost");
	private final NumberSetting speed = num("Speed", 1.5, 0.3, 10.0, 0.1);
	private final NumberSetting vSpeed = num("Vertical Speed", 0.75, 0.1, 5.0, 0.05);
	private final NumberSetting boostStrength = num("Boost Strength", 0.05, 0.01, 0.3, 0.01);
	private final BoolSetting hover = bool("Hover When Idle", true);
	private final NumberSetting hoverFall = num("Hover Fall Speed", 0.0, 0.0, 0.2, 0.01);
	private final BoolSetting autoTakeoff = bool("Auto Takeoff", true);
	private final NumberSetting takeoffCooldown = num("Takeoff Cooldown (ticks)", 10, 5, 40, 1);
	private final BoolSetting resetFall = bool("Reset Fall Distance", true);
	private boolean jumpWas;
	private int cooldown;

	public ElytraFly() {
		super("ElytraFly", "Control your elytra: W = fly forward, Space/Shift = up/down. Jump in the air to take off.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		boolean jump = mc.options.keyJump.isDown();
		if (cooldown > 0) cooldown--;

		if (autoTakeoff.get() && !p.isFallFlying() && !p.onGround() && !p.isInWater() && !p.isInLava()
			&& jump && !jumpWas && cooldown == 0 && p.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
			p.connection.send(new ServerboundPlayerCommandPacket(p, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
			cooldown = takeoffCooldown.getInt();
		}
		jumpWas = jump;

		if (!p.isFallFlying()) return;
		if (resetFall.get()) p.fallDistance = 0;
		double s = speed.get();
		Vec3 look = p.getLookAngle();
		Vec3 v = p.getDeltaMovement();
		if (mc.options.keyUp.isDown()) {
			if (mode.is("Boost")) {
				// accelerate along your view instead of locking the speed, up to a cap
				Vec3 nv = v.add(look.scale(boostStrength.get()));
				double len = nv.length();
				if (len > s) nv = nv.scale(s / len);
				p.setDeltaMovement(nv);
			} else {
				p.setDeltaMovement(look.x * s, look.y * s, look.z * s);
			}
		} else if (jump) {
			p.setDeltaMovement(v.x * 0.9, vSpeed.get(), v.z * 0.9);
		} else if (mc.options.keyShift.isDown()) {
			p.setDeltaMovement(v.x * 0.9, -vSpeed.get(), v.z * 0.9);
		} else if (hover.get()) {
			p.setDeltaMovement(0, -hoverFall.get(), 0);
		}
	}
}
