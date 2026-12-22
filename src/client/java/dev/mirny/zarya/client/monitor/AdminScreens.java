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
import dev.mirny.zarya.common.Meltdown;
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
        c.rect(0, 0, w, 46, Op.HDR);
        Op.hline(c, 0, w, 46, 1.5F, Op.LINE);
        Op.t(c, title, 20, 32, 24, Op.TX);
    }

    private static void footer(Canvas c, float w, float h, String text) {
        c.rect(0, h - 34, w, 34, Op.HDR);
        Op.hline(c, 0, w, h - 34, 1.5F, Op.LINE);
        Op.t(c, text, 14, h - 12, 14, Op.DIM2);
    }

    private static String mwh(double v) {
        return String.format(Locale.ROOT, "%,.0f MWH", v);
    }

    private static String code(int value) {
        return value > 0 ? String.valueOf(value) : "----";
    }

    private static void shift(Canvas c, float w, float h, Snapshot s, AdminView v, double shiftTime) {
        header(c, w, "SHIFT STATUS");
        Op.tr(c, "SHIFT " + AdminView.number(v.shift()), w - 20, 34, 30, Op.TX);

        Op.blk(c, 24, 62, 590, 312, "SHIFT CLOCK");
        Op.t(c, "SHIFT TIME", 44, 142, 16, Op.DIM2);
        Op.tr(c, AdminView.clock(shiftTime), 594, 148, 72, Op.FV);
        Op.rowF(c, 44, 206, 550, "QUOTA", mwh(v.quota()), Op.TX, 22);
        Op.rowF(c, 44, 250, 550, "DELIVERED", mwh(v.delivered()), Op.WATER, 22);
        Op.lbar(c, 44, 272, 550, 22, v.quota() > 0 ? v.delivered() / v.quota() : 0, Op.WATER, -1, 44);
        String pace = v.quota() <= 0 ? "WAITING" : v.delivered() >= v.quota() * 1.05 ? "AHEAD"
                : v.delivered() >= v.quota() * 0.95 ? "ON TARGET" : "BEHIND";
        Op.rowF(c, 44, 340, 550, "PACE", pace, v.quota() <= 0 ? Op.DIM2 : pace.equals("BEHIND") ? Op.WARN : Op.OK, 24);

        Op.blk(c, 24, 388, 590, 308, "GRID DEMAND");
        boolean demand = v.demandMw() > 0;
        String[][] rows = {
                {"DEMAND (MINIMUM)", demand ? String.format(Locale.ROOT, "%,.0f MW", v.demandMw()) : "NONE"},
                {"NET OUTPUT", String.format(Locale.ROOT, "%,.0f MW", s.powerMw())},
                {"STATUS", !demand ? "--" : s.meetingDemand() ? "MET" : "NOT MET"},
                {"PERIOD", v.period() >= 0 && demand ? String.valueOf(v.period() + 1) : "--"},
                {"NEXT CHANGE", demand ? AdminView.clock(v.demandLeft()).substring(2) : "--"}};
        int[] cols = {Op.TX, Op.WATER, !demand ? Op.DIM2 : s.meetingDemand() ? Op.OK : Op.AL, Op.TX, Op.TX};
        for (int i = 0; i < rows.length; i++) Op.rowF(c, 44, 444 + i * 50, 550, rows[i][0], rows[i][1], cols[i], 24);

        Op.blk(c, 630, 62, 594, 150, "BUDGET");
        Op.tr(c, Upgrade.money(v.budget()), 1204, 164, 80, Op.WARN);

        Op.blk(c, 630, 226, 594, 470, "ACCESS CODES");
        String[] names = {"STARTUP", "MAINTENANCE", "SHUTDOWN"};
        int[] codes = {v.startupCode(), v.maintenanceCode(), v.shutdownCode()};
        for (int i = 0; i < 3; i++) {
            float y = 282 + i * 112;
            boolean on = codes[i] > 0;
            Op.t(c, names[i], 650, y, 20, Op.TX);
            Op.tr(c, code(codes[i]), 1204, y + 16, 68, on ? Op.FV : Op.DIM);
            Op.t(c, on ? "ISSUED" : "NOT ACTIVE", 650, y + 36, 15, on ? Op.DIM2 : Op.DIM);
            Op.hline(c, 650, 1204, y + 58, 1, Op.DIM);
        }
        Op.t(c, "CODES ARE TO BE ENTERED BY", 650, 640, 15, Op.DIM2);
        Op.t(c, "AUTHORIZED PERSONNEL ONLY", 650, 664, 15, Op.DIM2);
        footer(c, w, h, "ZARYA - ADMINISTRATION");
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
            Op.tr(c, "SHIFT CLOSED", w - 20, 34, 26, Op.WARN);
        } else {
            float mw = Op.tr(c, Upgrade.money(v.budget()), w - 20, 36, 30, Op.WARN);
            Op.tr(c, "BUDGET", w - 36 - mw, 34, 13, Op.DIM2);
        }
        Upgrade[] all = Upgrade.values();
        float y0 = 62;
        float footerTop = h - 34;
        float rh = Math.min(40, (footerTop - y0 - 150) / all.length);
        float txt = Math.min(19, rh * 0.53F);
        for (int i = 0; i < all.length; i++) {
            Upgrade u = all[i];
            Upgrade.Status st = Upgrade.status(u, v.upgrades(), v.budget());
            float y = y0 + i * rh;
            boolean selected = i == v.cursor();
            int col = v.closed() ? Op.DIM : statusColor(st);
            if (selected) {
                Op.box(c, 24, y, w - 48, rh - 4, Op.BTN_ON, Op.LINE, 1.5F);
                Op.t(c, ">", 36, y + rh / 2 + txt * 0.33F, txt, Op.WARN);
            }
            int nameCol = v.closed() ? Op.DIM : selected ? Op.WHITE : st == Upgrade.Status.INSTALLED ? Op.DIM2 : col == Op.DIM ? Op.DIM : Op.TX;
            float base = y + rh / 2 + txt * 0.33F;
            Op.t(c, u.label, 62, base, Op.fit(c, u.label, txt, 600), nameCol);
            Op.tr(c, Upgrade.money(u.price), 820, base, txt, st == Upgrade.Status.NEED && !v.closed() ? Op.WARN : v.closed() ? Op.DIM : Op.FV);
            String text = switch (st) {
                case INSTALLED -> "INSTALLED";
                case AVAILABLE -> "AVAILABLE";
                case LOCKED -> "LOCKED";
                case UNAVAILABLE -> "UNAVAILABLE";
                case NEED -> "NEED " + Upgrade.money(u.price - v.budget());
            };
            Op.tr(c, text, w - 40, base, Op.fit(c, text, txt * 0.85F, w - 40 - 850), col);
            Op.hline(c, 24, w - 24, y + rh - 3, 0.6F, Op.DIM);
        }
        float yb = y0 + all.length * rh + 8;
        float bh = footerTop - 12 - yb;
        Upgrade sel = Upgrade.at(v.cursor());
        Op.blk(c, 24, yb, w - 48, bh, sel.label);
        float tx = 40;
        float room = v.armed() && !v.closed() ? w - 48 - 340 : w - 80;
        List<String> lines = MonitorBsod.wrap(c, sel.description, room, Op.sc(16));
        float y = yb + 54;
        for (String line : lines) {
            if (y > yb + bh - 34) break;
            Op.t(c, line, tx, y, 16, Op.TX);
            y += 24;
        }
        String req = sel.requires != null ? "REQUIRES " + sel.requires.label + "." : "LASTS FOR THIS SHIFT ONLY.";
        Op.t(c, req, tx, Math.min(y + 4, yb + bh - 14), Op.fit(c, req, 14, room), Op.DIM2);
        if (v.armed() && !v.closed()) {
            Op.box(c, w - 330, yb + 38, 290, 40, Op.BTN, Op.WARN, 2);
            Op.tc(c, "PRESS BUY AGAIN TO CONFIRM", w - 185, yb + 64, Op.fit(c, "PRESS BUY AGAIN TO CONFIRM", 15, 270), Op.WARN);
        }
        footer(c, w, h, "UP / DOWN  SELECT     BUY  PURCHASE (PRESS TWICE)");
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

    private static void card(Canvas c, float x, float y, float w, float h, String title, String[][] rows, int[] cols) {
        Op.blk(c, x, y, w, h, title);
        float rh = (h - 40) / rows.length;
        for (int k = 0; k < rows.length; k++) {
            Op.rowL(c, x + 14, y + 26 + rh * (k + 0.7F), w - 28, rows[k][0], rows[k][1], cols[k], 21);
        }
    }

    private static void facility(Canvas c, float w, float h, Snapshot s, AdminView v) {
        header(c, w, "FACILITY STATUS");
        Op.tr(c, "ADMINISTRATION", w - 20, 32, 16, Op.DIM2);
        AlertCode alert = s.alertCode();
        c.rect(24, 62, 500, 110, 0xFF000000 | alert.rgb());
        if (alert == AlertCode.EPSILON) Op.frame(c, 24, 62, 500, 110, 0xFF555555, 2);
        int ink = alert == AlertCode.EPSILON ? Op.WHITE : 0xFF102414;
        String word = "CODE " + alert.word();
        Op.tc(c, word, 274, 120, Op.fit(c, word, 58, 470), ink);
        Op.tc(c, alert.strip(), 274, 154, Op.fit(c, alert.strip(), 18, 470), ink);
        boolean lockdown = ScreenLogic.lockdown(s, dev.mirny.zarya.ClientState.p4Clock());
        ScreenLogic.EvacStage evac = ScreenLogic.evacStage(s.evacAge(), s.evacDepartAt());
        Meltdown meltdown = Meltdown.values()[s.meltdown()];
        boolean evacClosed = evac == ScreenLogic.EvacStage.CLOSED;
        String[][] top = {{"LOCKDOWN", lockdown ? "ACTIVE" : "NONE"}, {ScreenLogic.evacName(s.evacTransfer()), evacClosed ? "CLOSED" : "OPEN"},
                {"MELTDOWN", meltdown == Meltdown.NONE ? "NONE" : "PHASE " + meltdown.ordinal()}};
        int[] topCol = {lockdown ? Op.AL : Op.OK, evacClosed ? Op.DIM2 : Op.AL, meltdown == Meltdown.NONE ? Op.OK : Op.AL};
        for (int i = 0; i < 3; i++) Op.bf(c, 540 + i * 228, 62, 216, 110, top[i][0], top[i][1], "", 0, topCol[i], 32);

        float cw = (w - 48 - 2 * 14) / 3;
        float y1 = 186;
        float h1 = 266;
        float y2 = 466;
        float h2 = h - y2 - 14;
        Mode mode = Mode.values()[s.mode()];
        boolean live = mode != Mode.OFFLINE;
        float tempLabelW = Op.width(c, "TEMP", Math.round(21 * 0.72F));
        String tempValue = live ? Op.temp(c, s.temp(), 21, cw - 28 - 40 - tempLabelW).label() : "--";
        card(c, 24, y1, cw, h1, "REACTOR", new String[][]{
                {"STATE", reactorState(s)},
                {"TEMP", tempValue},
                {"OUTPUT", String.format(Locale.ROOT, "%,.0f MW", s.powerMw())},
                {"PRESSURE", live ? MonitorScreens.num(s.pressure()) + " KPA" : "--"},
                {"MRSA STRESS", s.stressErr() ? "ERR" : Op.pct(s.stress()) + " %"},
                {"FUEL", Op.pct(s.fuel()) + " %"}}, new int[]{mode == Mode.RUNNING ? Op.OK : Op.DIM2, Op.TX, Op.WATER,
                !live || MonitorScreens.pressureState(s.pressure()) == 0 ? Op.TX : Op.state(MonitorScreens.pressureState(s.pressure())),
                s.stressErr() ? Op.AL : Op.TX, s.fuel() < 20 ? Op.WARN : Op.TX});
        boolean gens = s.genRunning(0) || s.genRunning(1);
        card(c, 24 + cw + 14, y1, cw, h1, "POWER", new String[][]{
                {"GRID", s.powerSource()},
                {"EXTERNAL", s.gridUp(Grid.EXTERNAL) ? "UP" : "DOWN"},
                {"GENERATORS", gens ? "RUNNING" : "STANDBY"},
                {"TRANSFORMER", v.transformerBroken() ? "BURNED OUT" : "OK"},
                {"MRSA CAPS", v.capacitors() + " / 4"},
                {"FUEL A / B", String.format(Locale.ROOT, "%.0f / %.0f %%", s.genFuelLevel(0) * 100, s.genFuelLevel(1) * 100)}},
                new int[]{s.powerOn() ? Op.OK : Op.AL, s.gridUp(Grid.EXTERNAL) ? Op.OK : Op.AL, gens ? Op.WARN : Op.DIM2,
                        v.transformerBroken() ? Op.AL : Op.OK, v.capacitors() == 4 ? Op.OK : Op.WARN, Op.TX});
        ScreenLogic.ChamberState chamber = ScreenLogic.chamberState(s);
        boolean monitors = s.monitorState() == Snapshot.MONITORS_ON;
        card(c, 24 + 2 * (cw + 14), y1, cw, h1, "SAFETY", new String[][]{
                {"CHAMBER", switch (chamber) {
                    case SAFE_TO_ENTER -> "SAFE";
                    case SUIT_REQUIRED -> "SUIT REQUIRED";
                    case DO_NOT_ENTER -> "DO NOT ENTER";
                }},
                {"COOLANT", "NOMINAL"},
                {"RESERVOIR", Op.pct(s.reservoir()) + " %"},
                {"MONITORS", monitors ? "ONLINE" : "OFFLINE"}},
                new int[]{chamber == ScreenLogic.ChamberState.SAFE_TO_ENTER ? Op.OK : chamber == ScreenLogic.ChamberState.SUIT_REQUIRED ? Op.WARN : Op.AL,
                        Op.OK, Op.TX, monitors ? Op.OK : Op.DIM2});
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
        float hw = (w - 48 - 14) / 2;
        card(c, 24, y2, hw, h2, "MAINFRAME", qpu, qc);
        card(c, 24 + hw + 14, y2, hw, h2, "RECORD", new String[][]{
                {"SHIFT", AdminView.number(v.shift())},
                {"PURGES", String.valueOf(v.purges())},
                {"CODE SAVES", String.valueOf(v.codeSaves())},
                {"SINCE INCIDENT", AdminView.clock(v.sinceIncident())},
                {"CREW ON SITE", String.valueOf(v.crew())}}, new int[]{Op.TX, Op.TX, Op.TX, Op.TX, Op.TX});
    }
}
