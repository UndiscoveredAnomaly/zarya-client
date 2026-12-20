package dev.mirny.zarya.common.chat;

public final class ChatLineLimits {
    public static final int SPEAKER = 64;
    public static final int TAG = 128;
    public static final int TEXT = 2048;

    private ChatLineLimits() {
    }

    public static String fit(String value, int max) {
        if (value == null || value.length() <= max) return value;
        int end = max;
        if (Character.isHighSurrogate(value.charAt(end - 1)) && Character.isLowSurrogate(value.charAt(end))) end--;
        return value.substring(0, end);
    }
}
