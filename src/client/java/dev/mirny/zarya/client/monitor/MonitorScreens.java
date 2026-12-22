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
        c.rect(0, 0, w, 46, Op.HDR);
        Op.hline(c, 0, w, 46, 1.5F, Op.LINE);
        Op.t(c, title, 20, 32, Op.fit(c, title, 24, 310), Op.TX);
        Op.codeChip(c, 340, 6, 560, 34, s.alertCode(), true, 20);
        Op.tr(c, ScreenLogic.clock(time), w - 20, 31, 18, Op.DIM2);
    }

    private static void nav(Canvas c, float w, float h, int active) {
        c.rect(0, h - 52, w, 52, Op.HDR);
        Op.hline(c, 0, w, h - 52, 1.5F, Op.LINE);
        float bw = (w - 28 - 4 * 10) / 5;
        for (int i = 0; i < PAGES.length; i++) {
            float x = 14 + i * (bw + 10);
            boolean on = i == active;
            Op.box(c, x, h - 44, bw, 36, on ? Op.BTN_ON : Op.BTN, on ? Op.LINE : Op.DIM, 1.5F);
            Op.tc(c, PAGES[i], x + bw / 2, h - 20, 16, Op.TX);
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
        float cx = 595;
        float cy = 372;
        float u = 170;
        Op.dashed(c, 250, cx - 0.2F * u - 10, cy, 2, Op.LINE);
        Op.dashed(c, cx + 0.2F * u + 10, 930, cy, 2, Op.LINE);
        ReactorFan.draw(c, cx, cy, u, lasers(s, 0, 8), live(s), true);

        Op.fieldTemp(c, 40, cy - 15, 210, "CORE TEMPERATURE  TI-101", s.temp(), tempState(s.temp()));
        Op.t(c, "REACTOR STATE", 40, cy + 50, 12, Op.DIM2);
        Op.tr(c, phase.display, 250, cy + 52, Op.fit(c, phase.display, 20, 110), phaseOp(phase));
        Op.hline(c, 40, 250, cy + 60, 1, Op.DIM);
        double rate = TempRate.rate(s.temp(), time);
        Op.t(c, "DELTA", 40, cy + 88, 12, Op.DIM2);
        float deltaW = 250 - (40 + Op.width(c, "DELTA", 12) + 8);
        Op.tr(c, Op.rate(c, rate, 20, deltaW).label(), 250, cy + 90, 20,
                rate >= ReactorTemps.RATE_WARN_K ? Op.WARN : rate <= -ReactorTemps.RATE_WARN_K ? Op.OK : Op.FV);
        Op.field(c, 930, cy - 15, 278, "CHAMBER PRESSURE  PI-102", num(s.pressure()), "KPA", pressureState(s.pressure()));

        Op.blk24(c, 40, 92, 220, 94, "FUEL");
        Op.field(c, 56, 136, 188, "FUEL  LI-201", Op.pct(s.fuel()), "%", s.fuel() < 20 ? 1 : 0);
        Op.blk24(c, 968, 92, 240, 94, "POWER OUTPUT");
        Op.field(c, 984, 136, 208, "NET OUTPUT  JI-202", num(s.powerMw()), "MW", 0);

        Op.blk24(c, 40, 520, 220, 150, "MRSA ARRAY");
        Op.field(c, 56, 572, 188, "STRESS  SI-103", s.stressErr() ? "ERR" : Op.pct(s.stress()), "%",
                s.stressErr() ? 2 : stressState(s.stress()));
        if (s.auxiliaryShielding()) {
            Op.field(c, 56, 628, 188, "INTEGRITY  ZI-104", AUXILIARY, "", 0, Op.AUX_YELLOW);
        } else {
            int ic = integrityColor(s.integrity());
            Op.field(c, 56, 628, 188, "INTEGRITY  ZI-104", Op.pct(s.integrity()), "%", ic == RED ? 2 : ic == AMBER ? 1 : 0);
        }
        Op.blk24(c, 968, 576, 240, 94, "OVERCLOCK");
        Op.field(c, 984, 620, 208, "SETTING  SC-203", Op.pct(s.overclock()), "%", 0);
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
        ReactorFan.draw(c, 624, 206, 98, lasers(s, first, 4), live(s), true);
        float fw = (w - 28 - 3 * 12) / 4;
        boolean live = live(s);
        String[] levels = {"0", "1", "2", "3", "4"};
        for (int k = 0; k < 4; k++) {
            int i = first + k;
            float x = 14 + k * (fw + 12);
            float y = 384;
            String state = cblState(s, i);
            int stateCol = cblStateColor(state);
            Op.fpl(c, x, y, fw, 300, "CBL-" + (i + 1) + "  " + ReactorFan.CODES[i], state, stateCol);
            double level = s.cblLevel()[i];
            Op.t(c, "POWER LEVEL", x + 12, y + 58, 12, Op.DIM2);
            Op.segs(c, x + 12, y + 66, fw - 24, levels, dev.mirny.zarya.panel.PanelDefs.level(level, 5), 22);
            double output = s.tripped(i) || !live ? 0 : ReactorConstants.laserPercent(level);
            float half = (fw - 36) / 2;
            Op.field(c, x + 12, y + 118, half, "POWER  XC-" + (120 + i + 1), Op.pct(ReactorConstants.laserPercent(level)), "%", 0);
            Op.field(c, x + 24 + half, y + 118, half, "OUTPUT  JI-" + (130 + i + 1), Op.pct(output), "%", 0,
                    output > 0 ? Op.FV : Op.DIM2);
            double pr = s.cbl()[i];
            int pc = s.tripped(i) || pr >= 80 ? Op.AL : pr >= 60 ? Op.WARN : Op.OK;
            Op.t(c, "CBL PRESSURE  PI-" + (110 + i + 1), x + 12, y + 178, 12, Op.DIM2);
            Op.lbar(c, x + 12, y + 188, fw - 24, 16, pr / 100, pc, 0.8, 30);
            Op.t(c, Op.pct(pr) + " %", x + 12, y + 232, 22, pc == Op.OK ? Op.FV : pc);
            Op.tr(c, "HIGH 80 %", x + fw - 12, y + 232, 12, Op.WARN);
            Op.hline(c, x + 12, x + fw - 12, y + 248, 1, Op.DIM);
            cellLine(c, s, 2 * i, x + 12, y + 276, (fw - 36) / 2, false);
            cellLine(c, s, 2 * i + 1, x + fw - 12, y + 276, (fw - 36) / 2, true);
        }
    }

    private static void cellLine(Canvas c, Snapshot s, int port, float x, float base, float room, boolean right) {
        int kind = s.portCell(port);
        String side = port % 2 == 0 ? "A" : "B";
        String text = kind < 0 || kind >= CellType.values().length ? "CELL " + side + "  EMPTY"
                : "CELL " + side + "  " + CellType.values()[kind].display.toUpperCase(Locale.ROOT) + " " + s.portFuel(port) + "%";
        int col = kind < 0 || kind >= CELL_COLORS.length ? Op.DIM2 : CELL_COLORS[kind];
        float px = Op.fit(c, text, 13, room);
        if (right) Op.tr(c, text, x, base, px, col);
        else Op.t(c, text, x, base, px, col);
    }

    private static void cooling(Canvas c, float w, float h, Snapshot s, float time) {
        header(c, w, "REACTOR THERMALS", s, time);
        boolean empty = s.reservoir() <= 0.5;
        Op.blk(c, 24, 62, 760, 340, "COOLANT PUMPS");
        float pw = (760 - 28 - 24) / 3F;
        String[] flowSet = {"MIN", "25", "50", "75", "MAX"};
        for (int i = 0; i < 3; i++) {
            float x = 38 + i * (pw + 12);
            float y = 98;
            boolean broken = s.pumpBroken(i);
            boolean on = s.pumpOn(i) && !broken;
            double flow = on && !empty ? s.pumpLevel()[i] : 0;
            String badge = empty ? "EMPTY" : broken ? "FAULT" : on ? "RUN" : "STOP";
            int bc = empty ? Op.WARN : broken ? Op.AL : on ? Op.OK : Op.DIM;
            Op.fpl(c, x, y, pw, 292, "PUMP C" + (i + 1), badge, bc);
            Op.t(c, "FLOW SETTING", x + 12, y + 54, 12, Op.DIM2);
            Op.segs(c, x + 12, y + 62, pw - 24, flowSet, dev.mirny.zarya.panel.PanelDefs.level(s.pumpLevel()[i], 5), 24);
            Op.bf(c, x + 12, y + 100, pw - 24, 112, "FLOW  FI-30" + (i + 1), Op.pct(flow), "%", 0, on || empty ? 0 : Op.DIM2, 0);
            Op.lbar(c, x + 12, y + 226, pw - 24, 18, flow / 100, Op.WATER, -1, 22);
            Op.t(c, "0", x + 12, y + 266, 11, Op.DIM2);
            Op.tr(c, "100 %", x + pw - 12, y + 266, 11, Op.DIM2);
        }
        Op.blk(c, 798, 62, 426, 340, "EXHAUST FANS");
        float fw = (426 - 28 - 12) / 2F;
        for (int i = 0; i < 6; i++) {
            float x = 812 + (i % 2) * (fw + 12);
            float y = 98 + (i / 2) * 98;
            FanState state = s.fan(i);
            int col = state == FanState.ON ? Op.OK : state == FanState.OFF ? Op.DIM : Op.WARN;
            Op.box(c, x, y, fw, 86, Op.PAN2, Op.DIM, 1.5F);
            Op.sq(c, x + 22, y + 43, 10, col);
            Op.t(c, "FAN " + (i + 1), x + 44, y + 38, 20, Op.TX);
            Op.t(c, state.display, x + 44, y + 66, Op.fit(c, state.display, 19, fw - 56), col == Op.DIM ? Op.DIM2 : col);
        }
        double res = s.reservoir();
        int rs = res < ReactorConstants.RESERVOIR_LOW ? 2 : res < 50 ? 1 : 0;
        Op.blk(c, 24, 416, 760, 280, "COOLANT RESERVOIR");
        Op.bf(c, 40, 450, 728, 130, "LEVEL  LI-302", Op.pct(res), "%", rs);
        Op.lbar(c, 40, 600, 728, 26, res / 100, rs == 2 ? Op.AL : Op.WATER, ReactorConstants.RESERVOIR_LOW / 100, 60);
        Op.t(c, "EMPTY", 40, 648, 12, Op.DIM2);
        Op.tr(c, "FULL", 768, 648, 12, Op.DIM2);
        Op.tc(c, "LOW " + Op.n0(ReactorConstants.RESERVOIR_LOW), 40 + 728 * (float) (ReactorConstants.RESERVOIR_LOW / 100), 648, 12, Op.WARN);
        double net = empty ? 0 : s.coolant();
        Op.blk(c, 798, 416, 426, 280, "NET COOLANT FLOW");
        Op.bf(c, 812, 450, 398, 130, "FLOW  FI-300", Op.pct(net), "%", net < 25 ? 1 : 0);
        Op.lbar(c, 812, 600, 398, 26, net / 100, Op.WATER, 0.25, 40);
        Op.t(c, "0", 812, 648, 12, Op.DIM2);
        Op.tr(c, "100 %", 1210, 648, 12, Op.DIM2);
        Op.tc(c, "LOW 25", 812 + 398 * 0.25F, 648, 12, Op.WARN);
    }

    private static void auxiliary(Canvas c, float w, float h, Snapshot s, float time) {
        header(c, w, "AUXILIARY SYSTEMS", s, time);
        Phase phase = Phase.values()[s.phase()];
        Op.blk(c, 24, 62, 600, 634, "FACILITY POWER");
        int pc = DressingScreens.powerColor(s);
        Op.bf(c, 40, 98, 568, 104, "GRID SOURCE  XI-201", gridState(s), "", 0, pc == RED ? Op.AL : pc == AMBER ? Op.WARN : Op.OK, 0);
        for (int i = 0; i < 2; i++) {
            float x = 40 + i * 288;
            double f = s.genFuelLevel(i);
            boolean run = s.genRunning(i);
            Op.fpl(c, x, 222, 280, 206, "GENERATOR " + (char) ('A' + i), run ? "RUNNING" : "STANDBY", run ? Op.OK : Op.DIM);
            Op.bf(c, x + 12, 264, 256, 96, "FUEL  LI-20" + (5 + i), Op.pct(f * 100), "%", f < 0.2 ? 1 : 0);
            Op.lbar(c, x + 12, 376, 256, 16, f, Op.WATER, 0.2, 22);
            Op.t(c, "EMPTY", x + 12, 414, 11, Op.DIM2);
            Op.tr(c, "FULL", x + 268, 414, 11, Op.DIM2);
        }
        for (int i = 0; i < 2; i++) {
            float x = 40 + i * 288;
            String badge = massState(s, i);
            int bc = s.massRebooting(i) ? Op.AL : s.massOn(i) ? Op.OK : Op.DIM;
            Op.fpl(c, x, 442, 280, 244, "M.A.S.S. RAIL " + (i + 1), badge, bc);
            double stress = s.massStress()[i];
            boolean err = s.massErr(i);
            boolean carrying = s.massCarrying(i);
            int st = err ? 2 : stress >= ReactorConstants.MASS_WARN ? 2 : stress >= 60 ? 1 : 0;
            Op.bf(c, x + 12, 484, 256, 104, "STRESS  SI-" + (105 + i), err ? "ERR" : Op.pct(stress), "%", st,
                    carrying || err ? 0 : Op.DIM2, 0);
            Op.lbar(c, x + 12, 606, 256, 18, err ? 1 : stress / 100, st == 0 ? Op.WATER : Op.state(st),
                    ReactorConstants.MASS_WARN / 100, 22);
            Op.t(c, "0", x + 12, 652, 11, Op.DIM2);
            Op.tr(c, "HIGH " + Op.n0(ReactorConstants.MASS_WARN) + " %", x + 268, 652, 11, Op.WARN);
        }

        Op.blk(c, 640, 62, 584, 634, "REACTOR SYSTEMS");
        boolean cooling = s.purgeCooldown() > 0;
        Op.fpl(c, 656, 98, 552, 146, "ATMOSPHERIC PURGE", null, 0);
        Op.bf(c, 672, 140, 520, 92, "PURGE  XI-211", cooling ? fmt("%.0f S", Math.ceil(s.purgeCooldown())) : "READY", "",
                0, cooling ? Op.WARN : Op.OK, 0);
        Op.bf(c, 656, 262, 268, 104, "REACTOR STATE  XI-210", phase.display, "", 0, phaseOp(phase), 40);
        Op.bf(c, 940, 262, 268, 104, "NET OUTPUT  JI-202", num(s.powerMw()), "MW", 0);
        Op.bf(c, 656, 384, 552, 96, "FUEL  LI-201", Op.pct(s.fuel()), "%", s.fuel() < 20 ? 1 : 0);
        fuelCells(c, 656, 496, 552, 16, s);
        boolean demand = s.demandMw() > 0;
        String out = demand ? num(s.powerMw()) + " / " + Op.n0(s.demandMw()) : num(s.powerMw());
        Op.bf(c, 656, 548, 552, 106, demand ? "REACTOR OUTPUT / DEMAND MINIMUM  JI-202" : "REACTOR OUTPUT  JI-202", out, "MW",
                demand && !s.meetingDemand() ? 1 : 0, demand && s.meetingDemand() ? Op.OK : 0, 0);
        double[] band = OutputBand.range(s);
        Op.lbar(c, 656, 670, 552, 14, OutputBand.fraction(s), s.meetingDemand() ? Op.OK : Op.WARN, band == null ? -1 : band[0], 48);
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
        float lx = x;
        for (int k = 0; k < count.length; k++) {
            if (count[k] == 0 && !(loaded == 0 && k < 3)) continue;
            String name = CellType.values()[k].display.toUpperCase(Locale.ROOT);
            if (lx + 16 + Op.width(c, name, 11) > x + w) break;
            c.rect(lx, y + 28, 10, 10, CELL_COLORS[k]);
            lx += 16 + Op.t(c, name, lx + 16, y + 37, 11, Op.DIM2) + 14;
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
