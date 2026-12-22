package dev.mirny.zarya.common;

public final class ProgressBar {
    public static final int WIDTH = 20;

    private ProgressBar() {
    }

    public static String of(String doing, float progress) {
        float done = Math.max(0, Math.min(1, progress));
        int full = (int) (done * WIDTH);
        return doing + " [" + "#".repeat(full) + "-".repeat(WIDTH - full) + "] " + (int) (done * 100) + "%";
    }
}
