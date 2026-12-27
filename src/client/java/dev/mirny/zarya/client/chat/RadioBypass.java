package dev.mirny.zarya.client.chat;

public final class RadioBypass {
    private static volatile boolean on;

    private RadioBypass() {
    }

    public static boolean on() {
        return on;
    }

    public static void set(boolean value) {
        on = value;
    }
}
