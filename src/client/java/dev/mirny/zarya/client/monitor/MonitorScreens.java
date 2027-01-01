package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.block.MonitorKind;
import dev.mirny.zarya.common.CellType;
import dev.mirny.zarya.common.FanState;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.ReactorTemps;
import dev.mirny.zarya.common.Phase;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

public final class MonitorScreens {
    public static final int W = (int) Math.round((MonitorKind.COLS - 2 * MonitorKind.BEZEL) * MonitorKind.UNITS_PER_BLOCK);
    public static final int H = (int) Math.round((MonitorKind.ROWS / Math.cos(Math.toRadians(MonitorKind.TILT_DEGREES))
            - 2 * MonitorKind.BEZEL) * MonitorKind.UNITS_PER_BLOCK);

    static final int BG = 0xFF08121C;
    static final int FOOTER = 0xFF04080D;
    static final int FOOTER_TEXT = 0xFF3A4753;
    static final int CYAN = 0xFF5CC8F0;
    static final int WHITE = 0xFFE8EEF4;
    static final int GREY = 0xFF8895A3;
    static final int DIM = 0xFF3A4753;
    static final int GREEN = 0xFF5CE08A;
    static final int AMBER = 0xFFFFB347;
    static final int YELLOW = 0xFFFFCC00;
    static final int INK = 0xFF0A0A0A;
    static final String AUXILIARY = "AUXILIARY";
    static final int RED = 0xFFFF5A4D;
    static final int FRAME = 0xFF7A5424;
    static final int TRACK = 0xFF0B0805;
    static final int GRID_LINE = 0xFF241608;
    static final int GREY_METAL = 0xFF9DA6AF;
    static final int GREY_METAL_OFF = 0xFF5E6870;
    static final int LED_ON = 0xFFA6FF4D;
    static final int LED_OFF = 0xFF1E2A12;

    private MonitorScreens() {
    }

    static final int OFF = 0xFF020304;
    static final int BLANK = 0xFF0B1620;

    public static void draw(Canvas c, MonitorKind kind, Snapshot s, float time, float bootAge) {
        draw(c, kind, s, time, bootAge, s.bsodAge(), s.stageTimer());
    }

    public static void draw(Canvas c, MonitorKind kind, Snapshot s, float time, float bootAge, double bsodAge,
                            double countdown) {
        draw(c, kind, s, time, bootAge, bsodAge, countdown, s.purgeAge());
    }

    public static void draw(Canvas c, MonitorKind kind, Snapshot s, float time, float bootAge, double bsodAge,
                            double countdown, double purgeAge) {
        if (ShutdownOverlay.active(s)) {
            ShutdownOverlay.draw(c, W, H, s, time, ShutdownOverlay.ageOf(s),
                    under -> drawScreen(under, kind, s, time, bootAge, bsodAge, countdown, purgeAge));
            return;
        }
        drawScreen(c, kind, s, time, bootAge, bsodAge, countdown, purgeAge);
    }

    private static void drawScreen(Canvas c, MonitorKind kind, Snapshot s, float time, float bootAge, double bsodAge,
                                   double countdown, double purgeAge) {
        if (s.monitorError() >= 0) {
            MonitorError.draw(c, s.monitorError());
            return;
        }
        if (s.monitorState() == Snapshot.MONITORS_PURGE) {
            MonitorPurge.draw(c, s, time, Math.max(0, purgeAge));
            return;
        }
        if (s.monitorState() == Snapshot.MONITORS_BSOD) {
            if (MonitorBsod.frame(kind, bsodAge) == MonitorBsod.Frame.EMERGENCY) {
                MonitorEmergency.draw(c, s, time, 0);
            } else {
                MonitorBsod.draw(c, kind, bsodAge);
            }
            return;
        }
        if (bootAge >= 0) {
            MonitorBoot.draw(c, kind, bootAge, s.monitorState() == Snapshot.MONITORS_EMERGENCY);
            return;
        }
        if (s.monitorState() == Snapshot.MONITORS_OFF) {
            c.layer(0);
            c.rect(0, 0, W, H, OFF);
            return;
        }
        if (s.monitorState() == Snapshot.MONITORS_BLANK) {
            c.layer(0);
            c.rect(0, 0, W, H, BLANK);
            return;
        }
        if (s.monitorState() == Snapshot.MONITORS_EMERGENCY) {
            MonitorEmergency.draw(c, s, time, countdown);
            return;
        }
        Canvas hc = Op.hi(c, Op.MONITOR_SCALE);
        float w = W * Op.MONITOR_SCALE;
        float h = H * Op.MONITOR_SCALE;
        hc.layer(0);
        hc.rect(0, 0, w, h, Op.BG);
        CoreScreens.draw(hc, w, h, CoreScreens.page(kind), s, dev.mirny.zarya.ClientPlant.get(), time);
    }

