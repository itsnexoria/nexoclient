package net.nexoria.client.modules;

import net.minecraft.client.player.LocalPlayer;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.InteractionHand;
import net.nexoria.client.core.Category;
import net.nexoria.client.core.Humanize;
import net.nexoria.client.core.Module;
import net.nexoria.client.setting.BoolSetting;
import net.nexoria.client.setting.NumberSetting;

public class AntiAFK extends Module {
	private final NumberSetting interval = num("Interval (sec)", 30, 1, 300, 1);
	private final NumberSetting jitter = num("Interval Jitter %", 25, 0, 80, 5);
	private final BoolSetting rotate = bool("Rotate", true);
	private final NumberSetting rotateAmount = num("Rotate Amount (deg)", 8, 1, 60, 1);
	private final BoolSetting swing = bool("Swing Arm", true);
	private final BoolSetting hop = bool("Jump", false);
	private final BoolSetting walk = bool("Walk Around", false);
	private int ticks;
	private int next = -1;
	private int walkLeft;
	private int walkKey = -1;

	public AntiAFK() {
		super("AntiAFK", "Does small human-looking actions so you don't get kicked for being idle.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		LocalPlayer p = mc.player;
		if (walkLeft > 0 && --walkLeft == 0) releaseWalk();

		if (next < 0) next = rollInterval();
		ticks++;
		if (ticks < next) return;
		ticks = 0;
		next = rollInterval();

		List<Runnable> actions = new ArrayList<>();
		if (rotate.get()) actions.add(() -> p.setYRot(p.getYRot() + (float) Humanize.between(-rotateAmount.get(), rotateAmount.get())));
		if (swing.get()) actions.add(() -> p.swing(InteractionHand.MAIN_HAND));
		if (hop.get()) actions.add(() -> {
			if (p.onGround()) p.setDeltaMovement(p.getDeltaMovement().x, 0.42, p.getDeltaMovement().z);
		});
		if (walk.get()) actions.add(() -> {
			if (walkLeft > 0) return;
			KeyMapping[] keys = {mc.options.keyUp, mc.options.keyLeft, mc.options.keyRight, mc.options.keyDown};
			walkKey = Humanize.between(0, keys.length - 1);
			keys[walkKey].setDown(true);
			walkLeft = Humanize.between(4, 12);
		});
		if (actions.isEmpty()) return;
		actions.get(Humanize.between(0, actions.size() - 1)).run();
	}

	private int rollInterval() {
		int base = interval.getInt() * 20;
		double spread = base * jitter.get() / 100.0;
		return Math.max(20, (int) Math.round(base + Humanize.between(-spread, spread)));
	}

	private void releaseWalk() {
		KeyMapping[] keys = {mc.options.keyUp, mc.options.keyLeft, mc.options.keyRight, mc.options.keyDown};
		if (walkKey >= 0) keys[walkKey].setDown(false);
		walkKey = -1;
	}

	@Override
	protected void onDisable() {
		releaseWalk();
		walkLeft = 0;
		ticks = 0;
		next = -1;
	}
}
