package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.common.PurgeTimeline;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;
import java.util.List;
import java.util.Locale;

final class MonitorPurge {
    private static final int BLACK = 0xFF000000;
    private static final int RED = 0xFFE01B24;
    private static final int RED_DIM = 0xFF9A1B22;
    private static final int PINK = 0xFFF08A86;
    private static final int WHITE = 0xFFE8EEF4;
    private static final int GREEN = 0xFF5CE08A;
    private static final int AMBER = 0xFFFFB347;

    private static final float MAX_TITLE = 10.5F;
    private static final float TITLE_SHARE = 0.40F;

    private static final float FRAME_INSET = 5;
    private static final float FRAME = 3;
    private static final float PAD = 9;
    private static final float TERMINAL_SCALE = 1.2F;
    private static final float TERMINAL_LINE = 12.6F;
    private static final float STAMP_WIDTH = 56;

    private MonitorPurge() {
    }

    static void draw(Canvas c, Snapshot s, float time, double age) {
        int w = MonitorScreens.W;
        int h = MonitorScreens.H;
        boolean done = age >= PurgeTimeline.SHUTDOWN_AT;

        c.layer(0);
        c.rect(0, 0, w, h, BLACK);

        c.layer(1);
        frame(c, FRAME_INSET, FRAME_INSET, w - FRAME_INSET, h - FRAME_INSET, FRAME, RED);
        float x0 = FRAME_INSET + FRAME + PAD;
        float x1 = w - FRAME_INSET - FRAME - PAD;
        float width = x1 - x0;

        float y = FRAME_INSET + FRAME + 5;
        if (((int) (time * 2)) % 2 == 0) c.rect(x0, y + 1, 6, 6, RED);
        c.text("PROJECT ZARYA", x0 + 11, y, 1.3F, RED);
        c.textRight("FACILITY STATUS: CRITICAL", x1, y, 1.3F, RED);
        y += 13;
        c.rect(x0, y, width, 1.5F, RED);
        y += 10;

        String line1 = "REACTOR PURGE";
        String line2 = done ? "COMPLETE" : "IN PROGRESS";
        float scale = Math.min(MAX_TITLE, Math.min(fit(c, line1, MAX_TITLE, width), fit(c, line2, MAX_TITLE, width)));
        scale = Math.min(scale, TITLE_SHARE * h / (2 * 8 + 0.9F));
        float lineHeight = 8 * scale + 0.45F * scale;
        c.textCentered(line1, w / 2F, y, scale, RED);
        c.textCentered(line2, w / 2F, y + lineHeight, scale, done ? GREEN : RED);
        y += 2 * lineHeight + 6;

        y = readings(c, s, age, x0, x1, y);

        y += 7;
        String until = done ? "REACTOR OFFLINE" : "REACTOR SHUTDOWN IN " + clock(PurgeTimeline.untilShutdown(age));
        c.text(until, x0, y, 1.3F, done ? GREEN : WHITE);
        c.textRight(String.format(Locale.ROOT, "PURGE %d%%", (int) Math.min(100, Math.floor(100 * age / PurgeTimeline.LENGTH))),
                x1, y, 1.3F, WHITE);
        y += 14;
        float fraction = (float) Math.max(0, Math.min(1, age / PurgeTimeline.LENGTH));
        frame(c, x0, y, x1, y + 7, 1.5F, RED);
        c.rect(x0 + 3, y + 2, (width - 6) * fraction, 3, RED);
        y += 15;

        terminal(c, age, x0, x1, y, h - FRAME_INSET - FRAME - 4, time);
    }

