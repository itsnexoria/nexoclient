package net.nexoria.client.core;

/** Estimates server TPS from the time packet (sent every 20 server ticks) and spots connection stalls. */
public final class Tps {
	private static final long[] GAPS = new long[5];
	private static int index;
	private static int count;
	private static long lastTime;
	private static volatile long lastPacket;

	private Tps() {}

	static void onPacket() {
		lastPacket = System.currentTimeMillis();
	}

	static synchronized void onTimeUpdate() {
		long now = System.currentTimeMillis();
		if (lastTime != 0) {
			GAPS[index] = now - lastTime;
			index = (index + 1) % GAPS.length;
			count = Math.min(count + 1, GAPS.length);
		}
		lastTime = now;
	}

	/** -1 until there is enough data. */
	public static synchronized float get() {
		if (count == 0) return -1f;
		long total = 0;
		for (int i = 0; i < count; i++) total += GAPS[i];
		return Math.min(20f, 20_000f * count / Math.max(1L, total));
	}

	/** Milliseconds since the server last sent anything. */
	public static long silence() {
		return lastPacket == 0 ? 0 : System.currentTimeMillis() - lastPacket;
	}

	public static synchronized void reset() {
		index = 0;
		count = 0;
		lastTime = 0;
		lastPacket = 0;
	}
}
