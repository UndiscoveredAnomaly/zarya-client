package dev.mirny.zarya.client.tablet;

import static dev.mirny.zarya.client.tablet.TabletPaint.*;

import dev.mirny.zarya.common.CellType;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.PlantControl;
import dev.mirny.zarya.common.PlantFlag;
import dev.mirny.zarya.common.PlantValue;
import dev.mirny.zarya.common.PlantView;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;
import dev.mirny.zarya.common.TripCause;
import dev.mirny.zarya.client.monitor.MonitorScreens;
import java.util.Locale;

final class ReactorPages {
    private static final int LINE_DIM = 0xFF2A1F0E;
    private static final int LEFT = 12;
    private static final int WIDE = 734;
    private static final int SIDE = 758;
    private static final int SIDE_W = 300;
    private static final String[] MODES = {"0  OFFLINE", "1  INJECTION", "2  RAMP UP", "3  RUN"};
    private static final String[] CODES = {"NU", "ND", "EU", "ED", "SU", "SD", "WU", "WD"};
    private static final String[] SECTORS = {"RESEARCH", "MEDICAL", "RESIDENTIAL", "LOGISTICS", "ENGINEERING", "SERVICE", "ADMINISTRATION"};

    private ReactorPages() {
    }

    static void draw(TabletPaint p, int tab, Snapshot s, PlantView v, int y) {
        switch (tab) {
            case 0 -> reactor(p, s, v, y);
            case 1 -> lasers(p, s, v, y);
            case 2 -> coolant(p, v, y);
            case 3 -> protection(p, s, v, y);
            default -> power(p, s, v, y);
        }
    }

    private static int over(double x, double warn, double bad) {
        return Double.isNaN(x) || x >= bad ? 2 : x >= warn ? 1 : 0;
    }

    private static int under(double x, double warn, double bad) {
        return x <= bad ? 2 : x <= warn ? 1 : 0;
    }

    private static int ink(int style) {
        return style == 2 ? AL : style == 1 ? WARN : FV;
    }

    private static String kk(double v) {
        return v < 1e6 ? n0(v) : "ERR";
    }

    private static String num(double v) {
        return Double.isNaN(v) ? "ERR" : n0(v);
    }

    private static String periodUnit(PlantView v) {
        return v.is(PlantFlag.CORE_LIT) && v.get(PlantValue.PERIOD) < dev.mirny.zarya.panel.StationLook.ENDLESS ? "S" : "";
    }

    private static String period(PlantView v) {
        double x = v.get(PlantValue.PERIOD);
        return !v.is(PlantFlag.CORE_LIT) ? "---" : x >= dev.mirny.zarya.panel.StationLook.ENDLESS ? "INFINITY" : n0(x);
    }

    private static String state(Snapshot s, PlantView v) {
        if (s.meltdown() != Meltdown.NONE.ordinal()) return "MELTDOWN";
        return v.is(PlantFlag.TRIPPED) ? "TRIPPED" : v.mode() == 0 ? "OFFLINE" : v.mode() == 3 ? "RUNNING" : "STARTING";
    }

    private static int stateInk(String state) {
        return switch (state) {
            case "MELTDOWN", "TRIPPED" -> AL;
            case "RUNNING" -> OK;
            case "STARTING" -> WARN;
            default -> DIM2;
        };
    }

    private static String mass(PlantView v) {
        return v.is(PlantFlag.MASS_TRIPPED) ? "TRIPPED" : v.is(PlantFlag.MASS_ONLINE) ? "ON GRID" : "OFF GRID";
    }

    private static int massInk(PlantView v) {
        return v.is(PlantFlag.MASS_TRIPPED) ? AL : v.is(PlantFlag.MASS_ONLINE) ? OK : DIM2;
    }

