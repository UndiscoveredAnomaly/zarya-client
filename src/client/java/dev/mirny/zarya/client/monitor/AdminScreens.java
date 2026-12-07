package dev.mirny.zarya.client.monitor;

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
import dev.mirny.zarya.common.ShiftRules;
import dev.mirny.zarya.common.Snapshot;
import dev.mirny.zarya.common.Upgrade;
import java.util.Locale;

public final class AdminScreens {
    private static final int PANEL = 0xFF0D1B28;
    private static final int EDGE = 0xFF2A3D4E;
    private static final int TRACK = 0xFF0B0805;
    private static final int BAR_FRAME = 0xFF7A5424;
    private static final int BAR_GRID = 0xFF241608;
    private static final int SELECT = 0xFF14354D;

    private AdminScreens() {
    }

    public static void draw(Canvas c, MonitorKind kind, Snapshot s, AdminView v, double timeLeft, float time) {
        if (!s.powerOn()) {
            c.layer(0);
            c.rect(0, 0, W, H, OFF);
            return;
        }
        c.layer(0);
        c.rect(0, 0, W, H, BG);
        c.layer(1);
        switch (kind) {
            case SHIFT_STATUS -> shift(c, s, v, timeLeft);
            case UPGRADE_SHOP -> shop(c, v);
            case FACILITY_STATUS -> facility(c, s, v);
            default -> {
            }
        }
        footer(c, kind == MonitorKind.UPGRADE_SHOP
                ? "UP / DOWN  SELECT     BUY  PURCHASE (PRESS TWICE)" : "ZARYA - ADMINISTRATION");
    }

    private static void footer(Canvas c, String text) {
        c.layer(1);
        c.rect(0, H - 22, W, 22, FOOTER);
        c.layer(2);
        c.text(text, 12, H - 17, 1.5F, FOOTER_TEXT);
        for (int i = 0; i < 3; i++) c.rect(W - 62 + i * 18, H - 17, 13, 10, LED_ON);
    }

    private static void title(Canvas c, String text) {
        c.layer(1);
        c.text(text, 16, 12, 3F, CYAN);
        c.rect(16, 40, c.textWidth(text, 3F) + 12, 3, CYAN);
    }

    private static void card(Canvas c, float x, float y, float w, float h, String head) {
        c.layer(1);
        c.rect(x, y, w, h, PANEL);
        frame(c, x, y, w, h);
        c.layer(2);
        c.text(head, x + 8, y + 6, 1.15F, GREY);
        c.rect(x + 8, y + 18, w - 16, 1, EDGE);
    }

    private static void frame(Canvas c, float x, float y, float w, float h) {
        c.rect(x, y, w, 1, EDGE);
        c.rect(x, y + h - 1, w, 1, EDGE);
        c.rect(x, y, 1, h, EDGE);
        c.rect(x + w - 1, y, 1, h, EDGE);
    }

    private static void row(Canvas c, float x0, float x1, float y, float scale, String label, String value, int color) {
        c.layer(2);
        c.text(label, x0, y, scale, WHITE);
        c.textRight(value, x1, y, scale, color);
    }

    private static void grey(Canvas c, float x0, float x1, float y, String label, String value, int color) {
        c.layer(2);
        c.text(label, x0, y, 1.15F, GREY);
        c.textRight(value, x1, y, 1.15F, color);
    }

    private static void bar(Canvas c, float x, float y, float w, float h, double fraction, int color) {
        c.layer(1);
        c.rect(x, y, w, h, TRACK);
        frame2(c, x, y, w, h);
        c.layer(2);
        c.rect(x + 2, y + 2, (float) ((w - 4) * Math.max(0, Math.min(1, fraction))), h - 4, color);
        c.layer(3);
        for (int i = 1; i < 20; i++) c.rect(x + 2 + (w - 4) * i / 20F, y + 2, 0.7F, h - 4, BAR_GRID);
    }

    private static void frame2(Canvas c, float x, float y, float w, float h) {
        c.rect(x, y, w, 1.4F, BAR_FRAME);
        c.rect(x, y + h - 1.4F, w, 1.4F, BAR_FRAME);
        c.rect(x, y, 1.4F, h, BAR_FRAME);
        c.rect(x + w - 1.4F, y, 1.4F, h, BAR_FRAME);
    }

    private static String mwh(double v) {
        return String.format(Locale.ROOT, "%,.0f MWh", v);
    }

    private static String code(int value) {
        return value > 0 ? String.valueOf(value) : "----";
    }

