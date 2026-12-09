package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.block.MonitorKind;
import dev.mirny.zarya.common.FanState;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.ReactorConstants;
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

    private static final int MARGIN = 16;
    private static final int FOOTER_HEIGHT = 22;
    private static final int TOP = 58;

    private static final float[] ROUND = {0.72F, 0.86F, 0.97F, 1F, 0.92F, 0.80F, 0.66F};

    private static final double[][] CBL_PROFILE = {
            {0.030, 0.50}, {0.060, 0.50}, {0.060, 0.46}, {0.380, 0.46}, {0.380, 0.62}, {0.405, 0.62},
            {0.405, 0.50}, {0.700, 0.50}, {0.700, 0.66}, {0.725, 0.66}, {0.725, 0.52}, {0.765, 0.52},
            {0.765, 0.66}, {0.790, 0.66}, {0.790, 0.54}, {0.870, 0.58}, {0.910, 0.70}, {0.950, 0.86}, {0.985, 0.97},
            {1.000, 1.00}};

    private static final double[][] PUMP_PROFILE = {
            {0.000, 0.00}, {0.006, 0.20}, {0.016, 0.34}, {0.034, 0.44}, {0.060, 0.49}, {0.120, 0.50},
            {0.300, 0.52}, {0.520, 0.56}, {0.700, 0.60}, {0.800, 0.65}, {0.880, 0.76}, {0.940, 0.90}, {0.980, 0.98},
            {1.000, 1.00}};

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
        if (dev.mirny.zarya.client.ShiftHud.quotaMet() && s.powerOn()) {
            QuotaScreen.draw(c, W, H, time, dev.mirny.zarya.client.ShiftHud.number());
            return;
        }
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
        c.layer(0);
        c.rect(0, 0, W, H, BG);
        switch (kind) {
            case CENTRAL -> central(c, s, time);
            case CBL_1_4 -> cbls(c, s, 0);
            case CBL_5_8 -> cbls(c, s, 4);
            case COOLING -> cooling(c, s, time);
            case AUXILIARY -> auxiliary(c, s);
        }
        footer(c, s);
    }

    private static void central(Canvas c, Snapshot s, float time) {
        title(c, "MAIN REACTOR MONITORING");
        Phase phase = Phase.values()[s.phase()];
        Mode mode = Mode.values()[s.mode()];

        String[] labels = {"CORE TEMPERATURE -", "CHAMBER PRESSURE -", "MRSA STRESS -", "MRSA INTEGRITY -", "FUEL -",
                "NET OUTPUT -", "OVERCLOCK -", "CBL POWER -", "REACTOR STATE -"};
        String[] values = {
                Snapshot.kelvin(s.temp()), fmt("%,.0f KPA", s.pressure()), s.stressErr() ? "ERR" : fmt("%.0f %%", s.stress()),
                s.auxiliaryShielding() ? AUXILIARY : fmt("%.0f %%", s.integrity()), fmt("%.0f %%", s.fuel()), fmt("%.0f MW", s.powerMw()),
                fmt("%.0f %%", s.overclock()), fmt("%.0f %%", ReactorConstants.laserPercent(s.cblPower())), phase.display};
        int[] colors = {tempColor(s.temp()), pressureColor(s.pressure()), stressColor(s.stress()),
                s.auxiliaryShielding() ? YELLOW : integrityColor(s.integrity()), s.fuel() < 20 ? AMBER : WHITE, CYAN, WHITE, WHITE,
                phaseColor(phase)};

        c.layer(1);
        for (int i = 0; i < labels.length; i++) {
            float y = TOP + 4 + i * 31;
            c.text(labels[i], MARGIN, y, 1.35F, WHITE);
            c.textRight(values[i], 250, y, 1.35F, colors[i]);
        }

        float cx = 356;
        float cy = TOP + 50;
        double heat = Math.min(1, s.temp() / 12000);
        float pulse = (float) (0.5 + 0.5 * Math.sin(time * (2 + 6 * heat)));
        c.layer(1);
        c.disc(cx, cy, 46, 0xFF2A3D4E);
        c.disc(cx, cy, 43, BG);
        c.disc(cx, cy, 40, 0xFF1B2B39);
        c.disc(cx, cy, 38, BG);
        c.layer(2);
        float coreR = 17 + (float) (12 * heat) + 2.5F * pulse * (float) heat;
        c.disc(cx, cy, coreR + 4, dim(tempColor(s.temp()), 0.25F));
        c.layer(3);
        c.disc(cx, cy, coreR, mode == Mode.OFFLINE ? 0xFF2A3743 : tempColor(s.temp()));
        c.text("CORONA", 270, TOP + 6, 1F, WHITE);
        c.rect(270, TOP + 17, 70, 1.2F, AMBER);
        c.text("CORE", 408, TOP + 48, 1F, WHITE);
        c.rect(402, TOP + 59, 40, 1.2F, AMBER);

        float bx = 266;
        float bw = 180;
        bar(c, bx, 178, bw, "TEMPERATURE", Snapshot.kelvin(s.temp()), s.temp() / 12000, tempColor(s.temp()),
                3000 / 12000.0, 4500 / 12000.0, 6500 / 12000.0, 8000 / 12000.0, 9500 / 12000.0);
        bar(c, bx, 236, bw, "PRESSURE", fmt("%,.0f KPA", s.pressure()), s.pressure() / 16000,
                pressureColor(s.pressure()), ReactorConstants.STALL_PRESSURE / 16000, 10000 / 16000.0);
        if (s.auxiliaryShielding()) {
            auxiliaryBar(c, bx, 294, bw, "MRSA INTEGRITY");
        } else {
            bar(c, bx, 294, bw, "MRSA INTEGRITY", fmt("%.0f %%", s.integrity()), s.integrity() / 100,
                    integrityColor(s.integrity()), 0.2, 0.6);
        }

        float dx = 530;
        float dy = TOP + 160;
        c.layer(1);
        c.text("REACTOR DIAGRAM", 468, TOP + 2, 1F, WHITE);
        c.layer(1);
        c.disc(dx, dy, 32, 0xFF3B4650);
        c.disc(dx, dy, 29, 0xFF121B24);
        c.disc(dx, dy, 24, dim(tempColor(s.temp()), 0.55F));
        c.disc(dx, dy, 19, 0xFF0D151D);
        c.disc(dx, dy, 7, mode == Mode.OFFLINE ? 0xFF2A3743 : tempColor(s.temp()));
        for (int i = 0; i < 8; i++) {
            float angle = i * 45;
            Axis a = new Axis(dx, dy, angle, 30);
            cblSilhouette(c, a, 30, 6.5F, s.tripped(i) ? RED : GREY_METAL);
            c.textCentered(String.valueOf(i + 1), a.x(0, 41), a.y(0, 41) - 4, 1F, WHITE);
        }
    }

    private static void cbls(Canvas c, Snapshot s, int first) {
        title(c, "COMBUSTION LASER MONITORING");
        Mode mode = Mode.values()[s.mode()];
        boolean live = mode == Mode.RUNNING || mode == Mode.STARTUP;

        for (int k = 0; k < 4; k++) {
            int i = first + k;
            float x = MARGIN + (k % 2) * 304;
            float y = TOP + (k / 2) * 146;
            boolean tripped = s.tripped(i);
            double pressure = s.cbl()[i];
            double level = s.cblLevel()[i];

            heading(c, "CBL " + (i + 1), x, x + 288, y, 2.25F);
            cblSilhouette(c, new Axis(x + 36, y + 34, 180, 0), 100, 18, tripped ? RED : GREY_METAL);

            String state;
            int stateColor;
            if (tripped) {
                state = "TRIPPED";
                stateColor = RED;
            } else if (mode == Mode.OFFLINE) {
                state = "OFFLINE";
                stateColor = GREY;
            } else if (mode == Mode.STALLING) {
                state = "SHUTDOWN";
                stateColor = AMBER;
            } else if (pressure >= 80) {
                state = "OVERPRESSURE";
                stateColor = AMBER;
            } else {
                state = mode == Mode.STARTUP ? "CHARGING" : "ACTIVE";
                stateColor = GREEN;
            }
            double output = tripped || !live ? 0 : ReactorConstants.laserPercent(level);
            int pressureColor = tripped || pressure >= 80 ? RED : pressure >= 60 ? AMBER : GREEN;

            float sx = x + 76;
            float sr = x + 288;
            row(c, sx, sr, y + 36, "POWER LEVEL -", fmt("%.0f %%", ReactorConstants.laserPercent(level)), WHITE, 1.35F);
            row(c, sx, sr, y + 58, "NET OUTPUT -", fmt("%.0f %%", output), output > 0 ? CYAN : GREY, 1.35F);
            row(c, sx, sr, y + 80, "STATE -", state, stateColor, 1.35F);
            c.layer(2);
            c.text("CBL PRESSURE", sx, y + 106, 1.3F, WHITE);
            c.textRight(fmt("%.0f %%", pressure), sr, y + 106, 1.3F, pressureColor);
            gridBar(c, sx, y + 120, sr - sx, 14, pressure / 100, pressureColor);
            hex(c, sx + (sr - sx) * 0.8F, y + 127, 6, AMBER);
        }
    }

    private static void cooling(Canvas c, Snapshot s, float time) {
        title(c, "REACTOR THERMALS MONITORING");
        boolean empty = s.reservoir() <= 0.5;
        for (int i = 0; i < 3; i++) {
            float x = MARGIN + i * 120;
            boolean broken = s.pumpBroken(i);

            boolean on = s.pumpOn(i) && !broken;
            double flow = on && !empty ? s.pumpLevel()[i] : 0;

            heading(c, "PUMP C" + (i + 1), x, x + 112, TOP, 2F);
            pumpSilhouette(c, new Axis(x + 32, TOP + 36, 180, 0), 200, 30,
                    empty ? YELLOW : broken ? RED : on ? GREY_METAL : GREY_METAL_OFF);

            c.layer(2);
            c.textCentered("FLOW", x + 86, TOP + 38, 1F, WHITE);
            verticalBar(c, x + 72, TOP + 52, 28, 184, flow / 100, empty ? YELLOW : flow < 25 ? AMBER : CYAN);
            c.layer(2);
            row(c, x, x + 112, TOP + 250, "FLOW -", fmt("%.0f %%", flow), empty || on ? WHITE : GREY, 1.25F);
            row(c, x, x + 112, TOP + 272, "STATUS -", empty ? "EMPTY" : broken ? "FAULT" : on ? "ON" : "OFF",
                    empty ? YELLOW : on ? GREEN : RED, 1.25F);
        }

        float fx = 388;
        heading(c, "EXHAUST FANS", fx, W - MARGIN, TOP, 1.75F);
        for (int i = 0; i < 6; i++) {
            float x = fx + (i % 2) * 110;
            float y = TOP + 36 + (i / 2) * 56;
            FanState state = s.fan(i);
            fan(c, x + 15, y + 17, 15, state != FanState.OFF, time, i);
            c.layer(2);
            c.text("FAN " + (i + 1), x + 38, y + 1, 1.4F, WHITE);
            c.rect(x + 38, y + 14, 68, 1.2F, GREY);
            c.text(state.display, x + 38, y + 20, 1F,
                    state == FanState.ON ? GREEN : state == FanState.OFF ? RED : AMBER);
        }

        double net = empty ? 0 : s.coolant();
        bar(c, fx, TOP + 190, W - MARGIN - fx, "NET COOLANT FLOW", fmt("%.0f %%", net), net / 100,
                net < 25 ? AMBER : CYAN);
        double reservoir = s.reservoir();
        bar(c, fx, TOP + 244, W - MARGIN - fx, "COOLANT RESERVOIR", fmt("%.0f %%", reservoir), reservoir / 100,
                reservoir < ReactorConstants.RESERVOIR_LOW ? RED : reservoir < 50 ? AMBER : CYAN);
    }

    private static void auxiliary(Canvas c, Snapshot s) {
        title(c, "AUXILIARY SYSTEMS MONITORING");
        Phase phase = Phase.values()[s.phase()];

        float lx = MARGIN;
        float lr = 296;
        float rx = 328;
        float rr = W - MARGIN;
        heading(c, "FACILITY POWER", lx, lr, TOP, 2F);
        row(c, lx, lr, TOP + 40, "GRID -", gridState(s), DressingScreens.powerColor(s), 1.5F);
        row(c, lx, lr, TOP + 76, "GENERATORS (FUEL) -", String.format(Locale.ROOT, "A %.0f%%  B %.0f%%", s.genFuelLevel(0) * 100, s.genFuelLevel(1) * 100),
                s.gensOn() ? AMBER : GREY, 1.5F);
        row(c, lx, lr, TOP + 112, "M.A.S.S. RAIL 1 -", massState(s, 0), massStateColor(s, 0), 1.5F);
        massBar(c, lx, TOP + 160, lr - lx, s, 0);
        massBar(c, lx, TOP + 220, lr - lx, s, 1);

        heading(c, "REACTOR SYSTEMS", rx, rr, TOP, 2F);
        boolean cooling = s.purgeCooldown() > 0;
        row(c, rx, rr, TOP + 40, "ATMOSPHERIC PURGE -", cooling ? fmt("%.0f S", Math.ceil(s.purgeCooldown())) : "READY",
                cooling ? AMBER : GREEN, 1.5F);
        row(c, rx, rr, TOP + 76, "REACTOR STATE -", phase.display, phaseColor(phase), 1.5F);
        row(c, rx, rr, TOP + 112, "FUEL -", fmt("%.0f %%", s.fuel()), s.fuel() < 20 ? AMBER : WHITE, 1.5F);
        fuelBar(c, rx, TOP + 160, rr - rx, s);
        outputBar(c, rx, TOP + 220, rr - rx, "REACTOR OUTPUT", s);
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

    static String massState(Snapshot s, int i) {
        if (s.massRebooting(i)) return fmt("REBOOT %.0f S", Math.ceil(s.massReboot()[i]));
        return s.massOn(i) ? "ONLINE" : "OFF";
    }

    private static int massStateColor(Snapshot s, int i) {
        return s.massRebooting(i) ? RED : s.massOn(i) ? GREEN : GREY;
    }

    private static void massBar(Canvas c, float x, float y, float w, Snapshot s, int i) {
        double stress = s.massStress()[i];
        boolean live = s.massCarrying(i);
        boolean err = s.massErr(i);
        int color = err ? RED : !live ? GREY : stress >= ReactorConstants.MASS_WARN ? RED : stress >= 60 ? AMBER : GREEN;
        String value = err ? "ERR" : s.massRebooting(i) ? massState(s, i) : fmt("%.0f %%", stress) + (live ? "" : " OFF");
        bar(c, x, y, w, "M.A.S.S. RAIL " + (i + 1) + " STRESS", value, err ? 1 : stress / 100, color, ReactorConstants.MASS_WARN / 100);
    }

    private static void footer(Canvas c, Snapshot s) {
        c.layer(1);
        c.rect(0, H - FOOTER_HEIGHT, W, FOOTER_HEIGHT, FOOTER);
        c.layer(2);
        c.text("ZARYA - CONTROL ROOM MONITOR", 12, H - 17, 1.5F, FOOTER_TEXT);
        for (int i = 0; i < 3; i++) {
            c.rect(W - 62 + i * 18, H - 17, 13, 10, s.powerOn() ? LED_ON : LED_OFF);
        }
    }

    private static void title(Canvas c, String text) {
        c.layer(1);
        c.text(text, MARGIN, 12, 3F, CYAN);
        c.rect(MARGIN, 40, c.textWidth(text, 3F) + 12, 3, CYAN);
    }

    private static void heading(Canvas c, String text, float x0, float x1, float y, float scale) {
        c.layer(2);
        c.textCentered(text, (x0 + x1) / 2, y, scale, WHITE);
        c.rect(x0, y + 8 * scale + 4, x1 - x0, 1.6F, WHITE);
    }

    private static void row(Canvas c, float x0, float x1, float y, String label, String value, int color, float scale) {
        c.layer(2);
        c.text(label, x0, y, scale, WHITE);
        c.textRight(value, x1, y, scale, color);
    }

    private static void bar(Canvas c, float x, float y, float w, String label, String value, double fraction, int color,
                            double... marks) {
        if (Double.isNaN(fraction)) value = "ERR";
        c.layer(2);
        c.text(label, x, y, 1.3F, WHITE);
        c.textRight(value, x + w, y, 1.3F, WHITE);
        gridBar(c, x, y + 17, w, 22, fraction, color);
        c.layer(3);
        for (double mark : marks) c.rect(x + (float) (w * mark) - 0.7F, y + 15, 1.4F, 26, WHITE);
    }

    private static final int[] CELL_COLORS = cellColors();

    private static int[] cellColors() {
        dev.mirny.zarya.common.CellType[] types = dev.mirny.zarya.common.CellType.values();
        int[] colors = new int[types.length];
        for (int i = 0; i < types.length; i++) colors[i] = 0xFF000000 | types[i].rgb;
        colors[0] = GREEN;
        colors[1] = AMBER;
        colors[2] = 0xFFB36BFF;
        return colors;
    }

    private static void fuelBar(Canvas c, float x, float y, float w, Snapshot s) {
        c.layer(2);
        c.text("FUEL", x, y, 1.3F, WHITE);
        c.textRight(Double.isNaN(s.fuel()) ? "ERR" : fmt("%.0f %%", s.fuel()), x + w, y, 1.3F, WHITE);
        float bx = x;
        float by = y + 17;
        float bh = 22;
        float fill = w * (float) Math.max(0, Math.min(1, s.fuel() / 100));

        int[] count = new int[CELL_COLORS.length];
        int loaded = 0;
        for (int p = 0; p < ReactorConstants.FUEL_PORTS; p++) {
            int kind = s.portCell(p);
            if (kind >= 0 && kind < count.length) {
                count[kind]++;
                loaded++;
            }
        }
        c.rect(bx - 2F, by - 2F, w + 4, bh + 4, FRAME);
        c.rect(bx, by, w, bh, TRACK);
        if (loaded == 0) {
            c.rect(bx, by, fill, bh, dim(GREEN, 0.85F));
        } else {
            int seen = 0;
            for (int kind = 0; kind < count.length; kind++) {
                if (count[kind] == 0) continue;
                float from = fill * seen / loaded;
                seen += count[kind];
                float to = fill * seen / loaded;
                c.rect(bx + from, by, to - from, bh, dim(CELL_COLORS[kind], 0.85F));
            }
        }
        grid(c, bx, by, w, bh);
        c.layer(3);
        c.rect(bx + w * 0.2F - 0.7F, y + 15, 1.4F, 26, WHITE);
    }

    private static void auxiliaryBar(Canvas c, float x, float y, float w, String label) {
        c.layer(2);
        c.text(label, x, y, 1.3F, WHITE);
        c.rect(x - 2F, y + 15, w + 4, 26, FRAME);
        c.rect(x, y + 17, w, 22, YELLOW);
        c.layer(3);
        c.textCentered(AUXILIARY, x + w / 2, y + 22, 1.4F, INK);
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

    static void hex(Canvas c, float cx, float cy, float r, int color) {
        c.layer(3);
        for (int i = 0; i < 6; i++) {
            double a0 = Math.toRadians(i * 60);
            double a1 = Math.toRadians(i * 60 + 60);
            c.tri(cx, cy, cx + (float) Math.sin(a0) * r, cy - (float) Math.cos(a0) * r,
                    cx + (float) Math.sin(a1) * r, cy - (float) Math.cos(a1) * r, color);
        }
        c.disc(cx, cy, r * 0.55F, 0xFF1A1208);
        c.disc(cx, cy, r * 0.22F, color);
    }

    private static final class Axis {
        private final float ox;
        private final float oy;
        private final float dx;
        private final float dy;
        private final float px;
        private final float py;

        Axis(float cx, float cy, float angleDegrees, float startDistance) {
            double a = Math.toRadians(angleDegrees);
            dx = (float) Math.sin(a);
            dy = -(float) Math.cos(a);
            px = (float) Math.cos(a);
            py = (float) Math.sin(a);
            ox = cx + dx * startDistance;
            oy = cy + dy * startDistance;
        }

        float x(float u, float v) {
            return ox + dx * v + px * u;
        }

        float y(float u, float v) {
            return oy + dy * v + py * u;
        }

        void quad(Canvas c, float u0, float v0, float u1, float v1, int color) {
            c.quad(x(u0, v0), y(u0, v0), x(u1, v0), y(u1, v0), x(u1, v1), y(u1, v1), x(u0, v1), y(u0, v1), color);
        }
    }

    private static void lathe(Canvas c, Axis axis, float length, float maxHalfWidth, double[][] profile, int color) {
        c.layer(2);
        for (int i = 0; i + 1 < profile.length; i++) {
            float v0 = (float) profile[i][0] * length;
            float v1 = (float) profile[i + 1][0] * length;
            float h0 = (float) profile[i][1] * maxHalfWidth;
            float h1 = (float) profile[i + 1][1] * maxHalfWidth;
            if (v1 - v0 < 0.01F) continue;
            for (int b = 0; b < ROUND.length; b++) {
                float f0 = -1 + 2F * b / ROUND.length;
                float f1 = -1 + 2F * (b + 1) / ROUND.length;
                c.quad(axis.x(h0 * f0, v0), axis.y(h0 * f0, v0), axis.x(h0 * f1, v0), axis.y(h0 * f1, v0),
                        axis.x(h1 * f1, v1), axis.y(h1 * f1, v1), axis.x(h1 * f0, v1), axis.y(h1 * f0, v1),
                        dim(color, ROUND[b]));
            }
        }
    }

    private static void cblSilhouette(Canvas c, Axis axis, float length, float baseHalfWidth, int color) {
        lathe(c, axis, length, baseHalfWidth, CBL_PROFILE, color);
        float tip = (float) CBL_PROFILE[0][1] * baseHalfWidth;
        float toothDepth = (float) CBL_PROFILE[0][0] * length;
        int teeth = 3;
        float step = 2 * tip / (2 * teeth - 1);
        c.layer(2);
        for (int t = 0; t < teeth; t++) {
            float u0 = -tip + t * 2 * step;
            axis.quad(c, u0, 0, u0 + step, toothDepth + 0.2F, dim(color, ROUND[Math.min(ROUND.length - 1, t * 3)]));
        }
    }

    private static void pumpSilhouette(Canvas c, Axis axis, float length, float baseHalfWidth, int color) {
        lathe(c, axis, length, baseHalfWidth, PUMP_PROFILE, color);
    }

    private static void fan(Canvas c, float cx, float cy, float r, boolean on, float time, int seed) {
        c.layer(1);
        c.disc(cx, cy, r, on ? 0xFF3C5463 : 0xFF2A3540);
        c.disc(cx, cy, r - 2.2F, 0xFF121C26);
        float spin = on ? time * 240 + seed * 40 : 20;
        c.layer(2);
        for (int b = 0; b < 3; b++) {
            c.arc(cx, cy, 2, r - 4F, spin + b * 120, spin + b * 120 + 62, on ? 0xFFB5C3CE : 0xFF74818C);
        }
        c.layer(3);
        c.disc(cx, cy, 3.2F, on ? 0xFF3C5463 : 0xFF2A3540);
    }

    static int tempColor(double t) {
        return t >= 9500 ? RED : t >= 8000 ? AMBER : t >= 4500 ? GREEN : t >= 3000 ? AMBER : 0xFF5A6A7A;
    }

    static int pressureColor(double p) {
        return p < ReactorConstants.STALL_PRESSURE || p > 10000 ? RED : p > 7000 ? AMBER : GREEN;
    }

    static int stressColor(double s) {
        return s >= 75 ? RED : s > 50 ? AMBER : GREEN;
    }

    static int integrityColor(double i) {
        return i <= 40 ? RED : i < 100 ? AMBER : GREEN;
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