    private static float readings(Canvas c, Snapshot s, double age, float x0, float x1, float y) {
        String[] labels = {"BREAKERS", "M.A.S.S.", "HDEF", "LASERS ON", "MRSA"};
        String[] values = {
                PurgeTimeline.breakersConfirmed(age) + "/" + ReactorConstants.BREAKERS,
                String.format(Locale.ROOT, "%.0f%%", PurgeTimeline.massPercent(age)),
                String.format(Locale.ROOT, "%.0f%%", PurgeTimeline.hdefPercent(age)),
                (ReactorConstants.CBLS - PurgeTimeline.cblsDisengaged(age)) + "/" + ReactorConstants.CBLS,
                age < PurgeTimeline.MRSA_RESTART_AT ? "FAILED"
                        : age < PurgeTimeline.MRSA_ONLINE_AT ? "RESTART"
                        : String.format(Locale.ROOT, "%.0f%%", PurgeTimeline.mrsaPercent(age))};
        int[] colors = {
                PurgeTimeline.breakersConfirmed(age) >= ReactorConstants.BREAKERS ? GREEN : WHITE,
                age >= PurgeTimeline.MASS_START + PurgeTimeline.MASS_RAMP ? GREEN : WHITE,
                age >= PurgeTimeline.HDEF_START + PurgeTimeline.HDEF_RAMP ? GREEN : WHITE,
                PurgeTimeline.cblsDisengaged(age) >= ReactorConstants.CBLS ? GREEN
                        : PurgeTimeline.cblsReconnected(age) >= ReactorConstants.CBLS ? AMBER : WHITE,
                age < PurgeTimeline.MRSA_RESTART_AT ? RED
                        : age < PurgeTimeline.MRSA_START + PurgeTimeline.MRSA_RAMP ? AMBER : GREEN};
        float cell = (x1 - x0) / labels.length;
        for (int i = 0; i < labels.length; i++) {
            float cx = x0 + cell * (i + 0.5F);
            c.textCentered(labels[i], cx, y, 1.1F, PINK);
            c.textCentered(values[i], cx, y + 12, 1.55F, colors[i]);
        }
        return y + 12 + 8 * 1.55F;
    }

    private static void terminal(Canvas c, double age, float x0, float x1, float top, float bottom, float time) {
        frame(c, x0, top, x1, bottom, 1.5F, RED_DIM);
        float left = x0 + 5;
        float right = x1 - 5;
        float innerTop = top + 5;
        int rows = Math.max(1, (int) ((bottom - top - 9) / TERMINAL_LINE));
        List<PurgeTimeline.Line> lines = PurgeTimeline.LINES;
        int shown = PurgeTimeline.linesShown(age);
        int first = Math.max(0, shown - rows);
        for (int i = first; i < shown; i++) {
            PurgeTimeline.Line line = lines.get(i);
            float y = innerTop + (i - first) * TERMINAL_LINE;
            c.text(String.format(Locale.ROOT, "[%5.1f]", line.at()), left, y, TERMINAL_SCALE, RED_DIM);
            c.text(line.text(), left + STAMP_WIDTH, y, TERMINAL_SCALE, textColor(line.tone()));
            if (line.status() != null) c.textRight(line.status(), right, y, TERMINAL_SCALE, statusColor(line.tone()));
        }
        if (shown > 0 && ((int) (time * 3)) % 2 == 0) {
            float y = innerTop + (shown - 1 - first) * TERMINAL_LINE + TERMINAL_LINE;
            if (y + 7 < bottom - 2) c.rect(left + STAMP_WIDTH, y + 1, 6, 7, PINK);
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

    static String clock(double seconds) {
        int whole = (int) Math.ceil(Math.max(0, seconds));
        return String.format(Locale.ROOT, "%02d:%02d", whole / 60, whole % 60);
    }

    private static float fit(Canvas c, String text, float wanted, float maxWidth) {
        float width = c.textWidth(text, wanted);
        return width <= maxWidth ? wanted : wanted * maxWidth / width;
    }

    private static void frame(Canvas c, float x0, float y0, float x1, float y1, float t, int color) {
        c.rect(x0, y0, x1 - x0, t, color);
        c.rect(x0, y1 - t, x1 - x0, t, color);
        c.rect(x0, y0 + t, t, y1 - y0 - 2 * t, color);
        c.rect(x1 - t, y0 + t, t, y1 - y0 - 2 * t, color);
    }
}
