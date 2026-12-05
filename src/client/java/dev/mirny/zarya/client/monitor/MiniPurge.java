package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.common.PurgeTimeline;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;
import java.util.List;
import java.util.Locale;

final class MiniPurge {
    private static final int BLACK = 0xFF000000;
    private static final int RED = 0xFFE01B24;
    private static final int RED_DIM = 0xFF9A1B22;
    private static final int PINK = 0xFFF08A86;
    private static final int WHITE = 0xFFE8EEF4;
    private static final int GREEN = 0xFF5CE08A;
    private static final int AMBER = 0xFFFFB347;

    private static final float MAX_TITLE = 10.5F;
    private static final float TITLE_SHARE = 0.32F;

    private static final float FRAME_INSET = 4;
    private static final float FRAME = 2.5F;
    private static final float PAD = 7;
    private static final float TERMINAL_SCALE = 1F;
    private static final float TERMINAL_LINE = 10F;
    private static final float STAMP_WIDTH = 46;

    private MiniPurge() {
    }

    private static final int NARROW = 150;
    private static final int SHORT = 150;
    private static final int WIDE = 300;

    static void draw(Canvas c, int w, int h, Snapshot s, float time, double age) {
        if (w < NARROW) tall(c, w, h, time, age);
        else if (h < SHORT) strip(c, w, h, time, age);
        else full(c, w, h, s, time, age);
    }

    private static void strip(Canvas c, int w, int h, float time, double age) {
        boolean done = age >= PurgeTimeline.SHUTDOWN_AT;
        boolean wide = w >= WIDE;
        c.layer(0);
        c.rect(0, 0, w, h, BLACK);
        c.layer(1);
        frame(c, FRAME_INSET, FRAME_INSET, w - FRAME_INSET, h - FRAME_INSET, FRAME, RED);
        float x0 = FRAME_INSET + FRAME + PAD;
        float x1 = w - FRAME_INSET - FRAME - PAD;
        float width = x1 - x0;

        float y = FRAME_INSET + FRAME + 4;
        String line2 = done ? "COMPLETE" : "IN PROGRESS";
        if (wide) {
            String title = "REACTOR PURGE " + line2;
            float scale = Math.min(3F, MiniScreens.fit(c, title, 3F, width));
            c.textCentered(title, w / 2F, y, scale, done ? GREEN : RED);
            y += 8 * scale + 5;
            y = readings(c, age, x0, x1, y);
        } else {
            float scale = Math.min(MAX_TITLE, Math.min(MiniScreens.fit(c, "REACTOR PURGE", MAX_TITLE, width),
                    MiniScreens.fit(c, line2, MAX_TITLE, width)));
            float lineHeight = 8 * scale + 0.45F * scale;
            c.textCentered("REACTOR PURGE", w / 2F, y, scale, RED);
            c.textCentered(line2, w / 2F, y + lineHeight, scale, done ? GREEN : RED);
            y += 2 * lineHeight + 4;
        }

        y += 4;
        String until = done ? "REACTOR OFFLINE" : (wide ? "REACTOR SHUTDOWN IN " : "SHUTDOWN IN ")
                + MonitorPurge.clock(PurgeTimeline.untilShutdown(age));
        c.text(until, x0, y, 1F, done ? GREEN : WHITE);
        c.textRight(String.format(Locale.ROOT, wide ? "PURGE %d%%" : "%d%%", percent(age)), x1, y, 1F, WHITE);
        y += 11;
        progress(c, x0, x1, y, age);
        y += 10;
        float bottom = h - FRAME_INSET - FRAME - 3;
        if (bottom - y >= TERMINAL_LINE + 7) terminal(c, age, x0, x1, y, bottom, time);
    }

