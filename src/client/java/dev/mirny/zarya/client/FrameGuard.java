package dev.mirny.zarya.client;

final class FrameGuard {
    static final double FPS = 30;
    static final int SECONDS = 5;
    private static final long WINDOW = 1_000_000_000L;

    private long start = Long.MIN_VALUE;
    private int frames;
    private int slow;

    void reset() {
        start = Long.MIN_VALUE;
        frames = 0;
        slow = 0;
    }

    static double floor(int limit) {
        return Math.min(FPS, limit * 0.9);
    }

    boolean frame(long now, double floor) {
        if (start == Long.MIN_VALUE || now < start) {
            start = now;
            frames = 0;
            return false;
        }
        frames++;
        long passed = now - start;
        if (passed < WINDOW) return false;
        slow = frames * (double) WINDOW / passed < floor ? slow + 1 : 0;
        start = now;
        frames = 0;
        return slow >= SECONDS;
    }
}
