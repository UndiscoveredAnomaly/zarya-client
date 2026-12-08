package dev.mirny.zarya.common;

public final class CyclotronStates {
    public static final int IDLE = 0;
    public static final int LOCKED = 1;
    public static final int RUNNING = 2;
    public static final int DONE = 3;
    public static final int FAILED = 4;
    public static final int FAULT = 5;
    public static final int BROKEN = 6;

    private CyclotronStates() {
    }
}