    private static void shift(Canvas c, Snapshot s, AdminView v, double timeLeft) {
        title(c, "SHIFT STATUS");
        c.layer(2);
        c.textRight("SHIFT " + AdminView.number(v.shift()), W - 16, 18, 2.2F, WHITE);

        card(c, 16, 56, 300, 150, "SHIFT CLOCK");
        c.layer(2);
        c.text("TIME LEFT", 26, 86, 1.3F, WHITE);
        c.textRight(AdminView.clock(timeLeft), 306, 80, 2.4F, WHITE);
        row(c, 26, 306, 116, 1.3F, "QUOTA", mwh(v.quota()), WHITE);
        row(c, 26, 306, 136, 1.3F, "DELIVERED", mwh(v.delivered()), CYAN);
        bar(c, 26, 156, 280, 16, v.quota() > 0 ? v.delivered() / v.quota() : 0, CYAN);
        double expected = v.quota() * v.elapsed() / ShiftRules.LENGTH;
        String pace = v.elapsed() <= 0 ? "WAITING" : v.delivered() >= expected * 1.05 ? "AHEAD"
                : v.delivered() >= expected * 0.95 ? "ON TARGET" : "BEHIND";
        row(c, 26, 306, 182, 1.3F, "PACE", pace, v.elapsed() <= 0 ? GREY : pace.equals("BEHIND") ? AMBER : GREEN);

        card(c, 16, 214, 300, 141, "GRID DEMAND");
        boolean demand = v.demandMw() > 0;
        row(c, 26, 306, 242, 1.3F, "DEMAND (MINIMUM)", demand ? String.format(Locale.ROOT, "%,.0f MW", v.demandMw()) : "NONE", WHITE);
        row(c, 26, 306, 262, 1.3F, "NET OUTPUT", String.format(Locale.ROOT, "%,.0f MW", s.powerMw()), CYAN);
        row(c, 26, 306, 282, 1.3F, "STATUS", !demand ? "--" : s.meetingDemand() ? "MET" : "NOT MET",
                !demand ? GREY : s.meetingDemand() ? GREEN : RED);
        row(c, 26, 306, 302, 1.3F, "PERIOD", v.period() >= 0 && demand ? (v.period() + 1) + " OF " + v.periods() : "--", WHITE);
        row(c, 26, 306, 322, 1.3F, "NEXT CHANGE", demand ? AdminView.clock(v.demandLeft()).substring(2) : "--", WHITE);

        card(c, 326, 56, 282, 68, "BUDGET");
        c.layer(2);
        c.textRight(Upgrade.money(v.budget()), 598, 82, 2.6F, AMBER);

        card(c, 326, 132, 282, 223, "ACCESS CODES");
        String[] names = {"STARTUP", "MAINTENANCE", "SHUTDOWN"};
        int[] codes = {v.startupCode(), v.maintenanceCode(), v.shutdownCode()};
        float y = 162;
        for (int i = 0; i < 3; i++) {
            c.layer(2);
            c.text(names[i], 336, y, 1.3F, WHITE);
            c.textRight(code(codes[i]), 598, y - 4, 2.2F, codes[i] > 0 ? WHITE : GREY);
            c.text(codes[i] > 0 ? "ISSUED" : "NOT ACTIVE", 336, y + 17, 1F, codes[i] > 0 ? DIM : GREY);
            y += 44;
        }
        c.rect(336, 300, 262, 1, EDGE);
        c.text("CODES ARE TO BE ENTERED BY", 336, 310, 1F, GREY);
        c.text("AUTHORIZED PERSONNEL ONLY", 336, 322, 1F, GREY);
    }

    private static int statusColor(Upgrade.Status st) {
        return switch (st) {
            case INSTALLED -> GREEN;
            case AVAILABLE -> WHITE;
            case LOCKED, UNAVAILABLE -> DIM;
            case NEED -> AMBER;
        };
    }

