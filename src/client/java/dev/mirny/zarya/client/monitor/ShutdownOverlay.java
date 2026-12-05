package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.ShutdownTimeline;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;
import java.util.function.Consumer;

final class ShutdownOverlay {
    static final float BAND = 0.10F;
    static final float DIM = 0.14F;

    private static final int AMBER = 0xFFFFB347;
    private static final int AMBER_DIM = 0xFF8A5A1E;
    private static final int RED = 0xFFFF5A4D;
    private static final int WHITE = 0xFFE8EEF4;

    private ShutdownOverlay() {
    }

    static double ageOf(Snapshot s) {
        return s == dev.mirny.zarya.ClientState.get() ? dev.mirny.zarya.ClientState.shutdownAge() : s.shutdownAge();
    }

    static boolean active(Snapshot s) {
        return s.shuttingDown() && s.monitorState() == Snapshot.MONITORS_ON && s.monitorError() < 0 && s.bootAge() < 0
                && s.meltdown() == Meltdown.P1.ordinal();
    }

    static void draw(Canvas c, int w, int h, Snapshot s, float time, double age, Consumer<Canvas> underlying) {
        float top = h * BAND;
        float bottom = h * (1 - BAND);
        underlying.accept(new Tinted(c, DIM));
        underlying.accept(new Clipped(c, 0, top));
        underlying.accept(new Clipped(c, bottom, h));
        panel(c, w, top, bottom, s, time, age);
    }

    private static void panel(Canvas c, int w, float top, float bottom, Snapshot s, float time, double age) {
        float rh = bottom - top;
        float x0 = w * 0.06F;
        float x1 = w * 0.94F;
        float width = x1 - x0;
        float unit = Math.max(0.6F, Math.min(1.3F, w / 560F));

        boolean failed = s.cblStuck();
        boolean disengaged = s.lasersDisengaged();
        boolean out = disengaged && age >= ShutdownTimeline.CORE_OUT_AT;
        boolean blink = ((long) (time * 2)) % 2 == 0;
        int tone = failed ? (blink ? RED : AMBER_DIM) : AMBER;

        String line1 = out ? "REACTOR OFFLINE" : "EMERGENCY SHUTDOWN";
        String line2 = failed ? "CBL DISENGAGE FAILED" : disengaged ? "CBL DISENGAGE CONFIRMED" : "IN PROGRESS";
        float titleScale = Math.min(Math.min(fit(c, line1, 6.5F, width * 0.9F), fit(c, line2, 6.5F, width * 0.9F)), rh * 0.16F / 8.9F);
        float titleHeight = 8 * titleScale + 0.45F * titleScale;
        float rowH = 13.5F * unit;
        float barBlock = 13 * unit + 10 + 6;
        float listScale = 1.2F * unit;
        float longest = 0;
        for (String name : ShutdownTimeline.STEP_NAMES) longest = Math.max(longest, c.textWidth(name, listScale));
        boolean list = rh >= 2 * titleHeight + 4 * rowH + barBlock + 36 * unit && longest + 26 * unit <= width;

        float total = 2 * titleHeight + 10 + (list ? 4 * rowH + 8 : 0) + barBlock;
        float y = top + Math.max(6, (rh - total) / 2);

        c.layer(1);
        c.rect(0, top, w, 2, AMBER);
        c.rect(0, bottom - 2, w, 2, AMBER);
        frame(c, x0 - 8, y - 6, x1 + 8, y + total + 6, 1.5F, AMBER_DIM);

        c.textCentered(line1, w / 2F, y, titleScale, AMBER);
        c.textCentered(line2, w / 2F, y + titleHeight, titleScale, failed ? tone : AMBER);
        y += 2 * titleHeight + 10;

        if (list) {
            int done = ShutdownTimeline.stepsDone(age);
            for (int i = 0; i < ShutdownTimeline.STEP_NAMES.length; i++) {
                boolean on = i < done || disengaged || failed;
                c.text(on ? "[X]" : "[ ]", x0, y, 1.2F * unit, on ? AMBER : AMBER_DIM);
                c.text(ShutdownTimeline.STEP_NAMES[i], x0 + 26 * unit, y, 1.2F * unit, on ? AMBER : AMBER_DIM);
                y += rowH;
            }
            y += 8;
        }

        double left = ShutdownTimeline.untilDisengage(age);
        String status = failed ? "CBL DISENGAGE  0/8" : disengaged ? "CBL DISENGAGE  8/8"
                : "CBL DISENGAGE IN " + clock(left);
        double share = Math.max(0, Math.min(1, age / ShutdownTimeline.DISENGAGE_AT));
        String pct = String.format(Locale.ROOT, "%d%%", (int) Math.floor(100 * share));
        float statusScale = Math.min(1.3F * unit, fit(c, status, 1.3F * unit, width));
        boolean showPct = c.textWidth(status, statusScale) + c.textWidth(pct, statusScale) + 12 <= width;
        c.text(status, x0, y, statusScale, failed ? tone : AMBER);
        if (showPct) c.textRight(pct, x1, y, statusScale, WHITE);
        y += 13 * unit + 4;
        frame(c, x0, y, x1, y + 8, 1.5F, AMBER);
        c.rect(x0 + 3, y + 2.5F, (width - 6) * (float) share, 3, failed ? tone : AMBER);
    }

