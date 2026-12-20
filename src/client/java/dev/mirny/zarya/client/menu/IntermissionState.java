package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.net.IntermissionPayload;

public final class IntermissionState {
    private static volatile IntermissionPayload data;
    private static volatile long receivedNanos;

    private IntermissionState() {
    }

    public static void set(IntermissionPayload payload) {
        data = payload;
        receivedNanos = System.nanoTime();
    }

    public static IntermissionPayload get() {
        return data;
    }

    public static int secondsElapsed() {
        IntermissionPayload p = data;
        if (p == null) return 0;
        return (int) (p.seconds() + (System.nanoTime() - receivedNanos) / 1e9);
    }

    public static int secondsLeft() {
        IntermissionPayload p = data;
        if (p == null) return 0;
        double left = p.seconds() - (System.nanoTime() - receivedNanos) / 1e9;
        return (int) Math.max(0, Math.ceil(left));
    }
}