    private static void reactor(TabletPaint p, Snapshot s, PlantView v, int y) {
        int fw = 361;
        int rx = LEFT + fw + 12;
        boolean lit = v.is(PlantFlag.CORE_LIT);
        double aprm = v.get(PlantValue.APRM);
        double limit = v.get(PlantValue.APRM_LIMIT);
        int as = lit ? over(aprm, limit - 5, limit) : 0;
        p.field("APRM  NI-101", LEFT, y + 20, fw, 92, n0(aprm), "%", as, 50);
        p.field("NET OUTPUT  JI-202", rx, y + 20, fw, 92, num(v.get(PlantValue.NET_MW)), "MW", 0, 50);
        p.block("APRM AND ITS LIMIT", LEFT, y + 126, WIDE, 86);
        p.bar(LEFT + 14, y + 160, WIDE - 28, aprm / 125, 50, as == 2 ? AL : WATER, limit / 125);
        p.text("0", LEFT + 14, y + 190, 12, DIM2);
        p.centre("LIMIT " + n0(limit) + " %", LEFT + WIDE / 2, y + 190, 12, WARN);
        p.right("125 %", LEFT + WIDE - 14, y + 190, 12, DIM2);
        double core = v.get(PlantValue.CORE_KK);
        p.field("CORE TEMPERATURE  TI-101", LEFT, y + 246, fw, 92, kk(core), "kK", over(core, 77_000, 102_000), 50);
        p.field("CHAMBER PRESSURE  PI-102", rx, y + 246, fw, 92, num(s.pressure()), "KPA", over(s.pressure(), 7000, 7600), 50);
        p.field("MRSA STRESS  SI-103", LEFT, y + 372, fw, 92, s.stressErr() ? "ERR" : n0(s.stress()), "%", over(s.stress(), ReactorConstants.STRESS_HI, ReactorConstants.STRESS_TRIP), 50);
        p.field("MRSA INTEGRITY  ZI-104", rx, y + 372, fw, 92, n0(s.integrity()), "%", under(s.integrity(), 79, 35), 50);
        double fuel = v.get(PlantValue.CORE_FUEL);
        p.field("FUEL IN CORE  LI-205", LEFT, y + 498, fw, 92, fuel < 0 ? "ERR" : n0(fuel), fuel < 0 ? "" : "%", fuel < 0 || fuel > 101 ? 2 : lit ? under(fuel, 99, 20) : 0, 50);
        p.field("REACTOR PERIOD  NI-102", rx, y + 498, fw, 92, period(v), periodUnit(v), 0, 50);
        String state = state(s, v);
        boolean catalysts = v.is(PlantFlag.CATALYSTS);
        boolean on = v.is(PlantFlag.PROTECTION) && v.is(PlantFlag.PROTECTION_POWER);
        double demand = v.get(PlantValue.DEMAND_MW);
        list(p, "STATUS", SIDE, y, SIDE_W, 662, 48, new Object[][]{
                {"REACTOR", state, stateInk(state)}, {"MODE", MODES[v.mode()], FV}, {"CORE SIZE", one(v.get(PlantValue.CORE_SIZE)) + " M", FV},
                {"PLASMA", n0(v.get(PlantValue.PLASMA_K)) + " K", ink(over(v.get(PlantValue.PLASMA_K), 4300, 4500))}, {"LASERS", n0(v.get(PlantValue.LASER_POWER)) + " %", FV},
                {"CATALYSTS", catalysts ? "ONLINE" : "OFFLINE", catalysts ? OK : AL}, {"MASS", mass(v), massInk(v)},
                {"DEMAND", demand > 0 ? n0(demand) + " MW" : "---", FV}, {"PROTECTION", on ? "ON" : v.is(PlantFlag.PROTECTION) ? "NO POWER" : "OFF", on ? OK : AL}});
    }

    private static String one(double v) {
        return String.format(Locale.ROOT, "%.1f", v);
    }

    private static void list(TabletPaint p, String title, int x, int y, int w, int h, int step, Object[][] rows) {
        p.block(title, x, y, w, h);
        for (int i = 0; i < rows.length; i++) p.row((String) rows[i][0], (String) rows[i][1], (Integer) rows[i][2], x + 12, y + 38 + i * step, w - 24);
    }

    private static String cell(Snapshot s, int port) {
        if (s.portOpen(port)) return "OPEN";
        return s.portCell(port) < 0 ? "EMPTY" : s.portFuel(port) + " %";
    }

