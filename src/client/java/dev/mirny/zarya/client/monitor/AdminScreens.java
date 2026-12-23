package dev.mirny.zarya.client.monitor;

import java.util.List;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.BG;
import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.DIM;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER_TEXT;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.H;
import static dev.mirny.zarya.client.monitor.MonitorScreens.LED_ON;
import static dev.mirny.zarya.client.monitor.MonitorScreens.OFF;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;
import static dev.mirny.zarya.client.monitor.MonitorScreens.W;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;

import dev.mirny.zarya.block.MonitorKind;
import dev.mirny.zarya.common.AdminView;
import dev.mirny.zarya.common.AlertCode;
import dev.mirny.zarya.common.Grid;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.Phase;
import dev.mirny.zarya.common.QpuHealth;
import dev.mirny.zarya.common.Snapshot;
import dev.mirny.zarya.common.ReactorTemps;
import dev.mirny.zarya.common.Upgrade;
import java.util.Locale;

public final class AdminScreens {
    private AdminScreens() {
    }

    public static void draw(Canvas raw, MonitorKind kind, Snapshot s, AdminView v, double shiftTime, float time) {
        if (!s.powerOn()) {
            raw.layer(0);
            raw.rect(0, 0, W, H, OFF);
            return;
        }
        Canvas c = Op.hi(raw, Op.MONITOR_SCALE);
        float w = W * Op.MONITOR_SCALE;
        float h = H * Op.MONITOR_SCALE;
        c.layer(0);
        c.rect(0, 0, w, h, Op.BG);
        switch (kind) {
            case SHIFT_STATUS -> shift(c, w, h, s, v, shiftTime);
            case UPGRADE_SHOP -> shop(c, w, h, v);
            case FACILITY_STATUS -> facility(c, w, h, s, v);
            default -> {
            }
        }
    }

    private static void header(Canvas c, float w, String title) {
        c.rect(0, 0, w, 52, Op.HDR);
        Op.hline(c, 0, w, 52, 1.5F, Op.LINE);
        float px = Op.fit(c, title, 29, 380);
        Op.t(c, title, 16, 26 + px * 0.36F, px, Op.TX);
    }

    private static void footer(Canvas c, float w, float h, String text, float px) {
        c.rect(0, h - 34, w, 34, Op.HDR);
        Op.hline(c, 0, w, h - 34, 1.5F, Op.LINE);
        Op.t(c, text, 16, h - 10, Op.fit(c, text, px, w - 32), Op.DIM2);
    }

    private static String mwh(double v) {
        return String.format(Locale.ROOT, "%,.0f MWH", v);
    }

    private static String code(int value) {
        return value > 0 ? String.valueOf(value) : "----";
    }

    private static void shift(Canvas c, float w, float h, Snapshot s, AdminView v, double shiftTime) {
        header(c, w, "SHIFT STATUS");
        Op.tr(c, "SHIFT " + AdminView.number(v.shift()), w - 16, 37, 31, Op.TX);

        Op.blk(c, 14, 62, 605, 316, "SHIFT CLOCK", 26);
        Op.t(c, "SHIFT TIME", 30, 162, 32, Op.TX);
        Op.tr(c, AdminView.clock(shiftTime), 603, 168, 80, Op.FV);
        Op.row(c, 30, 218, 573, "QUOTA", mwh(v.quota()), Op.TX, 34);
        Op.row(c, 30, 262, 573, "DELIVERED", mwh(v.delivered()), Op.WATER, 34);
        Op.lbar(c, 30, 282, 573, 26, v.quota() > 0 ? v.delivered() / v.quota() : 0, Op.WATER, -1, 44);
        String pace = v.quota() <= 0 ? "WAITING" : v.delivered() >= v.quota() * 1.05 ? "AHEAD"
                : v.delivered() >= v.quota() * 0.95 ? "ON TARGET" : "BEHIND";
        Op.row(c, 30, 352, 573, "PACE", pace, v.quota() <= 0 ? Op.DIM2 : pace.equals("BEHIND") ? Op.WARN : Op.OK, 36);

        Op.blk(c, 14, 386, 605, 326, "GRID DEMAND", 26);
        boolean demand = v.demandMw() > 0;
        String[][] rows = {
                {"DEMAND (MINIMUM)", demand ? String.format(Locale.ROOT, "%,.0f MW", v.demandMw()) : "NONE"},
                {"NET OUTPUT", String.format(Locale.ROOT, "%,.0f MW", s.powerMw())},
                {"STATUS", !demand ? "--" : s.meetingDemand() ? "MET" : "NOT MET"},
                {"PERIOD", v.period() >= 0 && demand ? String.valueOf(v.period() + 1) : "--"},
                {"NEXT CHANGE", demand ? AdminView.clock(v.demandLeft()).substring(2) : "--"}};
        int[] cols = {Op.TX, Op.WATER, !demand ? Op.DIM2 : s.meetingDemand() ? Op.OK : Op.AL, Op.TX, Op.TX};
        for (int i = 0; i < rows.length; i++) Op.row(c, 30, 462 + i * 55, 573, rows[i][0], rows[i][1], cols[i], 34);

        Op.tile(c, 629, 66, 605, 132, new Op.F("BUDGET", Upgrade.money(v.budget()), "", 0, Op.WARN), null, 32, 74, 0);

        Op.blk(c, 629, 212, 605, 500, "ACCESS CODES", 26);
        String[] names = {"STARTUP", "MAINTENANCE", "SHUTDOWN"};
        int[] codes = {v.startupCode(), v.maintenanceCode(), v.shutdownCode()};
        for (int i = 0; i < 3; i++) {
            float m = 316 + i * 126;
            boolean on = codes[i] > 0;
            Op.t(c, names[i], 645, m - 4, 35, Op.TX);
            Op.t(c, on ? "ISSUED" : "NOT ACTIVE", 645, m + 32, 25, on ? Op.OK : Op.DIM2);
            Op.field(c, 968, m - 42, 250, 86, code(codes[i]), "", 0, on ? Op.FV : Op.DIM, 66);
        }
        Op.t(c, "CODES ARE TO BE ENTERED BY", 645, 668, 23, Op.DIM2);
        Op.t(c, "AUTHORIZED PERSONNEL ONLY", 645, 698, 23, Op.DIM2);
        footer(c, w, h, "ZARYA - ADMINISTRATION", 20);
    }

