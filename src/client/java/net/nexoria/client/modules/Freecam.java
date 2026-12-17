package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Move;
import net.nexoria.client.core.PacketListener;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Fly your view around while the server thinks you never moved: movement packets are held back, so your real
 * character stays where it was. Turning it off puts you back at the start.
 */
public class Freecam extends Module implements PacketListener {
	private final NumberSetting speed = num("Speed", 1.0, 0.1, 10.0, 0.1);
	private final NumberSetting vSpeed = num("Vertical Speed", 1.0, 0.1, 10.0, 0.1);
	private final BoolSetting noClip = bool("Pass Through Blocks", true);
	private final BoolSetting blockActions = bool("Block Attacks/Placing While Active", true);
	private final BoolSetting returnToStart = bool("Return To Start On Disable", true);

	private Vec3 startPos;
	private float startYaw;
	private float startPitch;

	public Freecam() {
		super("Freecam", "Look around freely. Your real character stays put as far as the server can tell.", Category.MOVEMENT);
	}

	@Override
	public boolean onSend(Packet<?> packet) {
		if (startPos == null) return true;
		if (packet instanceof ServerboundMovePlayerPacket) return false;
		return !(blockActions.get() && (packet instanceof ServerboundInteractPacket || packet instanceof ServerboundUseItemOnPacket
			|| packet instanceof ServerboundUseItemPacket || packet instanceof ServerboundPlayerActionPacket || packet instanceof ServerboundSwingPacket));
	}

	@Override
	protected void onEnable() {
		if (mc.player == null) return;
		startPos = mc.player.position();
		startYaw = mc.player.getYRot();
		startPitch = mc.player.getXRot();
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (startPos == null) onEnable();
		p.noPhysics = noClip.get();
		p.fallDistance = 0;

		double[] d = Move.direction(p);
		double dx = d == null ? 0 : d[0] * speed.get();
		double dz = d == null ? 0 : d[1] * speed.get();
		double dy = 0;
		if (mc.options.keyJump.isDown()) dy += vSpeed.get();
		if (mc.options.keyShift.isDown()) dy -= vSpeed.get();
		p.setDeltaMovement(dx, dy, dz);
	}

	@Override
	protected void onDisable() {
		LocalPlayer p = mc.player;
		if (p != null) {
			p.noPhysics = false;
			p.setDeltaMovement(0, 0, 0);
			if (returnToStart.get() && startPos != null) {
				p.setPos(startPos.x, startPos.y, startPos.z);
				p.setYRot(startYaw);
				p.setXRot(startPitch);
			}
		}
		startPos = null;
	}

	@Override
	public void onWorldLeave() {
		startPos = null;
	}
}