    private static void lasers(TabletPaint p, Snapshot s, PlantView v, int y) {
        p.block("COMBUSTION LASERS", LEFT, y, WIDE, 662);
        p.rect(LEFT + 2, y + 26, WIDE - 4, 24, HDR);
        int[] xs = {24, 106, 160, 262, 366, 0, 0, 0};
        String[] heads = {"CBL", "POS", "STATE", "BREAKERS", "PRESSURE"};
        for (int i = 0; i < heads.length; i++) p.text(heads[i], xs[i], y + 32, 12, LINE);
        p.right("%", 590, y + 32, 12, LINE);
        p.right("CELL A", 662, y + 32, 12, LINE);
        p.right("CELL B", 736, y + 32, 12, LINE);
        int breakers = (int) v.get(PlantValue.BREAKER_BITS);
        int top = 0;
        int purging = 0;
        int closed = 0;
        for (int i = 0; i < 8; i++) {
            int ry = y + 52 + i * 75;
            String st = MonitorScreens.cblState(s, i);
            double pr = s.cbl()[i];
            boolean shut = (breakers & 1 << i) != 0 || v.mode() == 3;
            if (shut) closed++;
            if (s.cblPurging(i)) purging++;
            if (pr > s.cbl()[top]) top = i;
            p.text("CBL-" + (i + 1), xs[0], ry + 28, 18, TX);
            p.text(CODES[i], xs[1], ry + 28, 18, DIM2);
            p.stat(st.equals("OVERPRESSURE") ? "HIGH" : st, xs[2] + 88, ry + 25, st.equals("FIRING") ? OK : st.equals("TRIPPED") ? AL : st.equals("OFF") ? DIM : WARN);
            p.text(shut ? "CLOSED" : "OPEN", xs[3], ry + 28, 16, shut ? OK : WARN);
            p.bar(xs[4], ry + 28, 180, pr / 100, 18, pr >= 60 ? WARN : OK, 0.8);
            p.right(n0(pr), 590, ry + 28, 18, pr >= 60 ? WARN : TX);
            p.right(cell(s, 2 * i), 662, ry + 28, 16, s.portOpen(2 * i) ? AL : TX);
            p.right(cell(s, 2 * i + 1), 736, ry + 28, 16, s.portOpen(2 * i + 1) ? AL : TX);
            p.rect(LEFT + 2, ry + 74, WIDE - 4, 1, LINE_DIM);
        }
        p.block("ALL EIGHT", SIDE, y, SIDE_W, 662);
        p.field("LASER POWER  XC-121", SIDE + 12, y + 52, SIDE_W - 24, 54, n0(v.get(PlantValue.LASER_POWER)), "%", 0, 28);
        p.field("CHOP  VI-124", SIDE + 12, y + 132, SIDE_W - 24, 54, n0(v.get(PlantValue.CHOP)), "%", 0, 28);
        boolean catalysts = v.is(PlantFlag.CATALYSTS);
        Object[][] rows = {{"LOWEST SETTING", v.mode() == 3 ? "15 %" : "0 %", FV}, {"CATALYSTS", catalysts ? "ONLINE" : "OFFLINE", catalysts ? OK : AL},
                {"CELLS", cells(s), FV}, {"HIGHEST PRESSURE", "CBL-" + (top + 1), s.cbl()[top] >= 60 ? WARN : FV},
                {"PURGING", purging == 0 ? "NONE" : String.valueOf(purging), purging == 0 ? DIM2 : WARN}, {"BREAKERS", closed + " / 8", closed == 8 ? OK : WARN}};
        for (int i = 0; i < rows.length; i++) p.row((String) rows[i][0], (String) rows[i][1], (Integer) rows[i][2], SIDE + 12, y + 216 + i * 58, SIDE_W - 24);
    }

    private static String cells(Snapshot s) {
        int first = -1;
        for (int i = 0; i < 16; i++) {
            int k = s.portCell(i);
            if (k < 0) continue;
            if (first >= 0 && first != k) return "MIXED";
            first = k;
        }
        return first < 0 ? "NONE" : CellType.values()[first].display.toUpperCase(Locale.ROOT);
    }

