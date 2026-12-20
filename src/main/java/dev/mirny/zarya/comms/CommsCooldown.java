package dev.mirny.zarya.comms;

public final class CommsCooldown {
    public static final int SECONDS = 30;
    public static final int TICKS = SECONDS * 20;

    private CommsCooldown() {
    }

    public static long remaining(long now, long readyAt) {
        return Math.max(0, readyAt - now);
    }

    public static boolean ready(long now, long readyAt) {
        return now >= readyAt;
    }
}
