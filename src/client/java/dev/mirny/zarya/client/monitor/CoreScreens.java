package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.block.MonitorKind;
import dev.mirny.zarya.common.CellType;
import dev.mirny.zarya.common.CoreNeeds;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.PlantControl;
import dev.mirny.zarya.common.PlantFlag;
import dev.mirny.zarya.common.PlantValue;
import dev.mirny.zarya.common.PlantView;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;
import dev.mirny.zarya.common.TripCause;
import java.util.Locale;

final class CoreScreens {
    static final String[] MODES = {"OFF", "INJ", "HTG", "RUN"};
    static final String[] DEPARTMENTS = {"RESEARCH", "MEDICAL", "RESIDENTIAL", "LOGISTICS", "ENGINEERING", "REACTOR OPS", "ADMIN."};
    private static final String[] PAGES = {"REACTOR", "LASERS", "GAS AND COOLANT", "PROTECTION", "GRID AND MASS"};
    private static final String[] TITLES = {"MAIN REACTOR", "COMBUSTION LASERS 1-8", "GAS AND COOLANT", "PROTECTION", "GRID AND MASS"};
    private static final double APRM_TOP = 150;
    private static final double OUTPUT_TOP = 5500;
    private static final double CORE_TOP = 120_000;
    private static final double RETURN_TOP = 1300;

    private CoreScreens() {
    }

    static int page(MonitorKind kind) {
        return switch (kind) {
            case CBL_1_4 -> 1;
            case COOLING -> 2;
            case CBL_5_8 -> 3;
            case AUXILIARY -> 4;
            default -> 0;
        };
    }

    static void draw(Canvas c, float w, float h, int page, Snapshot s, PlantView v, float time) {
        header(c, w, TITLES[page], s, time);
        switch (page) {
            case 1 -> lasers(c, s, v);
            case 2 -> gas(c, v);
            case 3 -> protection(c, s, v);
            case 4 -> grid(c, s, v);
            default -> {
                if (v.mode() == 1 && s.meltdown() == Meltdown.NONE.ordinal()) injection(c, s, v);
                else reactor(c, s, v);
            }
        }
        nav(c, w, h, page);
    }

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

    static void bar(Canvas c, float x, float y, float w, float h, double f, int cells, int colour, double... limits) {
        Op.lbar(c, x, y, w, h, f, colour, -1, cells);
        for (double l : limits) c.rect(x + (float) Math.max(0, Math.min(1, l)) * w - 1.5F, y - 5, 3, h + 10, Op.WARN);
    }

    private static void side(Canvas c, float x, float y, Op.F f) {
        Op.tile(c, x, y, 300, 102, f, 28, 46);
    }

    static Op.F core(String label, double kk, int state) {
        return kk < 1e6 ? new Op.F(label, Op.n0(kk), "kK", state) : Op.F.temp(label, kk * 1000, 2);
    }

    static int over(double x, double warn, double bad) {
        return Double.isNaN(x) || x >= bad ? 2 : x >= warn ? 1 : 0;
    }

    static int under(double x, double warn, double bad) {
        return x <= bad ? 2 : x <= warn ? 1 : 0;
    }

    static int pressure(double kpa, PlantView v) {
        if (v.mode() < 3) return over(kpa, 7000, 7600);
        return kpa > 7600 || kpa < 4000 ? 2 : kpa > 7000 || kpa < 5000 ? 1 : 0;
    }

    static String state(Snapshot s, PlantView v) {
        if (s.meltdown() != Meltdown.NONE.ordinal()) return "MELTDOWN";
        if (v.is(PlantFlag.TRIPPED)) return "TRIPPED";
        return v.mode() == 0 ? "OFFLINE" : v.mode() == 3 ? "RUNNING" : "STARTING";
    }

    static int stateColour(String state) {
        return switch (state) {
            case "MELTDOWN", "TRIPPED" -> Op.AL;
            case "RUNNING" -> Op.OK;
            case "STARTING" -> Op.WARN;
            default -> Op.DIM2;
        };
    }

    static String periodUnit(PlantView v) {
        return v.is(PlantFlag.CORE_LIT) && v.get(PlantValue.PERIOD) < dev.mirny.zarya.panel.StationLook.ENDLESS ? "S" : "";
    }

    static String period(PlantView v) {
        double p = v.get(PlantValue.PERIOD);
        return !v.is(PlantFlag.CORE_LIT) ? "---" : p >= dev.mirny.zarya.panel.StationLook.ENDLESS ? "INFINITY" : Op.n0(p);
    }

    private static Op.F integrity(Snapshot s, String label) {
        if (s.auxiliaryShielding()) return new Op.F(label, MonitorScreens.AUXILIARY, "", 0, Op.AUX_YELLOW);
        return new Op.F(label, Op.pct(s.integrity()), "%", under(s.integrity(), 79, 35));
    }