    private static void tall(Canvas c, int w, int h, float time, double age) {
        boolean done = age >= PurgeTimeline.SHUTDOWN_AT;
        c.layer(0);
        c.rect(0, 0, w, h, BLACK);
        c.layer(1);
        frame(c, FRAME_INSET, FRAME_INSET, w - FRAME_INSET, h - FRAME_INSET, FRAME, RED);
        float x0 = FRAME_INSET + FRAME + 4;
        float x1 = w - FRAME_INSET - FRAME - 4;
        float width = x1 - x0;

        float y = FRAME_INSET + FRAME + 4;
        float scale = Math.min(MAX_TITLE, MiniScreens.fit(c, "REACTOR", MAX_TITLE, width));
        for (String word : new String[]{"REACTOR", "PURGE"}) {
            c.textCentered(word, w / 2F, y, scale, RED);
            y += 8 * scale + 1;
        }
        String line3 = done ? "COMPLETE" : "IN PROGRESS";
        float small = MiniScreens.fit(c, line3, 2F, width);
        c.textCentered(line3, w / 2F, y, small, done ? GREEN : RED);
        y += 8 * small + 7;

        String[] labels = {"BREAKERS", "M.A.S.S.", "HDEF", "LASERS ON", "MRSA"};
        String[] values = readingValues(age);
        int[] colors = readingColors(age);
        for (int i = 0; i < labels.length; i++) {
            c.text(labels[i], x0, y + 1, 0.9F, PINK);
            c.textRight(values[i], x1, y, 1.2F, colors[i]);
            y += 12;
        }

        y += 5;
        c.text(done ? "REACTOR" : "SHUTDOWN IN", x0, y, 1F, done ? GREEN : WHITE);
        y += 11;
        String clock = done ? "OFFLINE" : MonitorPurge.clock(PurgeTimeline.untilShutdown(age));
        float clockScale = MiniScreens.fit(c, clock, 2F, width);
        c.text(clock, x0, y, clockScale, done ? GREEN : WHITE);
        y += 8 * clockScale + 4;
        c.text(String.format(Locale.ROOT, "PURGE %d%%", percent(age)), x0, y, 1F, WHITE);
        y += 11;
        progress(c, x0, x1, y, age);
        y += 11;

        int shown = PurgeTimeline.linesShown(age);
        if (shown == 0) return;
        PurgeTimeline.Line line = PurgeTimeline.LINES.get(shown - 1);
        String text = line.status() == null ? line.text() : line.text() + " " + line.status();
        int color = textColor(line.tone());
        float bottom = h - FRAME_INSET - FRAME - 4;
        for (String row : MonitorBsod.wrap(c, text, width, 0.9F)) {
            if (y + 8 > bottom) break;
            c.text(row, x0, y, 0.9F, color);
            y += 9.5F;
        }
    }

    private static int percent(double age) {
        return (int) Math.min(100, Math.floor(100 * age / PurgeTimeline.LENGTH));
    }

    private static void progress(Canvas c, float x0, float x1, float y, double age) {
        float fraction = (float) Math.max(0, Math.min(1, age / PurgeTimeline.LENGTH));
        frame(c, x0, y, x1, y + 6, 1.2F, RED);
        c.rect(x0 + 2.4F, y + 2.4F, (x1 - x0 - 4.8F) * fraction, 1.2F, RED);
    }

    private static void full(Canvas c, int w, int h, Snapshot s, float time, double age) {
        boolean done = age >= PurgeTimeline.SHUTDOWN_AT;

        c.layer(0);
        c.rect(0, 0, w, h, BLACK);

        c.layer(1);
        frame(c, FRAME_INSET, FRAME_INSET, w - FRAME_INSET, h - FRAME_INSET, FRAME, RED);
        float x0 = FRAME_INSET + FRAME + PAD;
        float x1 = w - FRAME_INSET - FRAME - PAD;
        float width = x1 - x0;

        float y = FRAME_INSET + FRAME + 4;
        if (((int) (time * 2)) % 2 == 0) c.rect(x0, y + 1, 5, 5, RED);
        c.text("PROJECT ZARYA", x0 + 9, y, 1F, RED);
        c.textRight("FACILITY STATUS: CRITICAL", x1, y, 1F, RED);
        y += 11;
        c.rect(x0, y, width, 1.2F, RED);
        y += 7;

        String line1 = "REACTOR PURGE";
        String line2 = done ? "COMPLETE" : "IN PROGRESS";
        float scale = Math.min(MAX_TITLE, Math.min(MiniScreens.fit(c, line1, MAX_TITLE, width), MiniScreens.fit(c, line2, MAX_TITLE, width)));
        scale = Math.min(scale, TITLE_SHARE * h / (2 * 8 + 0.9F));
        float lineHeight = 8 * scale + 0.45F * scale;
        c.textCentered(line1, w / 2F, y, scale, RED);
        c.textCentered(line2, w / 2F, y + lineHeight, scale, done ? GREEN : RED);
        y += 2 * lineHeight + 5;

        y = readings(c, age, x0, x1, y);

        y += 5;
        String until = done ? "REACTOR OFFLINE" : "REACTOR SHUTDOWN IN " + MonitorPurge.clock(PurgeTimeline.untilShutdown(age));
        c.text(until, x0, y, 1F, done ? GREEN : WHITE);
        c.textRight(String.format(Locale.ROOT, "PURGE %d%%", (int) Math.min(100, Math.floor(100 * age / PurgeTimeline.LENGTH))),
                x1, y, 1F, WHITE);
        y += 11;
        progress(c, x0, x1, y, age);
        y += 11;

        terminal(c, age, x0, x1, y, h - FRAME_INSET - FRAME - 3, time);
    }