    private static int statusColor(Upgrade.Status st) {
        return switch (st) {
            case INSTALLED -> Op.OK;
            case AVAILABLE -> Op.TX;
            case LOCKED, UNAVAILABLE -> Op.DIM;
            case NEED -> Op.WARN;
        };
    }

    private static void shop(Canvas c, float w, float h, AdminView v) {
        header(c, w, "UPGRADE SHOP");
        if (v.closed()) {
            Op.tr(c, "SHIFT CLOSED", w - 16, 37, 31, Op.WARN);
        } else {
            float mw = Op.tr(c, Upgrade.money(v.budget()), w - 16, 38, 34, Op.WARN);
            Op.tr(c, "BUDGET", w - 34 - mw, 36, 24, Op.DIM2);
        }
        Upgrade[] all = Upgrade.values();
        float y0 = 60;
        float footerTop = h - 34;
        float rh = Math.min(44, (footerTop - y0 - 170) / all.length);
        float txt = Math.min(28, rh * 0.64F);
        for (int i = 0; i < all.length; i++) {
            Upgrade u = all[i];
            Upgrade.Status st = Upgrade.status(u, v.upgrades(), v.budget());
            float y = y0 + i * rh;
            boolean selected = i == v.cursor();
            int col = v.closed() ? Op.DIM : statusColor(st);
            float base = y + rh / 2 + txt * 0.28F;
            if (selected) {
                Op.box(c, 14, y, w - 28, rh - 4, Op.BTN_ON, Op.LINE, 1.5F);
                Op.t(c, ">", 26, base, txt, Op.WARN);
            }
            int nameCol = v.closed() ? Op.DIM : selected ? Op.WHITE : st == Upgrade.Status.INSTALLED ? Op.DIM2 : col == Op.DIM ? Op.DIM2 : Op.TX;
            Op.t(c, u.label, 52, base, Op.fit(c, u.label, txt, 620), nameCol);
            Op.tr(c, Upgrade.money(u.price), 850, base, txt, st == Upgrade.Status.NEED && !v.closed() ? Op.WARN : v.closed() ? Op.DIM : Op.FV);
            String text = switch (st) {
                case INSTALLED -> "INSTALLED";
                case AVAILABLE -> "AVAILABLE";
                case LOCKED -> "LOCKED";
                case UNAVAILABLE -> "UNAVAILABLE";
                case NEED -> "NEED " + Upgrade.money(u.price - v.budget());
            };
            Op.tr(c, text, w - 28, base, Op.fit(c, text, txt, w - 28 - 880), selected ? Op.WHITE : col == Op.DIM ? Op.DIM2 : col);
            Op.hline(c, 14, w - 14, y + rh - 1, 0.6F, Op.DIM);
        }
        float yb = y0 + all.length * rh + 6;
        float bh = footerTop - 10 - yb;
        Upgrade sel = Upgrade.at(v.cursor());
        Op.blk(c, 14, yb, w - 28, bh, sel.label, 26);
        boolean armed = v.armed() && !v.closed();
        float tx = 30;
        float room = armed ? w - 30 - 360 : w - 60;
        float px = 28;
        List<String> lines = MonitorBsod.wrap(c, sel.description, room, Op.sc(px));
        while (lines.size() > 2 && px > 18) {
            px -= 2;
            lines = MonitorBsod.wrap(c, sel.description, room, Op.sc(px));
        }
        float y = yb + 74;
        for (String line : lines) {
            if (y > yb + bh - 38) break;
            Op.t(c, line, tx, y, px, Op.TX);
            y += px * 1.3F;
        }
        String req = sel.requires != null ? "REQUIRES " + sel.requires.label + "." : "LASTS FOR THIS SHIFT ONLY.";
        Op.t(c, req, tx, yb + bh - 14, Op.fit(c, req, 23, room), Op.DIM2);
        if (armed) {
            Op.box(c, w - 344, yb + 52, 316, 52, Op.BTN, Op.WARN, 2);
            String confirm = "PRESS BUY AGAIN TO CONFIRM";
            float cpx = Op.fit(c, confirm, 22, 296);
            Op.tc(c, confirm, w - 186, yb + 78 + cpx * 0.36F, cpx, Op.WARN);
        }
        footer(c, w, h, "UP / DOWN  SELECT     BUY  PURCHASE (PRESS TWICE)", 22);
    }