    private static Op.F stress(Snapshot s, String label) {
        return new Op.F(label, s.stressErr() ? "ERR" : Op.pct(s.stress()), s.stressErr() ? "" : "%", s.stressErr() ? 2 : over(s.stress(), ReactorConstants.STRESS_HI, ReactorConstants.STRESS_TRIP));
    }

    private static ReactorFan.Laser[] beams(Snapshot s, PlantView v) {
        ReactorFan.Laser[] out = new ReactorFan.Laser[8];
        boolean firing = firing(s, v);
        for (int i = 0; i < 8; i++) out[i] = new ReactorFan.Laser(firing && !s.tripped(i), s.tripped(i), true);
        return out;
    }

    private static boolean firing(Snapshot s, PlantView v) {
        return v.is(PlantFlag.LASERS_FIRING) || s.meltdown() != Meltdown.NONE.ordinal() && s.mode() != 0 && !s.lasersDisengaged();
    }

    private static void reactor(Canvas c, Snapshot s, PlantView v) {
        float l = 14;
        float r = 934;
        Op.dashed(c, 314, 582, 343, 2, Op.LINE);
        Op.dashed(c, 666, r, 343, 2, Op.LINE);
        boolean lit = v.is(PlantFlag.CORE_LIT) || s.meltdown() != Meltdown.NONE.ordinal() && s.mode() != 0;
        ReactorFan.draw(c, 624, 343, 172, beams(s, v), lit, ReactorFan.Labels.FULL);
        double aprm = v.get(PlantValue.APRM);
        double limit = v.get(PlantValue.APRM_LIMIT);
        side(c, l, 62, new Op.F("APRM  NI-101", aprm(aprm), "%", lit ? over(aprm, limit - 5, limit) : 0));
        bar(c, l, 176, 300, 24, aprm / 125, 30, Op.WATER, limit / 125);
        Op.row(c, l, 236, 300, "LIMIT", Op.pct(limit) + " %", Op.WARN, 28);
        double kk = v.get(PlantValue.CORE_KK);
        side(c, l, 282, core("CORE TEMPERATURE  TI-101", kk, over(kk, 77_000, 102_000)));
        String state = state(s, v);
        Op.row(c, l, 418, 300, "REACTOR", state, stateColour(state), 28);
        Op.row(c, l, 452, 300, "MODE", MODES[v.mode()], Op.FV, 28);
        side(c, l, 466, stress(s, "MRSA STRESS  SI-103"));
        side(c, l, 590, integrity(s, "MRSA INTEGRITY  ZI-104"));
        double mw = v.get(PlantValue.NET_MW);
        double demand = v.get(PlantValue.DEMAND_MW);
        side(c, r, 62, new Op.F("NET OUTPUT  JI-202", MonitorScreens.num(mw), "MW", 0));
        if (demand > 0) bar(c, r, 176, 300, 24, mw / OUTPUT_TOP, 30, Op.WATER, demand / OUTPUT_TOP);
        else bar(c, r, 176, 300, 24, mw / OUTPUT_TOP, 30, Op.WATER);
        Op.row(c, r, 236, 300, "DEMAND", demand > 0 ? Op.n0(demand) + " MW" : "---", demand <= 0 ? Op.DIM2 : s.meetingDemand() ? Op.OK : Op.AL, 28);
        side(c, r, 282, new Op.F("CHAMBER PRESSURE  PI-102", MonitorScreens.num(s.pressure()), "KPA", pressure(s.pressure(), v)));
        double plasma = v.get(PlantValue.PLASMA_K);
        Op.row(c, r, 418, 300, "PLASMA", Op.n0(plasma) + " K", plasma > 4500 ? Op.AL : plasma > 4300 ? Op.WARN : Op.FV, 28);
        Op.row(c, r, 452, 300, "CORE SIZE", fmt("%.1f M", v.get(PlantValue.CORE_SIZE)), Op.FV, 28);
        double fuel = v.get(PlantValue.CORE_FUEL);
        side(c, r, 466, new Op.F("FUEL IN CORE  LI-205", fuel < 0 ? "ERR" : Op.pct(fuel), fuel < 0 ? "" : "%", fuel < 0 || fuel > 101 ? 2 : lit ? under(fuel, 99, 20) : 0));
        double period = v.get(PlantValue.PERIOD);
        side(c, r, 590, new Op.F("REACTOR PERIOD  NI-102", period(v), periodUnit(v), v.is(PlantFlag.CORE_LIT) ? under(period, 30, 15) : 0));
    }