    private static String[] readingValues(double age) {
        return new String[]{
                PurgeTimeline.breakersConfirmed(age) + "/" + ReactorConstants.BREAKERS,
                String.format(Locale.ROOT, "%.0f%%", PurgeTimeline.massPercent(age)),
                String.format(Locale.ROOT, "%.0f%%", PurgeTimeline.hdefPercent(age)),
                (ReactorConstants.CBLS - PurgeTimeline.cblsDisengaged(age)) + "/" + ReactorConstants.CBLS,
                age < PurgeTimeline.MRSA_RESTART_AT ? "FAILED"
                        : age < PurgeTimeline.MRSA_ONLINE_AT ? "RESTART"
                        : String.format(Locale.ROOT, "%.0f%%", PurgeTimeline.mrsaPercent(age))};
    }

    private static int[] readingColors(double age) {
        return new int[]{
                PurgeTimeline.breakersConfirmed(age) >= ReactorConstants.BREAKERS ? GREEN : WHITE,
                age >= PurgeTimeline.MASS_START + PurgeTimeline.MASS_RAMP ? GREEN : WHITE,
                age >= PurgeTimeline.HDEF_START + PurgeTimeline.HDEF_RAMP ? GREEN : WHITE,
                PurgeTimeline.cblsDisengaged(age) >= ReactorConstants.CBLS ? GREEN
                        : PurgeTimeline.cblsReconnected(age) >= ReactorConstants.CBLS ? AMBER : WHITE,
                age < PurgeTimeline.MRSA_RESTART_AT ? RED
                        : age < PurgeTimeline.MRSA_START + PurgeTimeline.MRSA_RAMP ? AMBER : GREEN};
    }

    private static float readings(Canvas c, double age, float x0, float x1, float y) {
        String[] labels = {"BREAKERS", "M.A.S.S.", "HDEF", "LASERS ON", "MRSA"};
        String[] values = readingValues(age);
        int[] colors = readingColors(age);
        float cell = (x1 - x0) / labels.length;
        for (int i = 0; i < labels.length; i++) {
            float cx = x0 + cell * (i + 0.5F);
            c.textCentered(labels[i], cx, y, 0.9F, PINK);
            c.textCentered(values[i], cx, y + 10, 1.35F, colors[i]);
        }
        return y + 10 + 8 * 1.35F;
    }

    private static void terminal(Canvas c, double age, float x0, float x1, float top, float bottom, float time) {
        frame(c, x0, top, x1, bottom, 1.2F, RED_DIM);
        float left = x0 + 4;
        float right = x1 - 4;
        float innerTop = top + 4;
        int rows = Math.max(1, (int) ((bottom - top - 7) / TERMINAL_LINE));
        List<PurgeTimeline.Line> lines = PurgeTimeline.LINES;
        int shown = PurgeTimeline.linesShown(age);
        int first = Math.max(0, shown - rows);
        for (int i = first; i < shown; i++) {
            PurgeTimeline.Line line = lines.get(i);
            float y = innerTop + (i - first) * TERMINAL_LINE;
            c.text(String.format(Locale.ROOT, "[%5.1f]", line.at()), left, y, TERMINAL_SCALE, RED_DIM);
            float room = right - left - STAMP_WIDTH;
            if (line.status() != null) {
                float status = c.textWidth(line.status(), TERMINAL_SCALE);
                c.textRight(line.status(), right, y, TERMINAL_SCALE, statusColor(line.tone()));
                room -= status + 6;
            }
            c.text(MiniScreens.clip(c, line.text(), TERMINAL_SCALE, room), left + STAMP_WIDTH, y, TERMINAL_SCALE, textColor(line.tone()));
        }
        if (shown > 0 && ((int) (time * 3)) % 2 == 0) {
            float y = innerTop + (shown - 1 - first) * TERMINAL_LINE + TERMINAL_LINE;
            if (y + 6 < bottom - 2) c.rect(left + STAMP_WIDTH, y + 1, 5, 6, PINK);
        }
    }

    private static int textColor(PurgeTimeline.Tone tone) {
        return switch (tone) {
            case HEAD -> WHITE;
            case WARN -> AMBER;
            default -> PINK;
        };
    }

    private static int statusColor(PurgeTimeline.Tone tone) {
        return switch (tone) {
            case OK -> GREEN;
            case WARN -> AMBER;
            case BAD -> RED;
            default -> WHITE;
        };
    }

    private static void frame(Canvas c, float x0, float y0, float x1, float y1, float t, int color) {
        c.rect(x0, y0, x1 - x0, t, color);
        c.rect(x0, y1 - t, x1 - x0, t, color);
        c.rect(x0, y0 + t, t, y1 - y0 - 2 * t, color);
        c.rect(x1 - t, y0 + t, t, y1 - y0 - 2 * t, color);
    }
}