    static boolean live(Snapshot s) {
        Mode mode = Mode.values()[s.mode()];
        return mode == Mode.RUNNING || mode == Mode.STARTUP;
    }

    static ReactorFan.Laser[] lasers(Snapshot s) {
        boolean firing = s.meltdown() == 0 ? s.lasersFiring() && s.mode() != Mode.OFFLINE.ordinal() : live(s);
        ReactorFan.Laser[] out = new ReactorFan.Laser[8];
        for (int i = 0; i < 8; i++) out[i] = new ReactorFan.Laser(firing && !s.tripped(i), s.tripped(i), true);
        return out;
    }

    static int tempState(double t) {
        return Double.isNaN(t) ? 2 : t >= ReactorTemps.CRITICAL_K ? 2 : t >= ReactorTemps.HIGH_K ? 1 : 0;
    }

    static int pressureState(double p) {
        int col = pressureColor(p);
        return Double.isNaN(p) ? 2 : col == RED ? 2 : col == AMBER ? 1 : 0;
    }

    static int stressState(double v) {
        return Double.isNaN(v) ? 2 : v >= 85 ? 2 : v >= 75 ? 1 : 0;
    }

    static int phaseOp(Phase p) {
        int col = phaseColor(p);
        return col == GREEN ? Op.OK : col == AMBER ? Op.WARN : col == RED ? Op.AL : Op.TX;
    }

    static String num(double v) {
        return Double.isNaN(v) ? "ERR" : Op.n0(v);
    }

    public static String cblState(Snapshot s, int i) {
        if (s.tripped(i)) return "TRIPPED";
        if (s.cblPurging(i)) return "PURGING";
        if (!s.lasersFiring() || s.mode() == Mode.OFFLINE.ordinal()) return "OFF";
        return s.cbl()[i] >= 80 ? "OVERPRESSURE" : "FIRING";
    }

    static void fan(Canvas c, float cx, float cy, float r, int col, boolean turning, float time, int seed) {
        c.disc(cx, cy, r, Op.DIM);
        c.disc(cx, cy, r - 4.4F, Op.FBG);
        float spin = turning ? (time * 240 + seed * 40) % 360 : seed * 40 + 20;
        for (int b = 0; b < 3; b++) sector(c, cx, cy, 4, r - 8, spin + b * 120, spin + b * 120 + 62, col);
        c.disc(cx, cy, 6.4F, Op.DIM);
    }

    private static void sector(Canvas c, float cx, float cy, float r0, float r1, float a0, float a1, int col) {
        int steps = 8;
        for (int i = 0; i < steps; i++) {
            double t0 = Math.toRadians(a0 + (a1 - a0) * i / steps);
            double t1 = Math.toRadians(a0 + (a1 - a0) * (i + 1) / steps);
            float dx0 = (float) Math.sin(t0);
            float dy0 = -(float) Math.cos(t0);
            float dx1 = (float) Math.sin(t1);
            float dy1 = -(float) Math.cos(t1);
            c.quad(cx + dx0 * r0, cy + dy0 * r0, cx + dx0 * r1, cy + dy0 * r1, cx + dx1 * r1, cy + dy1 * r1,
                    cx + dx1 * r0, cy + dy1 * r0, col);
        }
    }

    static int cellColour(int kind) {
        return kind < 0 || kind >= CELL_COLORS.length ? Op.DIM2 : CELL_COLORS[kind];
    }

    static void outputBar(Canvas c, float x, float y, float w, String label, Snapshot s) {
        int colour = OutputBand.colour(s, CYAN, GREEN);
        c.layer(2);
        c.text(label, x, y, 1.3F, WHITE);
        c.textRight(Double.isNaN(OutputBand.fraction(s)) ? "ERR" : OutputBand.value(s), x + w, y, 1.3F, s.meetingDemand() ? GREEN : WHITE);
        gridBar(c, x, y + 17, w, 22, OutputBand.fraction(s), colour);
        demandBand(c, x, y + 17, w, 22, s, colour);
    }