    private static void column(Canvas c, float cx, float cy, int way, double gap, double core) {
        float tip = cy + way * (float) Math.min(250, 44 * core / 1.5 + 80 * gap);
        float end = cy + way * 306;
        float knee = tip + way * Math.min(64, Math.abs(end - tip) * 0.5F);
        Op.line(c, cx - 9, tip, cx + 9, tip, 2, Op.LINE);
        Op.line(c, cx - 9, tip, cx - 26, knee, 2, Op.LINE);
        Op.line(c, cx + 9, tip, cx + 26, knee, 2, Op.LINE);
        Op.line(c, cx - 26, knee, cx - 26, end, 2, Op.LINE);
        Op.line(c, cx + 26, knee, cx + 26, end, 2, Op.LINE);
        Op.line(c, cx - 26, knee, cx + 26, knee, 1.6F, Op.LINE);
        Op.line(c, cx - 26, end, cx + 26, end, 2, Op.LINE);
    }

    private static void injection(Canvas c, Snapshot s, PlantView v) {
        float l = 14;
        float r = 934;
        float cx = 624;
        float cy = 379;
        ReactorFan.Laser[] dark = new ReactorFan.Laser[8];
        java.util.Arrays.fill(dark, new ReactorFan.Laser(false, false, false));
        boolean lit = v.is(PlantFlag.CORE_LIT);
        ReactorFan.draw(c, cx, cy, 172, dark, lit, ReactorFan.Labels.NONE);
        double size = v.get(PlantValue.CORE_SIZE);
        for (int i = 0; i < 2; i++) {
            int way = i == 0 ? -1 : 1;
            double gap = v.get(i == 0 ? PlantValue.GAP_UPPER : PlantValue.GAP_LOWER);
            column(c, cx, cy, way, gap, size);
            if (v.get(i == 0 ? PlantControl.UPPER_INJECTOR : PlantControl.LOWER_INJECTOR) == 1 && v.is(PlantFlag.INJECTING)) {
                float tip = cy + way * (float) Math.min(250, 44 * size / 1.5 + 80 * gap);
                Op.line(c, cx, tip, cx, cy, 3, Op.WATER);
            }
        }
        float ball = (float) (44 * size / 1.5);
        if (lit && ball > 1) {
            c.disc(cx, cy, ball + 1.25F, Op.LINE);
            c.disc(cx, cy, Math.max(0, ball - 1.25F), Op.CORE);
        }
        Op.t(c, "UPPER COLUMN", cx + 42, 96, 24, Op.TX);
        Op.t(c, "LOWER COLUMN", cx + 42, cy + 302, 24, Op.TX);
        side(c, l, 62, new Op.F("CORE SIZE  ZI-106", fmt("%.1f", size), "M", 0));
        bar(c, l, 176, 300, 24, size / 2.5, 30, Op.WATER, 0.8);
        Op.row(c, l, 236, 300, "NEEDED", "2.0 M", Op.WARN, 28);
        side(c, l, 282, new Op.F("REACTOR PERIOD  NI-102", period(v), periodUnit(v), lit && v.is(PlantFlag.PERIOD_ARMED) ? under(v.get(PlantValue.PERIOD), 30, 15) : 0));
        Op.row(c, l, 418, 300, "PERIOD TRIP", v.is(PlantFlag.PERIOD_ARMED) ? "15 S" : "NOT ARMED", v.is(PlantFlag.PERIOD_ARMED) ? Op.WARN : Op.DIM2, 28);
        Op.row(c, l, 452, 300, "MODE", MODES[1], Op.FV, 28);
        side(c, l, 466, gap("UPPER GAP  ZI-107", v.get(PlantValue.GAP_UPPER), lit));
        side(c, l, 590, gap("LOWER GAP  ZI-108", v.get(PlantValue.GAP_LOWER), lit));
        double hold = v.get(PlantValue.CONSTRICTION) / CoreNeeds.MN;
        double need = CoreNeeds.constriction(v.get(PlantValue.CORE_GAS));
        double off = hold / need - 1;
        side(c, r, 62, new Op.F("CONSTRICTION  SC-109", fmt("%.0f", v.get(PlantValue.CONSTRICTION)), "MN", lit ? over(Math.abs(off), 0.1, 0.2) : 0));
        bar(c, r, 176, 300, 24, hold, 30, Op.WATER, need * 0.9, need * 1.1);
        String core = !lit ? "---" : off < -0.1 ? "LO" : off > 0.1 ? "HI" : "NORMAL";
        Op.row(c, r, 236, 300, "BALANCE", core, !lit ? Op.DIM2 : Math.abs(off) <= 0.1 ? Op.OK : Op.WARN, 28);
        double left = v.get(PlantValue.INJECTOR_FUEL);
        side(c, r, 282, new Op.F("INJECTOR FUEL  LI-206", Op.pct(left), "%", under(left, 20, 0)));
        boolean auto = v.get(PlantControl.CORE_AUTO) == 1;
        Op.row(c, r, 418, 300, "CORE AUTO", auto ? "ON" : "OFF", auto ? Op.OK : Op.DIM2, 28);
        boolean next = v.is(PlantFlag.MODE_2_PERMISSIVE);
        Op.row(c, r, 452, 300, "NEXT MODE", next ? "READY" : "NOT READY", next ? Op.OK : Op.DIM2, 28);
        side(c, r, 466, new Op.F("UPPER FEED  FC-111", Op.pct(v.get(PlantValue.FEED_UPPER)), "%", 0));
        side(c, r, 590, new Op.F("LOWER FEED  FC-112", Op.pct(v.get(PlantValue.FEED_LOWER)), "%", 0));
    }

