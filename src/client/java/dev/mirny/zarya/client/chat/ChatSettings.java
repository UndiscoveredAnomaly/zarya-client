package dev.mirny.zarya.client.chat;

public final class ChatSettings {
    public static final double MIN_LINGER = 3.0;
    public static final double MAX_LINGER = 120.0;

    private static volatile long visibleMillis = ChatLook.VISIBLE_MILLIS;
    private static volatile float backing = 1F;

    private ChatSettings() {
    }

    public static long visibleMillis() {
        return visibleMillis;
    }

    public static float backing() {
        return backing;
    }

    public static void setLinger(double seconds) {
        visibleMillis = Math.round(Math.max(MIN_LINGER, Math.min(MAX_LINGER, seconds)) * 1000.0);
    }

    public static void setBacking(double strength) {
        backing = (float) Math.max(0.0, Math.min(1.0, strength));
    }

    public static void reset() {
        visibleMillis = ChatLook.VISIBLE_MILLIS;
        backing = 1F;
    }
}