    private static String reactorState(Snapshot s) {
        Mode mode = Mode.values()[s.mode()];
        if (mode == Mode.RUNNING) return Phase.values()[s.phase()].display;
        return mode.name();
    }

    private static int qpuColor(QpuHealth h) {
        return switch (h) {
            case NOMINAL, OKAY -> Op.OK;
            case DEGRADED -> Op.WARN;
            case CRITICAL, OFFLINE -> Op.AL;
        };
    }

    private static void card(Canvas c, float x, float y, float w, float h, String title, String[][] rows, int[] cols, float px) {
        Op.blk(c, x, y, w, h, title, 24);
        float rh = (h - 42) / rows.length;
        for (int k = 0; k < rows.length; k++) {
            Op.row(c, x + 12, y + 38 + rh * (k + 0.72F), w - 24, rows[k][0], rows[k][1], cols[k], px, Op.lamp(cols[k]));
        }
    }

    private static void facility(Canvas c, float w, float h, Snapshot s, AdminView v) {
        header(c, w, "FACILITY STATUS");
        Op.tr(c, "ADMINISTRATION", w - 16, 35, 25, Op.DIM2);
        AlertCode alert = s.alertCode();
        c.rect(14, 62, 510, 116, 0xFF000000 | alert.rgb());
        if (alert == AlertCode.EPSILON) Op.frame(c, 14, 62, 510, 116, 0xFF555555, 2);
        int ink = alert == AlertCode.EPSILON ? Op.WHITE : 0xFF102414;
        String word = "CODE " + alert.word();
        Op.tc(c, word, 269, 124, Op.fit(c, word, 66, 480), ink);
        Op.tc(c, alert.strip(), 269, 164, Op.fit(c, alert.strip(), 31, 480), ink);
        boolean lockdown = ScreenLogic.lockdown(s, dev.mirny.zarya.ClientState.p4Clock());
        boolean evacClosed = ScreenLogic.evacStage(s.evacAge(), s.evacDepartAt()) == ScreenLogic.EvacStage.CLOSED;
        Op.tile(c, 536, 62, 346, 116, new Op.F("LOCKDOWN", lockdown ? "ACTIVE" : "NONE", "", 0, lockdown ? Op.AL : Op.OK), null, 28, 46, 0);
        Op.tile(c, 888, 62, 346, 116, new Op.F(ScreenLogic.evacName(s.evacTransfer()), evacClosed ? "CLOSED" : "OPEN", "", 0,
                evacClosed ? Op.DIM2 : Op.AL), null, 28, 46, 0);

        Mode mode = Mode.values()[s.mode()];
        boolean live = mode != Mode.OFFLINE;
        float tempLabelW = Op.width(c, "TEMP", 27 * 0.9F);
        String tempValue = live ? Op.temp(c, s.temp(), 27, 376 - tempLabelW - 40).label() : "--";
        card(c, 14, 188, 400, 290, "REACTOR", new String[][]{
                {"STATE", reactorState(s)},
                {"TEMP", tempValue},
                {"OUTPUT", String.format(Locale.ROOT, "%,.0f MW", s.powerMw())},
                {"PRESSURE", live ? MonitorScreens.num(s.pressure()) + " KPA" : "--"},
                {"MRSA STRESS", s.stressErr() ? "ERR" : Op.pct(s.stress()) + " %"},
                {"FUEL", Op.pct(s.fuel()) + " %"}}, new int[]{mode == Mode.RUNNING ? Op.OK : Op.DIM2, Op.TX, Op.WATER,
                !live || MonitorScreens.pressureState(s.pressure()) == 0 ? Op.TX : Op.state(MonitorScreens.pressureState(s.pressure())),
                s.stressErr() ? Op.AL : Op.TX, s.fuel() < 20 ? Op.WARN : Op.TX}, 27);
        boolean gens = s.genRunning(0) || s.genRunning(1);
        card(c, 424, 188, 400, 290, "POWER", new String[][]{
                {"GRID", s.powerSource()},
                {"EXTERNAL", s.gridUp(Grid.EXTERNAL) ? "UP" : "DOWN"},
                {"GENERATORS", gens ? "RUNNING" : "STANDBY"},
                {"TRANSFORMER", v.transformerBroken() ? "BURNED OUT" : "OK"},
                {"MRSA CAPS", v.capacitors() + " / 4"},
                {"FUEL A / B", String.format(Locale.ROOT, "%.0f / %.0f %%", s.genFuelLevel(0) * 100, s.genFuelLevel(1) * 100)}},
                new int[]{s.powerOn() ? Op.OK : Op.AL, s.gridUp(Grid.EXTERNAL) ? Op.OK : Op.AL, gens ? Op.WARN : Op.DIM2,
                        v.transformerBroken() ? Op.AL : Op.OK, v.capacitors() == 4 ? Op.OK : Op.WARN, Op.TX}, 27);
        ScreenLogic.ChamberState chamber = ScreenLogic.chamberState(s);
        boolean monitors = s.monitorState() == Snapshot.MONITORS_ON;
        card(c, 834, 188, 400, 290, "SAFETY", new String[][]{
                {"CHAMBER", switch (chamber) {
                    case SAFE_TO_ENTER -> "SAFE";
                    case SUIT_REQUIRED -> "SUIT REQUIRED";
                    case DO_NOT_ENTER -> "DO NOT ENTER";
                }},
                {"COOLANT", "NOMINAL"},
                {"RESERVOIR", Op.pct(s.reservoir()) + " %"},
                {"MONITORS", monitors ? "ONLINE" : "OFFLINE"}},
                new int[]{chamber == ScreenLogic.ChamberState.SAFE_TO_ENTER ? Op.OK : chamber == ScreenLogic.ChamberState.SUIT_REQUIRED ? Op.WARN : Op.AL,
                        Op.OK, Op.TX, monitors ? Op.OK : Op.DIM2}, 29);
        String[][] qpu = new String[QpuHealth.UNITS + 2][];
        int[] qc = new int[QpuHealth.UNITS + 2];
        for (int i = 0; i < QpuHealth.UNITS; i++) {
            QpuHealth hq = s.qpuHealth(i);
            boolean pulled = s.qpuPulled(i);
            qpu[i] = new String[]{"QPU " + (i + 1), pulled ? "REMOVED" : hq.display};
            qc[i] = pulled ? Op.DIM2 : qpuColor(hq);
        }
        qpu[QpuHealth.UNITS] = new String[]{"RCMS LINK", s.rcmsLinked() ? "LINKED" : "DISCONNECTED"};
        qc[QpuHealth.UNITS] = s.rcmsLinked() ? Op.OK : Op.WARN;
        qpu[QpuHealth.UNITS + 1] = new String[]{"DATUM", "ONLINE"};
        qc[QpuHealth.UNITS + 1] = Op.OK;
        card(c, 14, 488, 605, 254, "MAINFRAME", qpu, qc, 29);
        card(c, 629, 488, 605, 254, "RECORD", new String[][]{
                {"SHIFT", AdminView.number(v.shift())},
                {"PURGES", String.valueOf(v.purges())},
                {"CODE SAVES", String.valueOf(v.codeSaves())},
                {"SINCE INCIDENT", AdminView.clock(v.sinceIncident())},
                {"CREW ON SITE", String.valueOf(v.crew())}}, new int[]{Op.TX, Op.TX, Op.TX, Op.TX, Op.TX}, 29);
    }
}