    static String clock(double seconds) {
        int t = (int) Math.ceil(seconds - 1e-9);
        return String.format(Locale.ROOT, "%d:%02d", t / 60, t % 60);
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

    private static int tint(int argb, float k) {
        int r = Math.min(255, (int) (((argb >> 16) & 0xFF) * k));
        int g = Math.min(255, (int) (((argb >> 8) & 0xFF) * k));
        int b = Math.min(255, (int) ((argb & 0xFF) * k));
        return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    private static final class Tinted implements Canvas {
        private final Canvas c;
        private final float k;

        Tinted(Canvas c, float k) {
            this.c = c;
            this.k = k;
        }

        @Override
        public void layer(int layer) {
            c.layer(layer);
        }

        @Override
        public void rect(float x, float y, float w, float h, int argb) {
            c.rect(x, y, w, h, tint(argb, k));
        }

        @Override
        public void tri(float x0, float y0, float x1, float y1, float x2, float y2, int argb) {
            c.tri(x0, y0, x1, y1, x2, y2, tint(argb, k));
        }

        @Override
        public void text(String text, float x, float y, float scale, int argb) {
            c.text(text, x, y, scale, tint(argb, k));
        }

        @Override
        public float textWidth(String text, float scale) {
            return c.textWidth(text, scale);
        }
    }

    private static final class Clipped implements Canvas {
        private final Canvas c;
        private final float y0;
        private final float y1;

        Clipped(Canvas c, float y0, float y1) {
            this.c = c;
            this.y0 = y0;
            this.y1 = y1;
        }

        @Override
        public void layer(int layer) {
            c.layer(layer);
        }

        @Override
        public void rect(float x, float y, float w, float h, int argb) {
            float top = Math.max(y, y0);
            float bottom = Math.min(y + h, y1);
            if (bottom > top) c.rect(x, top, w, bottom - top, argb);
        }

        @Override
        public void tri(float ax, float ay, float bx, float by, float cx, float cy, int argb) {
            float lo = Math.min(ay, Math.min(by, cy));
            float hi = Math.max(ay, Math.max(by, cy));
            if (lo >= y0 && hi <= y1) c.tri(ax, ay, bx, by, cx, cy, argb);
        }

        @Override
        public void text(String text, float x, float y, float scale, int argb) {
            if (y >= y0 && y + 8 * scale <= y1) c.text(text, x, y, scale, argb);
        }

        @Override
        public float textWidth(String text, float scale) {
            return c.textWidth(text, scale);
        }
    }
}