    private static Op.F gap(String label, double metres, boolean lit) {
        return new Op.F(label, fmt("%.1f", metres), "M", !lit ? 0 : metres < 0.4 ? 2 : metres > 1.2 ? 1 : 0);
    }

    private static String aprm(double percent) {
        return percent >= dev.mirny.zarya.panel.StationLook.APRM_ERR ? "ERR" : Op.pct(percent);
    }

    private static String cell(Snapshot s, int port) {
        int kind = s.portCell(port);
        if (s.portOpen(port)) return "UNLOCKED";
        return kind < 0 || kind >= CellType.values().length ? "EMPTY" : CellType.values()[kind].display.toUpperCase(Locale.ROOT) + " " + s.portFuel(port) + "%";
    }

    private static void lasers(Canvas c, Snapshot s, PlantView v) {
        boolean firing = firing(s, v);
        ReactorFan.draw(c, 624, 266, 122, beams(s, v), v.is(PlantFlag.CORE_LIT), ReactorFan.Labels.NAMES);
        boolean catalysts = v.is(PlantFlag.CATALYSTS);
        Op.F[] f = {
                new Op.F("LASER POWER", Op.pct(v.get(PlantValue.LASER_POWER)), "%", 0),
                new Op.F("CHOP", Op.pct(v.get(PlantValue.CHOP)), "%", 0),
                new Op.F("CATALYSTS", catalysts ? "ONLINE" : "OFFLINE", "", catalysts ? 0 : 2, catalysts ? Op.OK : 0)};
        String[] tags = {"XC-121", "VI-124", "XI-125"};
        Op.tile(c, 430, 482, 388, 104, f[0], tags[0], 25, 42, 14);
        for (int i = 1; i < 3; i++) Op.tile(c, 430 + (i - 1) * 199, 591, 189, 104, f[i], tags[i], 25, 42, 14);
        float fw = 198;
        float fh = 312;
        int breakers = (int) v.get(PlantValue.BREAKER_BITS);
        for (int i = 0; i < 8; i++) {
            int k = i % 4;
            float x = (i >= 4 ? 830 : 14) + k % 2 * (fw + 8);
            float y = 62 + (k >> 1) * (fh + 10);
            float ix = x + 12;
            float iw = fw - 24;
            double p = s.cbl()[i];
            boolean purging = s.cblPurging(i);
            String state = s.tripped(i) ? "TRIPPED" : purging ? "PURGING" : firing ? "FIRING" : "OFF";
            int colour = s.tripped(i) ? Op.AL : purging ? Op.WARN : firing ? Op.OK : Op.DIM;
            Op.fpl(c, x, y, fw, fh, "CBL-" + (i + 1) + "  " + ReactorFan.CODES[i], null, 0);
            c.rect(ix, y + 52, iw, 32, colour);
            Op.tc(c, state, x + fw / 2, y + 76, 23, colour == Op.DIM || colour == Op.AL ? Op.TX : Op.BADGE_INK);
            boolean hot = p >= 60;
            Op.t(c, "PRESSURE", ix, y + 119, 20, Op.TX);
            Op.tr(c, Op.pct(p) + " %", ix + iw, y + 121, 29, hot ? Op.WARN : Op.FV);
            bar(c, ix, y + 134, iw, 24, p / 100, 20, hot ? Op.WARN : Op.OK, 0.8);
            Op.t(c, "PI-" + (111 + i), ix, y + 180, 14, Op.DIM2);
            Op.tr(c, "HIGH 80 %", ix + iw, y + 180, 16, Op.WARN);
            boolean closed = (breakers & 1 << i) != 0 || v.mode() == 3;
            Op.row(c, ix, y + 214, iw, "BRKRS", closed ? "CLOSED" : "OPEN", closed ? Op.OK : Op.WARN, 24);
            for (int q = 0; q < 2; q++) {
                int port = 2 * i + q;
                int kind = s.portCell(port);
                Op.row(c, ix, y + 255 + q * 41, iw, q == 0 ? "A" : "B", cell(s, port), s.portOpen(port) ? Op.AL : MonitorScreens.cellColour(kind), 24);
            }
        }
    }