    private static void shop(Canvas c, AdminView v) {
        title(c, "UPGRADE SHOP");
        c.layer(2);
        if (v.closed()) {
            c.textRight("SHIFT CLOSED", W - 16, 12, 2.2F, AMBER);
        } else {
            c.text("BUDGET", 430, 10, 1.3F, GREY);
            c.textRight(Upgrade.money(v.budget()), W - 16, 6, 2.6F, AMBER);
        }
        float y0 = 52;
        float rh = 22;
        c.rect(16, y0 - 2, W - 32, 1, EDGE);
        Upgrade[] all = Upgrade.values();
        for (int i = 0; i < all.length; i++) {
            Upgrade u = all[i];
            Upgrade.Status st = Upgrade.status(u, v.upgrades(), v.budget());
            float y = y0 + i * rh;
            boolean selected = i == v.cursor();
            if (selected) {
                c.layer(1);
                c.rect(16, y, W - 32, rh - 2, SELECT);
                c.rect(16, y, 4, rh - 2, CYAN);
            }
            c.layer(2);
            int tc = v.closed() ? DIM : st == Upgrade.Status.INSTALLED ? GREY : statusColor(st) == DIM ? DIM : WHITE;
            if (selected) c.text(">", 24, y + 5, 1.3F, CYAN);
            c.text(u.label, 40, y + 5, 1.3F, tc);
            c.textRight(Upgrade.money(u.price), 470, y + 5, 1.3F, st == Upgrade.Status.NEED && !v.closed() ? AMBER : tc);
            String text = switch (st) {
                case INSTALLED -> "INSTALLED";
                case AVAILABLE -> "AVAILABLE";
                case LOCKED -> "LOCKED";
                case UNAVAILABLE -> "UNAVAILABLE";
                case NEED -> "NEED " + Upgrade.money(u.price - v.budget());
            };
            c.textRight(text, W - 26, y + 5, 1.3F, v.closed() ? DIM : statusColor(st));
        }
        float yb = y0 + all.length * rh + 4;
        c.rect(16, yb, W - 32, 1, EDGE);
        Upgrade sel = Upgrade.at(v.cursor());
        c.layer(2);
        c.text(sel.label, 16, yb + 8, 1.3F, CYAN);
        c.text(sel.description, 16, yb + 26, 1F, WHITE);
        if (sel.requires != null) c.text("REQUIRES " + sel.requires.label + ".", 16, yb + 40, 1F, GREY);
        else c.text("LASTS FOR THIS SHIFT ONLY.", 16, yb + 40, 1F, GREY);
        if (v.armed() && !v.closed()) c.textRight("PRESS BUY AGAIN TO CONFIRM", W - 16, yb + 8, 1.3F, AMBER);
    }

    private static String reactorState(Snapshot s) {
        Mode mode = Mode.values()[s.mode()];
        if (mode == Mode.RUNNING) return Phase.values()[s.phase()].display;
        return mode.name();
    }

    private static int qpuColor(QpuHealth h) {
        return switch (h) {
            case NOMINAL, OKAY -> GREEN;
            case DEGRADED -> AMBER;
            case CRITICAL, OFFLINE -> RED;
        };
    }