    private static void coolant(TabletPaint p, PlantView v, int y) {
        int w = (1046 - 36) / 4;
        boolean late = v.is(PlantFlag.MASS_ONLINE);
        double receiver = v.get(PlantValue.RECEIVER_KPA);
        double drum = v.get(PlantValue.DRUM_KPA);
        double gst = v.get(PlantValue.GST_LEVEL);
        double loop = v.get(PlantValue.LOOP_GAS);
        pair(p, LEFT, y, w, "CHAMBER", "PRESSURE  PI-102", n0(v.get(PlantValue.CHAMBER_KPA)), "KPA", over(v.get(PlantValue.CHAMBER_KPA), 7000, 7600),
                "PLASMA  TI-103", n0(v.get(PlantValue.PLASMA_K)), "K", over(v.get(PlantValue.PLASMA_K), 4300, 4500));
        pair(p, LEFT + w + 12, y, w, "RECEIVER", "PRESSURE  PI-311", n0(receiver), "KPA", receiver > 2200 ? 2 : late && receiver < 700 ? 1 : 0,
                "RETURN GAS  TI-312", n0(v.get(PlantValue.RECEIVER_K)), "K", over(v.get(PlantValue.RECEIVER_K), 950, 1050));
        pair(p, LEFT + 2 * (w + 12), y, w, "DRUM", "PRESSURE  PI-321", n0(drum), "KPA", drum > 3600 ? 2 : late && drum < 1900 ? 1 : 0,
                "TEMPERATURE  TI-322", n0(v.get(PlantValue.DRUM_K)), "K", over(v.get(PlantValue.DRUM_K), 950, 1050));
        pair(p, LEFT + 3 * (w + 12), y, w, "GAS STORAGE TANK", "LEVEL  LI-331", n0(gst), "%", gst > 95 ? 2 : gst < 20 ? 1 : 0,
                "GAS IN LOOP  LI-332", n0(loop), "%", loop < 85 ? 2 : loop > 110 ? 1 : 0);
        int half = 517;
        int rx = LEFT + half + 12;
        int y2 = y + 210;
        p.block("COMPRESSORS", LEFT, y2, half, 240);
        String[] names = {"LP COMP. A", "LP COMP. B", "HP COMP. A", "HP COMP. B"};
        for (int i = 0; i < 4; i++) machine(p, LEFT, y2 + 30 + i * 52, half, names[i], i, v);
        p.block("SALT PUMPS", rx, y2, half, 240);
        for (int i = 0; i < 6; i++) machine(p, rx, y2 + 26 + i * 35, half, "P-" + (i < 3 ? 101 + i : 198 + i), 4 + i, v);
        tank(p, LEFT, y2 + 252, half, "COLD TANK", "LEVEL  LI-341", v.get(PlantValue.COLD_LEVEL), v.get(PlantValue.COLD_K));
        tank(p, rx, y2 + 252, half, "HOT TANK", "LEVEL  LI-342", v.get(PlantValue.HOT_LEVEL), v.get(PlantValue.HOT_K));
    }

    private static void pair(TabletPaint p, int x, int y, int w, String title, String a, String av, String au, int as, String b, String bv, String bu, int bs) {
        p.block(title, x, y, w, 198);
        p.field(a, x + 10, y + 52, w - 20, 50, av, au, as, 26);
        p.field(b, x + 10, y + 132, w - 20, 50, bv, bu, bs, 26);
    }

    private static void machine(TabletPaint p, int x, int y, int w, String name, int index, PlantView v) {
        boolean run = PlantFlag.values()[PlantFlag.LP_A_RUN.ordinal() + index].in(v.flags());
        double speed = v.values()[PlantValue.LP_A.ordinal() + index];
        p.text(name, x + 14, y + 9, 16, TX);
        p.stat(run ? "RUN" : "STOP", x + 246, y + 6, run ? OK : AL);
        p.bar(x + 262, y + 9, 160, speed / 100, 16, WATER, -1);
        p.right(n0(speed) + " %", x + w - 14, y + 9, 16, run ? TX : DIM2);
    }

    private static void tank(TabletPaint p, int x, int y, int w, String title, String label, double level, double kelvin) {
        p.block(title, x, y, w, 200);
        p.field(label, x + 12, y + 52, w - 24, 54, n0(level), "%", level < 20 ? 2 : level > 80 ? 1 : 0, 30);
        p.bar(x + 12, y + 122, w - 24, level / 100, 24, level < 20 ? AL : WATER, 0.2);
        p.row("TEMPERATURE", n0(kelvin) + " K", kelvin < 745 || kelvin > 1500 ? AL : FV, x + 12, y + 156, w - 24);
    }