    private static void gas(Canvas c, PlantView v) {
        float pw = (1220 - 30) / 4F;
        double receiver = v.get(PlantValue.RECEIVER_KPA);
        double drum = v.get(PlantValue.DRUM_KPA);
        double gst = v.get(PlantValue.GST_LEVEL);
        double loop = v.get(PlantValue.LOOP_GAS);
        double plasma = v.get(PlantValue.PLASMA_K);
        double back = v.get(PlantValue.RECEIVER_K);
        boolean late = v.is(PlantFlag.MASS_ONLINE);
        pair(c, 14, pw, "CHAMBER", new Op.F("PRESSURE", Op.n0(v.get(PlantValue.CHAMBER_KPA)), "KPA", pressure(v.get(PlantValue.CHAMBER_KPA), v)), "PI-102",
                new Op.F("PLASMA", Op.n0(plasma), "K", over(plasma, 4300, 4500)), "TI-103");
        pair(c, 14 + pw + 10, pw, "RECEIVER", new Op.F("PRESSURE", Op.n0(receiver), "KPA", receiver > 2200 ? 2 : late && receiver < 700 ? 1 : 0), "PI-311",
                new Op.F("RETURN GAS", Op.n0(back), "K", over(back, 950, 1050)), "TI-312");
        pair(c, 14 + 2 * (pw + 10), pw, "DRUM", new Op.F("PRESSURE", Op.n0(drum), "KPA", drum > 3600 ? 2 : late && drum < 1900 ? 1 : 0), "PI-321",
                new Op.F("TEMPERATURE", Op.n0(v.get(PlantValue.DRUM_K)), "K", over(v.get(PlantValue.DRUM_K), 950, 1050)), "TI-322");
        pair(c, 14 + 3 * (pw + 10), pw, "GAS STORAGE TANK", new Op.F("LEVEL", Op.pct(gst), "%", gst > 95 ? 2 : gst < 20 ? 1 : 0), "LI-331",
                new Op.F("GAS IN LOOP", Op.pct(loop), "%", loop < 85 ? 2 : loop > 110 ? 1 : 0), "LI-332");
        String[] names = {"LP COMP. A", "LP COMP. B", "HP COMP. A", "HP COMP. B"};
        for (int i = 0; i < 4; i++) {
            float x = 14 + i * (pw + 10);
            boolean run = PlantFlag.values()[PlantFlag.LP_A_RUN.ordinal() + i].in(v.flags());
            double speed = v.values()[PlantValue.LP_A.ordinal() + i];
            Op.fpl(c, x, 320, pw, 128, names[i], run ? "RUN" : "STOP", run ? Op.OK : Op.AL);
            Op.t(c, "SPEED", x + 12, 402, 25, Op.TX);
            Op.tr(c, Op.pct(speed) + " %", x + pw - 12, 403, 34, run ? Op.FV : Op.DIM2);
            bar(c, x + 12, 414, pw - 24, 22, speed / 100, 30, Op.WATER);
        }
        tank(c, 14, "COLD TANK", v.get(PlantValue.COLD_LEVEL), v.get(PlantValue.COLD_K), "LI-341");
        tank(c, 944, "HOT TANK", v.get(PlantValue.HOT_LEVEL), v.get(PlantValue.HOT_K), "LI-342");
        Op.blk(c, 314, 456, 620, 240, "SALT PUMPS", 25);
        for (int i = 0; i < 6; i++) {
            float x = 324 + i % 3 * 202;
            float y = 504 + i / 3 * 95;
            boolean run = PlantFlag.values()[PlantFlag.P_101_RUN.ordinal() + i].in(v.flags());
            boolean fault = ((int) v.get(PlantValue.FAULTS) & 1 << 4 + i) != 0;
            double speed = v.values()[PlantValue.P_101.ordinal() + i];
            Op.box(c, x, y, 196, 88, Op.PAN2, Op.DIM, 1.5F);
            Op.t(c, "P-" + (i < 3 ? 101 + i : 198 + i), x + 10, y + 30, 27, Op.TX);
            Op.tr(c, fault ? "FAULT" : run ? "RUN" : "STOP", x + 186, y + 30, 25, run ? Op.OK : Op.AL);
            Op.tr(c, Op.pct(speed) + " %", x + 186, y + 60, 26, run ? Op.FV : Op.DIM2);
            Op.t(c, i < 3 ? "MAIN" : "SURFACE", x + 10, y + 59, 19, Op.DIM2);
            bar(c, x + 10, y + 68, 176, 12, speed / 100, 22, Op.WATER);
        }
    }

