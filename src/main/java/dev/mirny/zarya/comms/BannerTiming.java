package dev.mirny.zarya.comms;

public final class BannerTiming {
    public static final int BASE_TICKS = 200;
    public static final int FREE_CHARS = 150;
    public static final int CHARS_PER_SECOND = 15;
    public static final int ANNOUNCEMENT_LIMIT = 350;
    public static final int MIN_MESSAGE = 10;

    private BannerTiming() {
    }

    public static int ticks(int length) {
        int over = Math.max(0, length - FREE_CHARS);
        return BASE_TICKS + (int) Math.ceil(over / (double) CHARS_PER_SECOND) * 20;
    }
}