    private static void facility(Canvas c, Snapshot s, AdminView v) {
        title(c, "FACILITY STATUS");
        c.layer(2);
        c.textRight("ADMINISTRATION", W - 16, 18, 1.6F, GREY);
        float cw = 190;
        float ch = 138;
        float[] gx = {16, 217, 418};
        float[] gy = {56, 204};
        float x = gx[0];
        float y = gy[0];
        AlertCode alert = s.alertCode();
        card(c, x, y, cw, ch, "FACILITY CODE");
        c.layer(2);
        int rgb = 0xFF000000 | alert.rgb();
        c.rect(x + 12, y + 28, cw - 24, 48, rgb);
        int ink = alert == AlertCode.BLACK ? WHITE : 0xFF08121C;
        c.textCentered(alert.word(), x + cw / 2, y + 42, 3F, ink);
        c.textCentered(alert.strip(), x + cw / 2, y + 88, 1F, WHITE);
        boolean lockdown = ScreenLogic.lockdown(s, dev.mirny.zarya.ClientState.p4Clock());
        row(c, x + 10, x + cw - 10, y + 112, 1.2F, "LOCKDOWN", lockdown ? "ACTIVE" : "NONE", lockdown ? RED : GREEN);

        x = gx[1];
        card(c, x, y, cw, ch, "REACTOR");
        Mode mode = Mode.values()[s.mode()];
        boolean live = mode != Mode.OFFLINE;
        grey(c, x + 10, x + cw - 10, y + 28, "STATE", reactorState(s), mode == Mode.RUNNING ? GREEN : GREY);
        grey(c, x + 10, x + cw - 10, y + 45, "TEMP", live ? Snapshot.kelvin(s.temp()) : "--", WHITE);
        grey(c, x + 10, x + cw - 10, y + 62, "OUTPUT", String.format(Locale.ROOT, "%,.0f MW", s.powerMw()), CYAN);
        grey(c, x + 10, x + cw - 10, y + 79, "PRESSURE", live ? String.format(Locale.ROOT, "%,.0f KPA", s.pressure()) : "--", WHITE);
        grey(c, x + 10, x + cw - 10, y + 96, "MRSA STRESS", s.stressErr() ? "ERR" : String.format(Locale.ROOT, "%.0f %%", s.stress()), WHITE);
        grey(c, x + 10, x + cw - 10, y + 113, "FUEL", String.format(Locale.ROOT, "%.0f %%", s.fuel()), s.fuel() < 20 ? AMBER : WHITE);

        x = gx[2];
        card(c, x, y, cw, ch, "POWER");
        boolean gens = s.genRunning(0) || s.genRunning(1);
        grey(c, x + 10, x + cw - 10, y + 28, "GRID", s.powerSource(), s.powerOn() ? GREEN : RED);
        grey(c, x + 10, x + cw - 10, y + 45, "EXTERNAL", s.gridUp(Grid.EXTERNAL) ? "UP" : "DOWN", s.gridUp(Grid.EXTERNAL) ? GREEN : RED);
        grey(c, x + 10, x + cw - 10, y + 62, "GENERATORS", gens ? "RUNNING" : "STANDBY", gens ? AMBER : GREY);
        grey(c, x + 10, x + cw - 10, y + 79, "TRANSFORMER", v.transformerBroken() ? "BURNED OUT" : "OK", v.transformerBroken() ? RED : GREEN);
        grey(c, x + 10, x + cw - 10, y + 96, "MRSA CAPS", v.capacitors() + " / 4", v.capacitors() == 4 ? GREEN : AMBER);
        grey(c, x + 10, x + cw - 10, y + 113, "FUEL A / B", String.format(Locale.ROOT, "%.0f / %.0f %%",
                s.genFuelLevel(0) * 100, s.genFuelLevel(1) * 100), WHITE);

        x = gx[0];
        y = gy[1];
        card(c, x, y, cw, ch, "MAINFRAME");
        for (int i = 0; i < QpuHealth.UNITS; i++) {
            QpuHealth h = s.qpuHealth(i);
            boolean pulled = s.qpuPulled(i);
            grey(c, x + 10, x + cw - 10, y + 28 + i * 17, "QPU " + (i + 1), pulled ? "REMOVED" : h.display, pulled ? GREY : qpuColor(h));
        }
        grey(c, x + 10, x + cw - 10, y + 79, "RCMS LINK", s.rcmsLinked() ? "LINKED" : "DISCONNECTED", s.rcmsLinked() ? GREEN : AMBER);
        grey(c, x + 10, x + cw - 10, y + 96, "DATUM", "ONLINE", GREEN);

        x = gx[1];
        card(c, x, y, cw, ch, "SAFETY");
        ScreenLogic.ChamberState chamber = ScreenLogic.chamberState(s);
        ScreenLogic.EvacStage evac = ScreenLogic.evacStage(s.evacAge());
        boolean coolantFault = alert == AlertCode.CYAN;
        Meltdown meltdown = Meltdown.values()[s.meltdown()];
        grey(c, x + 10, x + cw - 10, y + 28, "EVACUATION", evac == ScreenLogic.EvacStage.CLOSED ? "CLOSED" : "OPEN",
                evac == ScreenLogic.EvacStage.CLOSED ? GREY : RED);
        grey(c, x + 10, x + cw - 10, y + 45, "CHAMBER", switch (chamber) {
            case SAFE_TO_ENTER -> "SAFE";
            case SUIT_REQUIRED -> "SUIT REQUIRED";
            case DO_NOT_ENTER -> "DO NOT ENTER";
        }, chamber == ScreenLogic.ChamberState.SAFE_TO_ENTER ? GREEN : chamber == ScreenLogic.ChamberState.SUIT_REQUIRED ? AMBER : RED);
        grey(c, x + 10, x + cw - 10, y + 62, "COOLANT", coolantFault ? "FAULT" : "NOMINAL", coolantFault ? AMBER : GREEN);
        grey(c, x + 10, x + cw - 10, y + 79, "RESERVOIR", String.format(Locale.ROOT, "%.0f %%", s.reservoir()), WHITE);
        grey(c, x + 10, x + cw - 10, y + 96, "MONITORS", s.monitorState() == Snapshot.MONITORS_ON ? "ONLINE" : "OFFLINE",
                s.monitorState() == Snapshot.MONITORS_ON ? GREEN : GREY);
        grey(c, x + 10, x + cw - 10, y + 113, "MELTDOWN", meltdown == Meltdown.NONE ? "NONE" : "PHASE " + meltdown.ordinal(),
                meltdown == Meltdown.NONE ? GREEN : RED);

        x = gx[2];
        card(c, x, y, cw, ch, "RECORD");
        grey(c, x + 10, x + cw - 10, y + 28, "SHIFT", AdminView.number(v.shift()), WHITE);
        grey(c, x + 10, x + cw - 10, y + 45, "PURGES", String.valueOf(v.purges()), WHITE);
        grey(c, x + 10, x + cw - 10, y + 62, "CODE SAVES", String.valueOf(v.codeSaves()), WHITE);
        grey(c, x + 10, x + cw - 10, y + 79, "SINCE INCIDENT", AdminView.clock(v.sinceIncident()), WHITE);
        grey(c, x + 10, x + cw - 10, y + 96, "CREW ON SITE", String.valueOf(v.crew()), WHITE);
    }
}