    private static void pair(Canvas c, float x, float pw, String title, Op.F a, String tagA, Op.F b, String tagB) {
        Op.blk(c, x, 62, pw, 250, title, 25);
        Op.tile(c, x + 12, 109, pw - 24, 92, a, tagA, 25, 42, 14);
        Op.tile(c, x + 12, 211, pw - 24, 92, b, tagB, 25, 42, 14);
    }

    private static void tank(Canvas c, float x, String title, double level, double kelvin, String tag) {
        Op.blk(c, x, 456, 290, 240, title, 25);
        int st = level < 20 ? 2 : level > 80 ? 1 : 0;
        Op.tile(c, x + 12, 504, 266, 86, new Op.F("LEVEL", Op.pct(level), "%", st), tag, 24, 40, 14);
        bar(c, x + 12, 600, 266, 26, level / 100, 28, st == 2 ? Op.AL : Op.WATER, 0.2, 0.8);
        Op.row(c, x + 12, 672, 266, "TEMPERATURE", Op.n0(kelvin) + " K", kelvin < 745 || kelvin > 1500 ? Op.AL : Op.FV, 26);
    }

    private record Watch(String name, String value, String unit, double fraction, String limit, double at, int near, TripCause cause) {
    }

    private static void protection(Canvas c, Snapshot s, PlantView v) {
        boolean lit = v.is(PlantFlag.CORE_LIT);
        boolean on = v.is(PlantFlag.PROTECTION) && v.is(PlantFlag.PROTECTION_POWER);
        double aprm = v.get(PlantValue.APRM);
        double limit = v.get(PlantValue.APRM_LIMIT);
        double average = v.get(PlantValue.APRM_AVERAGE);
        double back = Math.max(v.get(PlantValue.RECEIVER_K), v.get(PlantValue.DRUM_K));
        double kk = v.get(PlantValue.CORE_KK);
        double period = v.get(PlantValue.PERIOD);
        Watch[] all = {
                new Watch("APRM HIGH", aprm(aprm), "%", aprm / APRM_TOP, "120 %", 120 / APRM_TOP, over(aprm, 115, 120), TripCause.APRM_HIGH),
                new Watch("APRM BY GAS FLOW", aprm(average), "%", average / APRM_TOP, Op.pct(limit) + " %", limit / APRM_TOP, lit ? over(average, limit - 5, limit) : 0, TripCause.APRM_FLOW),
                new Watch("RETURN GAS", Op.n0(back), "K", back / RETURN_TOP, "1,050 K", 1050 / RETURN_TOP, over(back, 950, 1050), TripCause.RETURN_GAS),
                new Watch("MRSA STRESS", s.stressErr() ? "ERR" : Op.pct(s.stress()), s.stressErr() ? "" : "%", s.stress() / 100, "75 %", 0.75, over(s.stress(), ReactorConstants.STRESS_HI, ReactorConstants.STRESS_TRIP), TripCause.STRESS),
                new Watch("CORE TEMPERATURE", kk < 1e6 ? Op.n0(kk) : "ERR", kk < 1e6 ? "kK" : "", kk / CORE_TOP, "102,000 kK", 102_000 / CORE_TOP, over(kk, 77_000, 102_000), TripCause.CORE_TEMP),
                new Watch("REACTOR PERIOD", period(v), periodUnit(v), lit ? Math.min(1, period / 150) : 0, "15 S", 0.1,
                        lit && v.is(PlantFlag.PERIOD_ARMED) ? under(period, 30, 15) : 0, TripCause.PERIOD)};
        float h = (634 - 50) / 6F;
        for (int i = 0; i < all.length; i++) {
            Watch q = all[i];
            float y = 62 + i * (h + 10);
            boolean first = v.trip() == q.cause;
            boolean near = !first && q.near > 0;
            Op.box(c, 14, y, 900, h, Op.PAN, first ? Op.AL : Op.DIM, first ? 3 : 1.5F);
            Op.t(c, q.name, 28, y + 34, Op.fit(c, q.name, 30, 390), Op.TX);
            Op.t(c, "TRIPS AT", 28, y + 74, 22, Op.DIM2);
            Op.t(c, q.limit, 142, y + 75, 27, Op.WARN);
            Op.field(c, 424, y + 12, 226, h - 24, q.value, q.unit, first ? 2 : near ? 1 : 0, 0, 44);
            bar(c, 664, y + 16, 236, 28, q.fraction, 24, first ? Op.AL : near ? Op.WARN : Op.OK, q.at);
            String st = first ? "TRIP" : !on ? "NOT WATCHED" : near ? "NEAR LIMIT" : "NORMAL";
            int colour = first ? Op.AL : !on ? Op.DIM : near ? Op.WARN : Op.OK;
            c.rect(664, y + 56, 236, 28, colour);
            Op.tc(c, st, 782, y + 77, 20, first ? Op.WHITE : !on ? Op.TX : Op.BADGE_INK);
        }
        float x = 924;
        float w = 310;
        boolean trip = v.is(PlantFlag.TRIPPED);
        Op.tile(c, x, 62, w, 122, new Op.F("PROTECTION", on ? "ON" : v.is(PlantFlag.PROTECTION) ? "NO POWER" : "OFF", "", on ? 0 : 2, on ? Op.OK : 0), "XI-401", 30, 62, 0);
        String state = state(s, v);
        int sc = stateColour(state);
        Op.tile(c, x, 196, w, 112, new Op.F("REACTOR", state, "", sc == Op.AL ? 2 : 0, sc == Op.AL ? 0 : sc), "XI-210", 28, 46, 0);
        Op.tile(c, x, 320, w, 112, new Op.F("FIRST TRIP", v.trip().label, "", 0, trip ? Op.FV : Op.DIM2), "XI-402", 28, 42, 0);
        Op.blk(c, x, 444, w, 252, trip ? "AFTER THE TRIP" : "POWER SUPPLY", 25);
        boolean live = v.is(PlantFlag.BUS_ESSENTIAL);
        boolean battery = v.is(PlantFlag.ON_BATTERY);
        boolean catalysts = v.is(PlantFlag.CATALYSTS);
        boolean reset = v.is(PlantFlag.TRIP_RESET);
        double fuel = v.get(PlantValue.CORE_FUEL);
        double out = v.get(PlantValue.CORE_OUT_IN);
        Object[][] rows = trip ? new Object[][]{
                {"CATALYSTS", catalysts ? "ONLINE" : "OFFLINE", catalysts ? Op.OK : Op.AL}, {"FUEL IN CORE", fuel < 0 ? "ERR" : Op.pct(fuel) + " %", fuel < 0 || fuel > 101 ? Op.AL : Op.WARN},
                {"CORE OUT IN", out < 0 ? "---" : fmt("%d:%02d", (int) (out / 60), (int) (out % 60)), Op.FV},
                {"LASERS", Op.pct(v.get(PlantValue.LASER_POWER)) + " %", Op.FV}, {"RESET", reset ? "READY" : "NOT READY", reset ? Op.OK : Op.DIM2}}
                : new Object[][]{
                {"ESSENTIAL BUS", live ? "LIVE" : "DEAD", live ? Op.OK : Op.AL}, {"BATTERY", Op.pct(v.get(PlantValue.BATTERY)) + " %", v.get(PlantValue.BATTERY) < 30 ? Op.AL : Op.OK},
                {"ON BATTERY", battery ? "YES" : "NO", battery ? Op.WARN : Op.DIM2}, {"CATALYSTS", catalysts ? "ONLINE" : "OFFLINE", catalysts ? Op.OK : Op.AL}, {"RESET", "---", Op.DIM2}};
        for (int i = 0; i < rows.length; i++) Op.row(c, x + 12, 518 + i * 40, w - 24, (String) rows[i][0], (String) rows[i][1], (Integer) rows[i][2], 26);
    }

