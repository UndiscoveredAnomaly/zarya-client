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
        switch (kind) {
            case CENTRAL -> central(hc, w, h, s, time);
            case CBL_1_4 -> cbls(hc, w, h, s, time, 0);
            case CBL_5_8 -> cbls(hc, w, h, s, time, 4);
            case COOLING -> cooling(hc, w, h, s, time);
            case AUXILIARY -> auxiliary(hc, w, h, s, time);
        }
        nav(hc, w, h, kind.ordinal());
    }

    private static final String[] PAGES = {"REACTOR", "CBL 1-4", "CBL 5-8", "COOLING", "AUXILIARY"};

    private static void header(Canvas c, float w, String title, Snapshot s, float time) {
        c.rect(0, 0, w, 52, Op.HDR);
        Op.hline(c, 0, w, 52, 1.5F, Op.LINE);
        float px = Op.fit(c, title, 29, 380);
        Op.t(c, title, 16, 26 + px * 0.36F, px, Op.TX);
        Op.codeChip(c, 410, 7, 520, 38, s.alertCode(), true, 24);
        Op.tr(c, ScreenLogic.clock(time), w - 16, 35, 26, Op.TX);
    }

    private static void nav(Canvas c, float w, float h, int active) {
        c.rect(0, h - 52, w, 52, Op.HDR);
        Op.hline(c, 0, w, h - 52, 1.5F, Op.LINE);
        float bw = (w - 28 - 4 * 10) / 5;
        for (int i = 0; i < PAGES.length; i++) {
            float x = 14 + i * (bw + 10);
            boolean on = i == active;
            Op.box(c, x, h - 44, bw, 36, on ? Op.BTN_ON : Op.BTN, on ? Op.LINE : Op.DIM, 1.5F);
            Op.tc(c, PAGES[i], x + bw / 2, h - 18, 21, Op.TX);
        }
    }

    static boolean live(Snapshot s) {
        Mode mode = Mode.values()[s.mode()];
        return mode == Mode.RUNNING || mode == Mode.STARTUP;
    }

    static ReactorFan.Laser[] lasers(Snapshot s, int first, int count) {
        boolean live = live(s);
        ReactorFan.Laser[] out = new ReactorFan.Laser[8];
        for (int i = 0; i < 8; i++) {
            boolean shown = i >= first && i < first + count;
            out[i] = new ReactorFan.Laser(live && !s.tripped(i), s.tripped(i), shown);
        }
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
        return Double.isNaN(v) ? 2 : v >= 75 ? 2 : v > 50 ? 1 : 0;
    }

    static int phaseOp(Phase p) {
        int col = phaseColor(p);
        return col == GREEN ? Op.OK : col == AMBER ? Op.WARN : col == RED ? Op.AL : Op.TX;
    }

    static String num(double v) {
        return Double.isNaN(v) ? "ERR" : Op.n0(v);
    }

    private static void central(Canvas c, float w, float h, Snapshot s, float time) {
        header(c, w, "MAIN REACTOR", s, time);
        Phase phase = Phase.values()[s.phase()];
        float side = 300;
        float left = 14;
        float right = w - 14 - side;
        float cx = w / 2;
        float cy = 343;
        float u = 172;
        Op.dashed(c, left + side, cx - 42, cy, 2, Op.LINE);
        Op.dashed(c, cx + 42, right, cy, 2, Op.LINE);
        ReactorFan.draw(c, cx, cy, u, lasers(s, 0, 8), live(s), ReactorFan.Labels.FULL);

        gauge(c, left, 62, side, new Op.F("FUEL  LI-201", Op.pct(s.fuel()), "%", s.fuel() < 20 ? 1 : 0));
        gauge(c, right, 62, side, new Op.F("NET OUTPUT  JI-202", num(s.powerMw()), "MW", 0));
        gauge(c, left, 282, side, Op.F.temp("CORE TEMPERATURE  TI-101", s.temp(), tempState(s.temp())));
        gauge(c, right, 282, side, new Op.F("CHAMBER PRESSURE  PI-102", num(s.pressure()), "KPA", pressureState(s.pressure())));
        Op.row(c, left, 418, side, "REACTOR STATE", phase.display, phaseOp(phase), 28);
        double rate = TempRate.rate(s.temp(), time);
        float deltaRoom = side - Op.width(c, "DELTA", 28 * 0.9F) - 14;
        Op.row(c, left, 452, side, "DELTA", Op.rate(c, rate, 28, deltaRoom).label(),
                rate >= ReactorTemps.RATE_WARN_K ? Op.WARN : rate <= -ReactorTemps.RATE_WARN_K ? Op.OK : Op.FV, 28);
        gauge(c, left, 466, side, new Op.F("MRSA STRESS  SI-103", s.stressErr() ? "ERR" : Op.pct(s.stress()), s.stressErr() ? "" : "%",
                s.stressErr() ? 2 : stressState(s.stress())));
        if (s.auxiliaryShielding()) {
            gauge(c, left, 590, side, new Op.F("MRSA INTEGRITY  ZI-104", AUXILIARY, "", 0, Op.AUX_YELLOW));
        } else {
            int ic = integrityColor(s.integrity());
            gauge(c, left, 590, side, new Op.F("MRSA INTEGRITY  ZI-104", Op.pct(s.integrity()), "%", ic == RED ? 2 : ic == AMBER ? 1 : 0));
        }
        gauge(c, right, 590, side, new Op.F("OVERCLOCK  SC-203", Op.pct(s.overclock()), "%", 0));
    }

    private static void gauge(Canvas c, float x, float y, float w, Op.F value) {
        Op.tile(c, x, y, w, 102, value, 28, 46);
    }

    public static String cblState(Snapshot s, int i) {
        Mode mode = Mode.values()[s.mode()];
        if (s.tripped(i)) return "TRIPPED";
        if (mode == Mode.OFFLINE) return "OFFLINE";
        if (mode == Mode.STALLING) return "SHUTDOWN";
        if (s.cbl()[i] >= 80) return "OVERPRESSURE";
        return mode == Mode.STARTUP ? "CHARGING" : "ACTIVE";
    }

    private static int cblStateColor(String state) {
        return switch (state) {
            case "TRIPPED" -> Op.AL;
            case "OFFLINE" -> Op.DIM;
            case "SHUTDOWN", "OVERPRESSURE" -> Op.WARN;
            default -> Op.OK;
        };
    }

    private static void cbls(Canvas c, float w, float h, Snapshot s, float time, int first) {
        header(c, w, "COMBUSTION LASERS " + (first + 1) + "-" + (first + 4), s, time);
        ReactorFan.draw(c, w / 2, 184, 82, lasers(s, first, 4), live(s), ReactorFan.Labels.NAMES);
        float fw = (w - 28 - 3 * 10) / 4;
        boolean live = live(s);
        String[] levels = {"0", "1", "2", "3", "4"};
        for (int k = 0; k < 4; k++) {
            int i = first + k;
            float x = 14 + k * (fw + 10);
            float y = 324;
            float ix = x + 12;
            float iw = fw - 24;
            String state = cblState(s, i);
            Op.fpl(c, x, y, fw, 370, "CBL-" + (i + 1) + "  " + ReactorFan.CODES[i], state, cblStateColor(state));
            double level = s.cblLevel()[i];
            Op.t(c, "POWER LEVEL", ix, y + 68, 25, Op.TX);
            Op.segs(c, ix, y + 76, iw + 4, levels, dev.mirny.zarya.panel.PanelDefs.level(level, 5), 32);
            double output = s.tripped(i) || !live ? 0 : ReactorConstants.laserPercent(level);
            float half = (iw - 10) / 2;
            Op.tile(c, ix, y + 120, half, 82, new Op.F("POWER", Op.pct(ReactorConstants.laserPercent(level)), "%", 0),
                    "XC-" + (120 + i + 1), 23, 32, 14);
            Op.tile(c, ix + half + 10, y + 120, half, 82, new Op.F("OUTPUT", Op.pct(output), "%", 0, output > 0 ? Op.FV : Op.DIM2),
                    "JI-" + (130 + i + 1), 23, 32, 14);
            double pr = s.cbl()[i];
            int pc = s.tripped(i) || pr >= 80 ? Op.AL : pr >= 60 ? Op.WARN : Op.OK;
            String pressure = Op.pct(pr) + " %";
            float valueWidth = Op.tr(c, pressure, ix + iw, y + 236, 31, pc == Op.OK ? Op.FV : pc);
            Op.t(c, "CBL PRESSURE", ix, y + 234, Op.fit(c, "CBL PRESSURE", 25, iw - valueWidth - 12), Op.TX);
            Op.lbar(c, ix, y + 246, iw, 18, pr / 100, pc, 0.8, 30);
            Op.t(c, "PI-" + (110 + i + 1), ix, y + 284, 14, Op.DIM2);
            Op.tr(c, "HIGH 80 %", ix + iw, y + 284, 16, Op.WARN);
            cellLine(c, s, 2 * i, ix, y + 322, iw);
            cellLine(c, s, 2 * i + 1, ix, y + 354, iw);
        }
    }

    private static void cellLine(Canvas c, Snapshot s, int port, float x, float base, float w) {
        int kind = s.portCell(port);
        boolean open = s.portOpen(port);
        boolean empty = kind < 0 || kind >= CellType.values().length;
        String value = open ? "UNLOCKED" : empty ? "EMPTY"
                : CellType.values()[kind].display.toUpperCase(Locale.ROOT) + " " + s.portFuel(port) + "%";
        int col = open ? CELL_UNLOCKED : kind < 0 || kind >= CELL_COLORS.length ? Op.DIM2 : CELL_COLORS[kind];
        Op.row(c, x, base, w, port % 2 == 0 ? "CELL A" : "CELL B", value, col, 23);
    }

    private static void cooling(Canvas c, float w, float h, Snapshot s, float time) {
        header(c, w, "REACTOR THERMALS", s, time);
        boolean empty = s.reservoir() <= 0.5;
        Op.blk(c, 14, 62, 772, 340, "COOLANT PUMPS", 24);
        float pw = (756 - 12) / 3F;
        String[] flowSet = {"MIN", "25", "50", "75", "MAX"};
        for (int i = 0; i < 3; i++) {
            float x = 22 + i * (pw + 6);
            float ix = x + 10;
            float iw = pw - 20;
            boolean broken = s.pumpBroken(i);
            boolean on = s.pumpOn(i) && !broken;
            double flow = on && !empty ? s.pumpLevel()[i] : 0;
            String badge = empty ? "EMPTY" : broken ? "FAULT" : on ? "RUN" : "STOP";
            int bc = empty ? Op.WARN : broken ? Op.AL : on ? Op.OK : Op.DIM;
            Op.fpl(c, x, 104, pw, 292, "PUMP C" + (i + 1), badge, bc);
            Op.t(c, "FLOW SETTING", ix, 170, 23, Op.TX);
            Op.segs(c, ix, 178, iw + 4, flowSet, dev.mirny.zarya.panel.PanelDefs.level(s.pumpLevel()[i], 5), 36);
            Op.tile(c, ix, 224, iw, 100, new Op.F("FLOW", Op.pct(flow), "%", 0, on || empty ? 0 : Op.DIM2), null, 28, 54, 0);
            Op.lbar(c, ix, 334, iw, 24, flow / 100, Op.WATER, -1, 20);
            Op.t(c, "0", ix, 373, 16, Op.DIM2);
            Op.tr(c, "100 %", ix + iw, 373, 16, Op.DIM2);
            Op.t(c, "FI-30" + (i + 1), ix, 390, 15, Op.DIM2);
        }
        Op.blk(c, 796, 62, 438, 340, "EXHAUST FANS", 26);
        for (int i = 0; i < 6; i++) {
            float x = 808 + (i % 2) * 207;
            float y = 116 + (i / 2) * 94;
            FanState state = s.fan(i);
            int col = state == FanState.ON ? Op.OK : state == FanState.OFF ? Op.DIM : Op.WARN;
            Op.box(c, x, y, 199, 86, Op.PAN2, Op.DIM, 1.5F);
            fan(c, x + 43, y + 43, 33, col, state != FanState.OFF, time, i);
            Op.t(c, "FAN " + (i + 1), x + 88, y + 38, 29, Op.TX);
            Op.t(c, state.display, x + 88, y + 72, Op.fit(c, state.display, 30, 104), col == Op.DIM ? Op.DIM2 : col);
        }
        double res = s.reservoir();
        int rs = res < ReactorConstants.RESERVOIR_LOW ? 2 : res < 50 ? 1 : 0;
        float low = (float) (ReactorConstants.RESERVOIR_LOW / 100);
        flowPanel(c, 14, 772, "COOLANT RESERVOIR", new Op.F("LEVEL", Op.pct(res), "%", rs), "LI-302", res / 100,
                rs == 2 ? Op.AL : Op.WATER, low, 60, "EMPTY", "FULL", "LOW " + Op.n0(ReactorConstants.RESERVOIR_LOW));
        double net = empty ? 0 : s.coolant();
        flowPanel(c, 796, 438, "NET COOLANT FLOW", new Op.F("FLOW", Op.pct(net), "%", net < 25 ? 1 : 0), "FI-300", net / 100,
                Op.WATER, 0.25F, 34, "0", "100 %", "LOW 25");
    }

    private static void flowPanel(Canvas c, float x, float w, String title, Op.F value, String tag, double fraction, int colour,
                                  float low, int cells, String from, String to, String lowText) {
        Op.blk(c, x, 412, w, 282, title, 26);
        float ix = x + 14;
        float iw = w - 28;
        Op.tile(c, ix, 462, iw, 110, value, null, 28, 62, 0);
        Op.lbar(c, ix, 586, iw, 58, fraction, colour, low, cells);
        Op.t(c, from, ix, 663, 17, Op.DIM2);
        Op.tc(c, lowText, ix + iw * low, 663, 19, Op.WARN);
        Op.tr(c, to, ix + iw, 663, 17, Op.DIM2);
        Op.t(c, tag, ix, 687, 16, Op.DIM2);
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

    private static void auxiliary(Canvas c, float w, float h, Snapshot s, float time) {
        header(c, w, "AUXILIARY SYSTEMS", s, time);
        Phase phase = Phase.values()[s.phase()];
        Op.blk(c, 14, 60, 608, 636, "FACILITY POWER", 22);
        int pc = DressingScreens.powerColor(s);
        Op.tile(c, 22, 101, 592, 98, new Op.F("GRID SOURCE", gridState(s), "", 0, pc == RED ? Op.AL : pc == AMBER ? Op.WARN : Op.OK),
                "XI-201", 28, 46, 0);
        for (int i = 0; i < 2; i++) {
            float x = 22 + i * 299;
            double f = s.genFuelLevel(i);
            boolean run = s.genRunning(i);
            Op.fpl(c, x, 205, 293, 240, "GENERATOR " + (char) ('A' + i), run ? "RUNNING" : "STANDBY", run ? Op.OK : Op.DIM);
            Op.tile(c, x + 10, 255, 273, 112, new Op.F("FUEL", Op.pct(f * 100), "%", f < 0.2 ? 1 : 0), null, 27, 56, 0);
            Op.lbar(c, x + 10, 375, 273, 26, f, Op.WATER, 0.2, 22);
            Op.t(c, "EMPTY", x + 10, 419, 16, Op.DIM2);
            Op.tr(c, "FULL", x + 283, 419, 16, Op.DIM2);
            Op.t(c, "LI-20" + (5 + i), x + 10, 438, 15, Op.DIM2);
        }
        for (int i = 0; i < 2; i++) {
            float x = 22 + i * 299;
            int bc = s.massRebooting(i) ? Op.AL : s.massOn(i) ? Op.OK : Op.DIM;
            Op.fpl(c, x, 449, 293, 240, "M.A.S.S. RAIL " + (i + 1), massState(s, i), bc);
            double stress = s.massStress()[i];
            boolean err = s.massErr(i);
            boolean carrying = s.massCarrying(i);
            int st = err ? 2 : stress >= ReactorConstants.MASS_WARN ? 2 : stress >= 60 ? 1 : 0;
            Op.tile(c, x + 10, 499, 273, 112, new Op.F("STRESS", err ? "ERR" : Op.pct(stress), err ? "" : "%", st,
                    carrying || err ? 0 : Op.DIM2), null, 27, 56, 0);
            Op.lbar(c, x + 10, 619, 273, 26, err ? 1 : stress / 100, st == 0 ? Op.WATER : Op.state(st),
                    ReactorConstants.MASS_WARN / 100, 22);
            Op.t(c, "0", x + 10, 663, 16, Op.DIM2);
            Op.tr(c, "HIGH " + Op.n0(ReactorConstants.MASS_WARN) + " %", x + 283, 663, 16, Op.WARN);
            Op.t(c, "SI-" + (105 + i), x + 10, 682, 15, Op.DIM2);
        }

        float rx = 637;
        float rw = 588;
        Op.blk(c, 628, 60, 606, 636, "REACTOR SYSTEMS", 22);
        boolean cooling = s.purgeCooldown() > 0;
        Op.tile(c, rx, 101, rw, 98, new Op.F("ATMOSPHERIC PURGE", cooling ? fmt("%.0f S", Math.ceil(s.purgeCooldown())) : "READY",
                "", 0, cooling ? Op.WARN : Op.OK), "XI-211", 28, 46, 0);
        Op.tile(c, rx, 205, 289, 112, new Op.F("REACTOR STATE", phase.display, "", 0, phaseOp(phase)), "XI-210", 27, 48, 0);
        Op.tile(c, rx + 299, 205, 289, 112, new Op.F("NET OUTPUT", num(s.powerMw()), "MW", 0), "JI-202", 27, 48, 0);
        Op.tile(c, rx, 324, rw, 100, new Op.F("FUEL", Op.pct(s.fuel()), "%", s.fuel() < 20 ? 1 : 0), null, 28, 52, 0);
        fuelCells(c, rx, 432, rw, 28, s);
        Op.t(c, "LI-201", rx, 479, 15, Op.DIM2);
        boolean demand = s.demandMw() > 0;
        String out = demand ? num(s.powerMw()) + " / " + Op.n0(s.demandMw()) : num(s.powerMw());
        Op.tile(c, rx, 490, rw, 140, new Op.F(demand ? "REACTOR OUTPUT / DEMAND MINIMUM" : "REACTOR OUTPUT", out, "MW",
                demand && !s.meetingDemand() ? 1 : 0, demand && s.meetingDemand() ? Op.OK : 0), null, 28, 68, 0);
        double[] band = OutputBand.range(s);
        Op.lbar(c, rx, 640, rw, 28, OutputBand.fraction(s), s.meetingDemand() ? Op.OK : Op.WARN, band == null ? -1 : band[0], 48);
        Op.t(c, "JI-202", rx, 687, 15, Op.DIM2);
    }

    private static void fuelCells(Canvas c, float x, float y, float w, float h, Snapshot s) {
        int[] count = new int[CELL_COLORS.length];
        int loaded = 0;
        for (int p = 0; p < ReactorConstants.FUEL_PORTS; p++) {
            int kind = s.portCell(p);
            if (kind >= 0 && kind < count.length) {
                count[kind]++;
                loaded++;
            }
        }
        double f = Double.isNaN(s.fuel()) ? 0 : Math.max(0, Math.min(1, s.fuel() / 100));
        int n = 48;
        float cw = w / n;
        for (int i = 0; i < n; i++) {
            double p = (i + 0.5) / n;
            if (p <= f) {
                int col = Op.OK;
                if (loaded > 0) {
                    double q = p / f * loaded;
                    int seen = 0;
                    for (int k = 0; k < count.length; k++) {
                        seen += count[k];
                        if (count[k] > 0 && q < seen) {
                            col = CELL_COLORS[k];
                            break;
                        }
                    }
                }
                c.rect(x + i * cw + 1, y, cw - 2.5F, h, col);
            } else {
                Op.box(c, x + i * cw + 1, y, cw - 2.5F, h, Op.PAN2, Op.DIM, 1);
            }
        }
        c.rect(x + 0.2F * w - 1.25F, y - 4, 2.5F, h + 8, Op.WARN);
        java.util.List<Integer> shown = new java.util.ArrayList<>();
        float total = 0;
        for (int k = 0; k < count.length; k++) {
            if (count[k] == 0 && !(loaded == 0 && k < 3)) continue;
            float entry = 21 + Op.width(c, CellType.values()[k].display.toUpperCase(Locale.ROOT), 20) + (shown.isEmpty() ? 0 : 16);
            if (total + entry > w - 90) break;
            total += entry;
            shown.add(k);
        }
        float lx = x + w - total;
        for (int k : shown) {
            c.rect(lx, y + h + 5, 15, 15, CELL_COLORS[k]);
            lx += 21 + Op.t(c, CellType.values()[k].display.toUpperCase(Locale.ROOT), lx + 21, y + h + 19, 20, Op.TX) + 16;
        }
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

    private static final int[] CELL_COLORS = cellColors();
    private static final int CELL_UNLOCKED = 0xFFA0102A;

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
