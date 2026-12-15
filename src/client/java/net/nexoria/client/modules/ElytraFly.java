package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class ElytraFly extends Module {
	private final NumberSetting speed = num("Speed", 1.5, 0.3, 4.0, 0.1);
	private final BoolSetting hover = bool("Hover When Idle", true);
	private final BoolSetting autoTakeoff = bool("Auto Takeoff", true);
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
			cooldown = 10;
		}
		jumpWas = jump;

		if (!p.isFallFlying()) return;
		double s = speed.get();
		Vec3 look = p.getLookAngle();
		if (mc.options.keyUp.isDown()) {
			p.setDeltaMovement(look.x * s, look.y * s, look.z * s);
		} else if (jump) {
			Vec3 v = p.getDeltaMovement();
			p.setDeltaMovement(v.x * 0.9, s * 0.5, v.z * 0.9);
		} else if (mc.options.keyShift.isDown()) {
			Vec3 v = p.getDeltaMovement();
			p.setDeltaMovement(v.x * 0.9, -s * 0.5, v.z * 0.9);
		} else if (hover.get()) {
			p.setDeltaMovement(0, 0, 0);
		}
	}
}
