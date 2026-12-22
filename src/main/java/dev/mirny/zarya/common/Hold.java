package dev.mirny.zarya.common;

public final class Hold {
    public static final int GRACE_TICKS = 6;

    public enum Step {
        WORKING,
        DONE,
        DROPPED
    }

    private final int needed;
    private int done;
    private long lastPress;

    public Hold(int needed, long now) {
        this.needed = Math.max(1, needed);
        this.lastPress = now;
    }

    public void press(long now) {
        lastPress = now;
    }

    public Step tick(long now) {
        if (done >= needed) return Step.DONE;
        if (now - lastPress > GRACE_TICKS) return Step.DROPPED;
        return ++done >= needed ? Step.DONE : Step.WORKING;
    }

    public float progress() {
        return done / (float) needed;
    }

    public int percent() {
        return (int) (100L * done / needed);
    }
}
