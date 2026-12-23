package dev.mirny.zarya.common;

public final class NukeTimeline {
    public static final double MUSIC_AT = 3;
    public static final double LAST_SONG_LEFT = 120;
    public static final double WHITE_IN = 1.2;
    public static final double WHITE_FOR = 10;
    public static final double TO_BLACK = 1.5;
    public static final double RESET_AT = WHITE_FOR + TO_BLACK;
    public static final double CLEAR_AT = RESET_AT + 2.5;

    private NukeTimeline() {
    }

    public static float cover(double since) {
        if (since < 0 || since >= CLEAR_AT) return 0;
        return (float) Math.min(1, since / WHITE_IN);
    }

    public static float white(double since) {
        if (since < WHITE_FOR) return 1F;
        return (float) Math.max(0, 1 - (since - WHITE_FOR) / TO_BLACK);
    }
}
