package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Commands;
import net.nexoria.client.core.Module;
import net.nexoria.client.core.Move;
import net.nexoria.client.core.Placer;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.ModeSetting;
import net.nexoria.client.setting.NumberSetting;

/**
 * Flies to coordinates with an elytra and firework rockets: ".elytra <x> <z>". For long trips in a straight line
 * (Nether highways) use ".elytra highway <+x|-x|+z|-z|+x+z|+x-z|-x+z|-x-z>". Needs an elytra and fireworks.
 */
public class ElytraBot extends Module {
	private static ElytraBot instance;
	private static double tx;
	private static double tz;
	private static boolean hasTarget;

	private final ModeSetting altitude = mode("Altitude", "Fixed", "Fixed", "Start Height");
	private final NumberSetting cruise = num("Cruise Height", 120, 20, 320, 5);
	private final NumberSetting minSpeed = num("Boost Below Speed", 1.0, 0.3, 2.5, 0.1);
	private final NumberSetting fwInterval = num("Firework Cooldown (ticks)", 40, 10, 200, 5);
	private final NumberSetting turn = num("Turn Speed", 0.2, 0.05, 1.0, 0.05);
	private final NumberSetting maxUp = num("Max Climb Angle", 40, 10, 60, 5);
	private final NumberSetting maxDown = num("Max Dive Angle", 25, 5, 60, 5);
	private final NumberSetting avoidGround = num("Avoid Ground Within", 6, 2, 20, 1);
	private final BoolSetting landNearTarget = bool("Land At Target", true);
	private final NumberSetting landDistance = num("Start Landing Within", 60, 20, 300, 10);
	private final BoolSetting autoTakeoff = bool("Auto Takeoff", true);

	private int fwTimer;
	private double startY;

	public ElytraBot() {
		super("ElytraBot", "Flies to coordinates with an elytra and fireworks. Use .elytra <x> <z> or .elytra highway <direction>.", Category.MOVEMENT);
		instance = this;
	}

	/** ".elytra ..." */
	public static void command(String[] a) {
		var mc = net.minecraft.client.Minecraft.getInstance();
		if (mc.player == null) return;
		if (a.length >= 2 && (a[1].equalsIgnoreCase("stop") || a[1].equalsIgnoreCase("cancel"))) {
			hasTarget = false;
			if (instance != null && instance.isEnabled()) instance.setEnabled(false);
			Commands.say("ElytraBot stopped.");
			return;
		}
		if (a.length == 3 && a[1].equalsIgnoreCase("highway")) {
			int dx = 0;
			int dz = 0;
			String d = a[2].toLowerCase();
			if (d.contains("+x")) dx = 1;
			if (d.contains("-x")) dx = -1;
			if (d.contains("+z")) dz = 1;
			if (d.contains("-z")) dz = -1;
			if (dx == 0 && dz == 0) {
				Commands.say("Directions: +x -x +z -z +x+z +x-z -x+z -x-z");
				return;
			}
			double len = 5_000_000;
			tx = mc.player.getX() + dx * len;
			tz = mc.player.getZ() + dz * len;
		} else if (a.length == 3) {
			try {
				tx = Double.parseDouble(a[1]) + 0.5;
				tz = Double.parseDouble(a[2]) + 0.5;
			} catch (NumberFormatException e) {
				Commands.say("\u00a7cThose aren't numbers. Example: .elytra 1000 -2000");
				return;
			}
		} else {
			Commands.say("Usage: .elytra <x> <z>   .elytra highway <+x|-x|+z|-z|+x+z|...>   .elytra stop");
			return;
		}
		hasTarget = true;
		Commands.say("Flying toward " + (int) tx + ", " + (int) tz + ".  .elytra stop to cancel.");
		if (instance != null) {
			instance.setEnabled(false);
			instance.setEnabled(true);
		}
	}

	@Override
	protected void onEnable() {
		fwTimer = 0;
		if (mc.player == null) return;
		startY = mc.player.getY();
		if (!mc.player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
			Commands.say("\u00a7cWear an elytra first.");
			setEnabled(false);
		} else if (!hasTarget) {
			Commands.say("ElytraBot has no target. Use .elytra <x> <z>");
		}
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (!hasTarget || mc.gameMode == null) return;

		double dx = tx - p.getX();
		double dz = tz - p.getZ();
		double dist = Math.sqrt(dx * dx + dz * dz);

		if (!p.isFallFlying()) {
			if (dist < 6) {
				finish("Arrived.");
				return;
			}
			if (!autoTakeoff.get()) return;
			if (p.onGround()) {
				mc.options.keyJump.setDown(true);
			} else if (p.getDeltaMovement().y < 0) {
				mc.options.keyJump.setDown(false);
				p.connection.send(new ServerboundPlayerCommandPacket(p, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
			}
			return;
		}
		mc.options.keyJump.setDown(false);

		// steer toward the target
		float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
		float dy = Mth.wrapDegrees(yaw - p.getYRot());
		p.setYRot(p.getYRot() + Mth.clamp(dy * turn.getFloat(), -12f, 12f));

		// pitch: hold the cruise height, glide down when landing, climb if the ground is close
		double wantY = altitude.is("Start Height") ? startY : cruise.get();
		boolean landing = landNearTarget.get() && dist < landDistance.get();
		float wantPitch;
		if (landing) {
			wantPitch = 18f;
		} else {
			double err = wantY - p.getY();
			wantPitch = err > 0 ? (float) -Math.min(maxUp.get(), err * 0.6) : (float) Math.min(maxDown.get(), -err * 0.4);
		}
		if (groundBelow(p, avoidGround.getInt()) && !landing) wantPitch = (float) -maxUp.get();
		p.setXRot(p.getXRot() + (wantPitch - p.getXRot()) * turn.getFloat());

		// a firework whenever speed drops
		if (fwTimer > 0) fwTimer--;
		if (!landing && fwTimer <= 0 && Move.horizontalSpeed(p) < minSpeed.get()) {
			if (useFirework(p)) fwTimer = fwInterval.getInt();
			else finish("Out of fireworks.");
		}
	}

	private boolean useFirework(LocalPlayer p) {
		if (p.getOffhandItem().is(Items.FIREWORK_ROCKET)) {
			mc.gameMode.useItem(p, InteractionHand.OFF_HAND);
			return true;
		}
		int slot = Placer.findHotbar(s -> s.is(Items.FIREWORK_ROCKET));
		if (slot == -1) return false;
		int prev = p.getInventory().getSelectedSlot();
		p.getInventory().setSelectedSlot(slot);
		mc.gameMode.useItem(p, InteractionHand.MAIN_HAND);
		p.getInventory().setSelectedSlot(prev);
		return true;
	}

	private boolean groundBelow(LocalPlayer p, int blocks) {
		Vec3 from = p.position();
		var r = mc.level.clip(new ClipContext(from, from.add(0, -blocks, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
		return r.getType() != HitResult.Type.MISS;
	}

	private void finish(String message) {
		Commands.say("ElytraBot: " + message);
		hasTarget = false;
		setEnabled(false);
	}

	@Override
	protected void onDisable() {
		mc.options.keyJump.setDown(false);
	}

	@Override
	public void onWorldLeave() {
		hasTarget = false;
	}
}
