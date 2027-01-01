package dev.mirny.zarya.client;

import dev.mirny.zarya.common.CrewRow;
import java.util.HashMap;
import java.util.Map;

public final class CrewHearts {
    public interface Fill {
        void fill(int x, int y, int width, int height, int argb);
    }

    private static final int GLASS = 0xFF030509;
    private static final int EDGE = 0xFF3A3C3F;
    private static final int ALARM = 0xFF6D1618;
    private static final int ALARM_LINE = 0xFFFFD9D9;
    private static final double BASELINE = 0.58;

    private static final class Heart {
        private final HeartTrace trace;
        private long last = System.nanoTime();
        private double clock;

        private Heart(HeartRhythm rhythm) {
            trace = new HeartTrace(rhythm);
        }
    }

    private static final Map<Integer, Heart> HEARTS = new HashMap<>();

    private CrewHearts() {
    }

    static void clear() {
        HEARTS.clear();
    }

    private static HeartRhythm rhythm(CrewRow row) {
        return HeartRhythm.of(row.health(), row.state(), row.stopped());
    }

    public static int colour(CrewRow row) {
        return rhythm(row).colour();
    }

    public static int width(int cell) {
        return HeartTrace.COLUMNS * cell + 4;
    }

    public static void draw(Fill g, CrewRow row, int x, int y, int height, int cell) {
        HeartRhythm rhythm = rhythm(row);
        Heart heart = HEARTS.computeIfAbsent(row.id(), id -> new Heart(rhythm));
        long now = System.nanoTime();
        double seconds = (now - heart.last) / 1e9;
        heart.last = now;
        heart.clock += seconds;
        heart.trace.advance(seconds, rhythm);
        paint(g, heart.trace, rhythm, rhythm.lit(heart.clock), x, y, height, cell);
    }

    static void paint(Fill g, HeartTrace trace, HeartRhythm rhythm, boolean lit, int x, int y, int height, int cell) {
        int width = width(cell);
        g.fill(x, y, width, height, lit ? HeartRhythm.RED : EDGE);
        g.fill(x + 1, y + 1, width - 2, height - 2, lit ? ALARM : GLASS);
        int middle = y + (int) Math.round(height * BASELINE);
        int colour = lit ? ALARM_LINE : rhythm.colour();
        for (int i = 0; i < HeartTrace.COLUMNS; i++) {
            if (!trace.drawn(i)) continue;
            int at = trace.height(i);
            int high = at;
            int low = at;
            if (i > 0 && trace.drawn(i - 1)) {
                int before = trace.height(i - 1);
                if (before > at) high = before - 1;
                else if (before < at) low = before + 1;
            }
            double fresh = 1 - trace.age(i) / (double) HeartTrace.COLUMNS;
            int alpha = (int) Math.round(255 * (0.4 + 0.6 * Math.pow(fresh, 1.3)));
            g.fill(x + 2 + i * cell, middle - high * cell - cell / 2, cell, (high - low + 1) * cell, colour & 0xFFFFFF | alpha << 24);
        }
    }
}