    private static void grid(Canvas c, Snapshot s, PlantView v) {
        double demand = v.get(PlantValue.DEMAND_MW);
        boolean online = v.is(PlantFlag.MASS_ONLINE);
        boolean tripped = v.is(PlantFlag.MASS_TRIPPED);
        Op.tile(c, 14, 62, 400, 128, new Op.F("NET OUTPUT", MonitorScreens.num(v.get(PlantValue.NET_MW)), "MW", 0), "JI-202", 29, 64, 0);
        Op.tile(c, 424, 62, 400, 128, new Op.F("GRID DEMAND", demand > 0 ? Op.n0(demand) : "---", demand > 0 ? "MW" : "", 0), "JI-203", 29, 64, 0);
        Op.tile(c, 834, 62, 400, 128, new Op.F("MASS", tripped ? "TRIPPED" : online ? "ON GRID" : "OFF GRID", "", tripped ? 2 : 0, tripped ? 0 : online ? Op.OK : Op.DIM2), "XI-501", 29, 60, 0);
        Op.fpl(c, 14, 200, 598, 244, "MASS", tripped ? "TRIPPED" : online ? "ON GRID" : "OFF", tripped ? Op.AL : online ? Op.OK : Op.DIM);
        double wall = v.get(PlantValue.WALL);
        double lining = v.get(PlantValue.LINING);
        double magnet = v.get(PlantValue.MAGNET);
        heat(c, 26, 276, "WALL", wall, wall / 3300, 2800 / 3300.0);
        heat(c, 26, 332, "LINING", lining, lining / 2600, 1750 / 2600.0);
        heat(c, 26, 388, "MAGNETS", magnet, magnet / 80, 0.7);
        Op.blk(c, 622, 200, 612, 244, "SOURCES", 25);
        boolean transformer = v.is(PlantFlag.TRANSFORMER);
        boolean generators = v.is(PlantFlag.GENERATORS);
        boolean starting = v.is(PlantFlag.GENERATORS_RUNNING);
        boolean offsite = v.is(PlantFlag.OFFSITE);
        boolean battery = v.is(PlantFlag.ON_BATTERY);
        String st = transformer ? "READY" : v.is(PlantFlag.TRANSFORMER_TRIPPED) ? "TRIPPED" : "DEAD";
        source(c, 0, "STARTUP TRANSFORMER", st, transformer ? Op.OK : Op.AL);
        source(c, 1, "GENERATORS A + B", generators ? "RUNNING" : starting ? "STARTING" : "STANDBY", generators ? Op.OK : starting ? Op.WARN : Op.DIM2);
        source(c, 2, "OUTSIDE GRID", offsite ? "LIVE" : "DEAD", offsite ? Op.OK : Op.AL);
        source(c, 3, "BATTERY", Op.pct(v.get(PlantValue.BATTERY)) + " %", battery ? Op.WARN : Op.OK);
        double load = v.get(PlantValue.TRANSFORMER_LOAD);
        Op.t(c, "TRANSFORMER LOAD", 636, 426, 22, Op.TX);
        bar(c, 866, 408, 270, 22, load / 100, 28, load > 90 ? Op.AL : Op.WATER, 0.9);
        Op.tr(c, Op.pct(load) + " %", 1220, 427, 26, load > 100 ? Op.AL : Op.FV);
        String[] buses = {"BUS A", "BUS B", "SAFETY", "ESSENTIAL", "FACILITY"};
        float bw = (1220 - 40) / 5F;
        for (int i = 0; i < 5; i++) {
            boolean live = PlantFlag.values()[PlantFlag.BUS_A.ordinal() + i].in(v.flags());
            boolean bat = live && battery && (i == 3 || i == 4);
            float x = 14 + i * (bw + 10);
            Op.box(c, x, 454, bw, 112, Op.PAN, live ? Op.DIM : Op.AL, live ? 1.5F : 2.5F);
            Op.t(c, buses[i], x + 12, 490, Op.fit(c, buses[i], 30, 140), Op.TX);
            Op.tr(c, i < 2 ? "10 KV" : "0.4 KV", x + bw - 10, 488, 19, Op.DIM2);
            c.rect(x + 10, 506, bw - 20, 48, bat ? Op.WARN : live ? Op.OK : Op.AL);
            Op.tc(c, bat ? "BATTERY" : live ? "LIVE" : "DEAD", x + bw / 2, 542, 34, live ? Op.BADGE_INK : Op.WHITE);
        }
        Op.blk(c, 14, 576, 1220, 120, "DEPARTMENTS", 25);
        float dw = (1204 - 36) / 7F;
        for (int i = 0; i < 7; i++) {
            float x = 22 + i * (dw + 6);
            boolean closed = v.get(PlantControl.BREAKER_52F2.plus(i)) == 1;
            boolean live = v.is(PlantFlag.BUS_FACILITY);
            Op.box(c, x, 622, dw, 66, Op.PAN2, Op.DIM, 1.5F);
            Op.tc(c, DEPARTMENTS[i], x + dw / 2, 648, Op.fit(c, DEPARTMENTS[i], 24, dw - 14), Op.TX);
            Op.tc(c, !live ? "DEAD" : closed ? "ON" : "CUT", x + dw / 2, 679, 26, !live ? Op.AL : closed ? Op.OK : Op.WARN);
        }
    }

    private static void heat(Canvas c, float x, float y, String name, double kelvin, double f, double limit) {
        Op.t(c, name, x, y, 25, Op.TX);
        Op.tr(c, Op.n0(kelvin) + " K", x + 270, y, 28, Op.FV);
        bar(c, x, y + 10, 270, 18, f, 28, Op.WATER, limit);
    }

    private static void source(Canvas c, int i, String name, String value, int colour) {
        Op.row(c, 636, 278 + i * 36, 584, name, value, colour, 29, Op.lamp(colour));
    }

    static String fmt(String format, Object... v) {
        return String.format(Locale.ROOT, format, v);
    }
}
