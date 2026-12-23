package dev.mirny.zarya.common;

import java.util.Arrays;

public final class DoorjackCharges {
    public static final int MAX = 3;
    public static final long RECHARGE_TICKS = 20 * 180;

    private DoorjackCharges() {
    }

    public static long[] pending(long[] recharge, long now) {
        return Arrays.stream(recharge).filter(at -> at > now).toArray();
    }

    public static int charges(long[] recharge, long now) {
        return Math.max(0, MAX - pending(recharge, now).length);
    }

    public static long ticksToNext(long[] recharge, long now) {
        return Arrays.stream(pending(recharge, now)).map(at -> at - now).min().orElse(0);
    }

    public static float progress(long[] recharge, long now) {
        long left = ticksToNext(recharge, now);
        return left == 0 ? 1F : Math.max(0F, 1F - left / (float) RECHARGE_TICKS);
    }

    public static String clock(long ticks) {
        long seconds = (ticks + 19) / 20;
        return seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
    }

    public static long[] spend(long[] recharge, long now) {
        long[] waiting = pending(recharge, now);
        if (waiting.length >= MAX) return waiting;
        long[] next = Arrays.copyOf(waiting, waiting.length + 1);
        next[waiting.length] = now + RECHARGE_TICKS;
        return next;
    }
}
