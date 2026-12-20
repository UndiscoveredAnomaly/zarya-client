package dev.mirny.zarya.common;

public final class LockerSlots {
    public static final int DEFAULT = 18;
    public static final int MIN = 9;
    public static final int MAX = 54;
    public static final int ROW = 9;

    private LockerSlots() {
    }

    public static int normalize(int wanted) {
        int rows = (Math.max(MIN, Math.min(MAX, wanted)) + ROW - 1) / ROW;
        return rows * ROW;
    }

    public static int rows(int slots) {
        return normalize(slots) / ROW;
    }
}
