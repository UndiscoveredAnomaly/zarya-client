package dev.mirny.zarya.client;

final class HeartTrace {
    static final int COLUMNS = 77;
    static final int LOWEST = -4;
    static final int HIGHEST = 6;
    private static final double SWEEP = 2.3;
    private static final double COLUMN = SWEEP / COLUMNS;
    private static final int GAP = 5;
    private static final int SAMPLES = 8;

    private final int[] heights = new int[COLUMNS];
    private int head = COLUMNS - 1;
    private double owed;
    private double phase;
    private double clock;

    HeartTrace(HeartRhythm rhythm) {
        advance(SWEEP, rhythm);
    }

    void advance(double seconds, HeartRhythm rhythm) {
        owed += Math.max(0, Math.min(SWEEP, seconds));
        while (owed >= COLUMN) {
            owed -= COLUMN;
            head = (head + 1) % COLUMNS;
            heights[head] = next(rhythm);
        }
    }

    private int next(HeartRhythm rhythm) {
        double peak = 0;
        for (int i = 0; i < SAMPLES; i++) {
            clock += COLUMN / SAMPLES;
            phase = (phase + COLUMN / SAMPLES / rhythm.beat()) % 1;
            double value = rhythm.at(phase, clock);
            if (rhythm.kind() != HeartRhythm.Kind.BEAT || Math.abs(value) > Math.abs(peak)) peak = value;
        }
        return Math.max(LOWEST, Math.min(HIGHEST, (int) Math.round(peak)));
    }

    int height(int column) {
        return heights[column];
    }

    boolean drawn(int column) {
        return age(column) < COLUMNS - GAP;
    }

    int age(int column) {
        return Math.floorMod(head - column, COLUMNS);
    }
}