    private static void protection(TabletPaint p, Snapshot s, PlantView v, int y) {
        boolean lit = v.is(PlantFlag.CORE_LIT);
        boolean on = v.is(PlantFlag.PROTECTION) && v.is(PlantFlag.PROTECTION_POWER);
        double aprm = v.get(PlantValue.APRM);
        double average = v.get(PlantValue.APRM_AVERAGE);
        double limit = v.get(PlantValue.APRM_LIMIT);
        double back = Math.max(v.get(PlantValue.RECEIVER_K), v.get(PlantValue.DRUM_K));
        double core = v.get(PlantValue.CORE_KK);
        double period = v.get(PlantValue.PERIOD);
        p.block("TRIPS", LEFT, y, WIDE, 662);
        p.rect(LEFT + 2, y + 26, WIDE - 4, 24, HDR);
        p.text("TRIP", 24, y + 32, 12, LINE);
        p.right("NOW", 372, y + 32, 12, LINE);
        p.right("TRIPS AT", 492, y + 32, 12, LINE);
        p.text("STATE", 650, y + 32, 12, LINE);
        Object[][] q = {
                {"APRM HIGH", n0(aprm) + " %", "120 %", aprm / 150, 0.8, over(aprm, 115, 120), TripCause.APRM_HIGH},
                {"APRM BY GAS FLOW", n0(average) + " %", n0(limit) + " %", average / 150, limit / 150, lit ? over(average, limit - 5, limit) : 0, TripCause.APRM_FLOW},
                {"RETURN GAS", n0(back) + " K", "1,050 K", back / 1300, 0.81, over(back, 950, 1050), TripCause.RETURN_GAS},
                {"MRSA STRESS", s.stressErr() ? "ERR" : n0(s.stress()) + " %", "75 %", s.stress() / 100, 0.75, over(s.stress(), ReactorConstants.STRESS_HI, ReactorConstants.STRESS_TRIP), TripCause.STRESS},
                {"CORE TEMP.", kk(core) + " kK", "102,000 kK", core / 120_000, 0.85, over(core, 77_000, 102_000), TripCause.CORE_TEMP},
                {"PERIOD", period(v) + (periodUnit(v).isEmpty() ? "" : " S"), "15 S", lit ? Math.min(1, period / 150) : 0, 0.1, lit && v.is(PlantFlag.PERIOD_ARMED) ? under(period, 30, 15) : 0, TripCause.PERIOD}};
        for (int i = 0; i < q.length; i++) {
            int ry = y + 52 + i * 100;
            boolean first = v.trip() == q[i][6];
            boolean near = !first && (Integer) q[i][5] > 0;
            p.text((String) q[i][0], 24, ry + 40, 17, TX);
            p.right((String) q[i][1], 372, ry + 38, 19, first ? AL : near ? WARN : TX);
            p.right((String) q[i][2], 492, ry + 40, 15, WARN);
            p.bar(504, ry + 40, 136, (Double) q[i][3], 16, first ? AL : near ? WARN : OK, (Double) q[i][4]);
            p.stat(first ? "TRIP" : !on ? "OFF" : near ? "NEAR" : "NORMAL", 738, ry + 36, first ? AL : !on ? DIM : near ? WARN : OK);
            p.rect(LEFT + 2, ry + 99, WIDE - 4, 1, LINE_DIM);
        }
        p.block("PROTECTION", SIDE, y, SIDE_W, 662);
        p.field("STATE  XI-401", SIDE + 12, y + 52, SIDE_W - 24, 92, on ? "ON" : v.is(PlantFlag.PROTECTION) ? "NO POWER" : "OFF", "", on ? 3 : 2, on ? 50 : 34);
        String state = state(s, v);
        boolean trip = v.is(PlantFlag.TRIPPED);
        boolean catalysts = v.is(PlantFlag.CATALYSTS);
        double out = v.get(PlantValue.CORE_OUT_IN);
        boolean live = v.is(PlantFlag.BUS_ESSENTIAL);
        double battery = v.get(PlantValue.BATTERY);
        Object[][] rows = {{"REACTOR", state, stateInk(state)}, {"FIRST TRIP", v.trip().label, trip ? WARN : DIM2}, {"CATALYSTS", catalysts ? "ONLINE" : "OFFLINE", catalysts ? OK : AL},
                {"FUEL IN CORE", v.get(PlantValue.CORE_FUEL) < 0 ? "ERR" : n0(v.get(PlantValue.CORE_FUEL)) + " %", FV}, {"CORE OUT IN", out < 0 ? "---" : clock((int) out), FV},
                {"ESSENTIAL BUS", live ? "LIVE" : "DEAD", live ? OK : AL}, {"BATTERY", n0(battery) + " %", battery < 30 ? AL : OK}};
        for (int i = 0; i < rows.length; i++) p.row((String) rows[i][0], (String) rows[i][1], (Integer) rows[i][2], SIDE + 12, y + 180 + i * 66, SIDE_W - 24);
    }