    static void demandBand(Canvas c, float x, float y, float w, float h, Snapshot s, int fillColour) {
        double[] range = OutputBand.range(s);
        if (range == null) return;
        float x0 = x + w * (float) range[0];
        float x1 = x + w * (float) range[1];
        float fillEnd = x + w * (float) OutputBand.fraction(s);
        c.layer(3);
        float split = Math.max(x0, Math.min(x1, fillEnd));
        if (split > x0) c.rect(x0, y, split - x0, h, OutputBand.mix(dim(fillColour, 0.85F), 0xFFFFFFFF, 0.45F));
        if (x1 > split) c.rect(split, y, x1 - split, h, OutputBand.mix(TRACK, OutputBand.BAND_TRACK, 0.42F));
        c.rect(x0 - 0.7F, y - 3, 1.4F, h + 6, OutputBand.BAND_EDGE);
        c.rect(x1 - 0.7F, y - 3, 1.4F, h + 6, OutputBand.BAND_EDGE);
    }

    static String gridState(Snapshot s) {
        return s.powerSource();
    }

    private static final int[] CELL_COLORS = cellColors();

    private static int[] cellColors() {
        dev.mirny.zarya.common.CellType[] types = dev.mirny.zarya.common.CellType.values();
        int[] colors = new int[types.length];
        for (int i = 0; i < types.length; i++) colors[i] = 0xFF000000 | types[i].rgb;
        colors[0] = Op.OK;
        colors[1] = Op.WARN;
        colors[2] = Op.REACTIVE;
        return colors;
    }

    static void gridBar(Canvas c, float x, float y, float w, float h, double fraction, int color) {
        if (Double.isNaN(fraction)) {
            fraction = 1;
            color = RED;
        }
        float f = (float) Math.max(0, Math.min(1, fraction));
        c.layer(2);
        c.rect(x - 2F, y - 2F, w + 4, h + 4, FRAME);
        c.rect(x, y, w, h, TRACK);
        c.rect(x, y, w * f, h, dim(color, 0.85F));
        grid(c, x, y, w, h);
    }

    static void verticalBar(Canvas c, float x, float y, float w, float h, double fraction, int color) {
        if (Double.isNaN(fraction)) {
            fraction = 1;
            color = RED;
        }
        float f = (float) Math.max(0, Math.min(1, fraction));
        c.layer(2);
        c.rect(x - 2F, y - 2F, w + 4, h + 4, FRAME);
        c.rect(x, y, w, h, TRACK);
        c.rect(x, y + h * (1 - f), w, h * f, dim(color, 0.85F));
        grid(c, x, y, w, h);
    }

    private static void grid(Canvas c, float x, float y, float w, float h) {
        c.layer(3);
        int cols = Math.max(2, Math.round(w / 4.5F));
        for (int i = 1; i < cols; i++) c.rect(x + w * i / cols - 0.4F, y, 0.8F, h, GRID_LINE);
        int rows = Math.max(2, Math.round(h / 4.5F));
        for (int i = 1; i < rows; i++) c.rect(x, y + h * i / rows - 0.4F, w, 0.8F, GRID_LINE);
    }

    static int tempColor(double t) {
        return t >= ReactorTemps.CRITICAL_K ? RED : t >= ReactorTemps.HIGH_K ? AMBER : t >= ReactorTemps.LOW_K ? GREEN
                : t >= ReactorTemps.STALL_K ? AMBER : 0xFF5A6A7A;
    }

    static int pressureColor(double p) {
        return p > 7600 ? RED : p > 7000 ? AMBER : GREEN;
    }

    static int stressColor(double s) {
        return s >= 85 ? RED : s >= 75 ? AMBER : GREEN;
    }

    static int integrityColor(double i) {
        return i <= 35 ? RED : i < 80 ? AMBER : GREEN;
    }

    static int phaseColor(Phase p) {
        return switch (p) {
            case STABLE -> GREEN;
            case HIGH_POWER, LOW_POWER, STALL, STARTUP -> AMBER;
            case OVERHEAT, CRITICAL -> RED;
            default -> WHITE;
        };
    }

    static int dim(int argb, float k) {
        int r = Math.min(255, (int) (((argb >> 16) & 0xFF) * k));
        int g = Math.min(255, (int) (((argb >> 8) & 0xFF) * k));
        int b = Math.min(255, (int) ((argb & 0xFF) * k));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    static String fmt(String format, double v) {
        return String.format(Locale.ROOT, format, v);
    }
}