    private static void power(TabletPaint p, Snapshot s, PlantView v, int y) {
        int fw = 361;
        int rx = LEFT + fw + 12;
        boolean tripped = v.is(PlantFlag.MASS_TRIPPED);
        p.field("NET OUTPUT  JI-202", LEFT, y + 20, fw, 92, num(v.get(PlantValue.NET_MW)), "MW", 0, 50);
        p.field("MASS  XI-501", rx, y + 20, fw, 92, mass(v), "", tripped ? 2 : v.is(PlantFlag.MASS_ONLINE) ? 3 : 0, 40);
        list(p, "MASS", LEFT, y + 124, fw + 12 + fw, 216, 44, new Object[][]{
                {"WALL", n0(v.get(PlantValue.WALL)) + " K", FV}, {"LINING", n0(v.get(PlantValue.LINING)) + " K", FV},
                {"MAGNETS", n0(v.get(PlantValue.MAGNET)) + " K", FV}, {"STATE", mass(v), massInk(v)}});
        p.block("BUSES", LEFT, y + 352, fw, 310);
        String[] buses = {"BUS A", "BUS B", "SAFETY BUS", "ESSENTIAL BUS", "FACILITY BUS"};
        boolean battery = v.is(PlantFlag.ON_BATTERY);
        for (int i = 0; i < 5; i++) {
            int ry = y + 384 + i * 54;
            boolean live = PlantFlag.values()[PlantFlag.BUS_A.ordinal() + i].in(v.flags());
            boolean bat = live && battery && i >= 3;
            p.text(buses[i], LEFT + 12, ry + 14, 16, TX);
            p.text(i < 2 ? "10 KV" : "0.4 KV", LEFT + 178, ry + 16, 13, DIM2);
            p.stat(bat ? "BATTERY" : live ? "LIVE" : "DEAD", LEFT + fw - 12, ry + 11, bat ? WARN : live ? OK : AL);
            p.rect(LEFT + 2, ry + 48, fw - 4, 1, LINE_DIM);
        }
        boolean transformer = v.is(PlantFlag.TRANSFORMER);
        boolean generators = v.is(PlantFlag.GENERATORS);
        boolean starting = v.is(PlantFlag.GENERATORS_RUNNING);
        boolean offsite = v.is(PlantFlag.OFFSITE);
        double load = v.get(PlantValue.TRANSFORMER_LOAD);
        list(p, "SOURCES", rx, y + 352, fw, 310, 54, new Object[][]{
                {"STARTUP XFMR", transformer ? "READY" : v.is(PlantFlag.TRANSFORMER_TRIPPED) ? "TRIPPED" : "DEAD", transformer ? OK : AL},
                {"XFMR LOAD", n0(load) + " %", ink(over(load, 90, 100))},
                {"GENERATORS", generators ? "RUNNING" : starting ? "STARTING" : "STANDBY", generators ? OK : starting ? WARN : DIM2},
                {"OUTSIDE GRID", offsite ? "LIVE" : "DEAD", offsite ? OK : AL}, {"BATTERY", n0(v.get(PlantValue.BATTERY)) + " %", battery ? WARN : OK}});
        double demand = v.get(PlantValue.DEMAND_MW);
        list(p, "GRID DEMAND", SIDE, y, SIDE_W, 130, 44, new Object[][]{{"DEMAND", demand > 0 ? n0(demand) + " MW" : "---", FV},
                {"STATUS", demand <= 0 ? "---" : s.meetingDemand() ? "MET" : "NOT MET", demand <= 0 ? DIM2 : s.meetingDemand() ? OK : AL}});
        boolean live = v.is(PlantFlag.BUS_FACILITY);
        Object[][] rows = new Object[7][];
        for (int i = 0; i < 7; i++) {
            boolean closed = v.get(PlantControl.BREAKER_52F2.plus(i)) == 1;
            rows[i] = new Object[]{SECTORS[i], !live ? "DEAD" : closed ? "ON" : "CUT", !live ? AL : closed ? OK : WARN};
        }
        list(p, "DEPARTMENTS", SIDE, y + 142, SIDE_W, 520, 66, rows);
    }
}
