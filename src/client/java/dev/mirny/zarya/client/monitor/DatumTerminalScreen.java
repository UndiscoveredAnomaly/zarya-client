package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.block.MiniMonitorVariant;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.Phase;
import dev.mirny.zarya.common.ReactorTemps;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

final class DatumTerminalScreen {
    private static final float MARGIN = 8;
    private static final float READOUT = 0.85F;
    private static final float TOP = 8;

    private static final double FREEZE_HOLD = 2.5;

    private DatumTerminalScreen() {
    }

    static void draw(Canvas c, MiniMonitorVariant variant, Snapshot s, float time, double p4Age) {
        int w = variant.faceWidth();
        int h = variant.faceHeight();
        if (s.outcome() == Outcome.KABOOM.ordinal()) {
            c.layer(0);
            c.rect(0, 0, w, h, MonitorScreens.OFF);
            return;
        }
        c.layer(0);
        c.rect(0, 0, w, h, TerminalText.BG);
        if (s.meltdown() == Meltdown.P4.ordinal() && p4Age >= 0) {
            p4(c, variant, w, h, time, p4Age);
        } else {
            live(c, w, s, time);
        }
    }

    private static void live(Canvas c, int w, Snapshot s, float time) {
        float x = MARGIN;
        float header = Fastfetch.draw(c, x, TOP, w - 2 * MARGIN, 0.62F);
        float origin = TOP + header + 10;
        float scale = READOUT;
        int row = 0;

        String phase = Phase.values()[s.phase()].name();
        String mode = Mode.values()[s.mode()].name();
        float peak = 0;
        for (double pressure : s.cbl()) peak = (float) Math.max(peak, pressure);

        table(c, row++, x, origin, scale, "PHASE", phase, TerminalText.LABEL, "MODE", mode, TerminalText.WHITE);
        table(c, row++, x, origin, scale, "UPTIME", RackScreen.uptime(time, 0), TerminalText.LABEL, null, null, 0);
        float coreW = TerminalText.column(43, x, scale) - TerminalText.column(14, x, scale);
        ReactorTemps.Text core = ReactorTemps.format(s.temp(),
                (v, u) -> c.textWidth(v + " " + u, scale) <= coreW);
        table(c, row++, x, origin, scale, "CORE", core.label(), tempColour(s.temp()),
                "PRESSURE", String.format(Locale.ROOT, "%,.0f KPA", s.pressure()), TerminalText.WHITE);
        table(c, row++, x, origin, scale, "STRESS", String.format(Locale.ROOT, "%.0f %%", s.stress()), stressColour(s.stress()),
                "INTEGRITY", String.format(Locale.ROOT, "%.0f %%", s.integrity()), TerminalText.WHITE);
        table(c, row++, x, origin, scale, "FUEL", Double.isNaN(s.fuel()) ? "ERR" : String.format(Locale.ROOT, "%.0f %%", s.fuel()),
                Double.isNaN(s.fuel()) || s.fuel() < 20 ? TerminalText.AMBER : TerminalText.GREEN,
                "COOLANT", String.format(Locale.ROOT, "%.0f %%", s.coolant()), TerminalText.WHITE);
        String mass = String.format(Locale.ROOT, "R1 %.0f%%  R2 %.0f%%", s.massLevel()[0], s.massLevel()[1]);
        table(c, row++, x, origin, scale, "M.A.S.S.", mass, TerminalText.WHITE,
                "OUTPUT", String.format(Locale.ROOT, "%.0f MW", s.powerMw()), TerminalText.WHITE);
        float y = TerminalText.line(row, origin, scale);
        c.text("CBL", TerminalText.column(0, x, scale), y, scale, TerminalText.LABEL);
        c.text(cbl(s), TerminalText.column(14, x, scale), y, scale,
                peak >= 80 ? TerminalText.RED : peak >= 60 ? TerminalText.AMBER : TerminalText.GREEN);
        row++;
        table(c, row++, x, origin, scale, "RCMS", s.rcmsLinked() ? "LINKED" : "SEVERED",
                s.rcmsLinked() ? TerminalText.GREEN : TerminalText.RED,
                "MONITORS", monitorState(s), TerminalText.WHITE);
    }

    private static void table(Canvas c, int row, float x, float origin, float scale, String l0, String v0, int c0,
                              String l1, String v1, int c1) {
        float y = TerminalText.line(row, origin, scale);
        c.text(l0, TerminalText.column(0, x, scale), y, scale, TerminalText.LABEL);
        c.text(v0, TerminalText.column(14, x, scale), y, scale, c0);
        if (l1 != null) {
            c.text(l1, TerminalText.column(44, x, scale), y, scale, TerminalText.LABEL);
            c.text(v1, TerminalText.column(58, x, scale), y, scale, c1);
        }
    }

    private static void p4(Canvas c, MiniMonitorVariant variant, int w, int h, float time, double age) {
        TerminalLog.Entry[] log = TerminalLog.session();
        double freezeAt = TerminalLog.lastTime();
        if (age >= freezeAt + FREEZE_HOLD) {
            double bsodAge = MiniBsod.crash(variant.size()) + (age - freezeAt - FREEZE_HOLD);
            MiniBsod.draw(c, variant.size(), w, h, bsodAge);
            return;
        }
        float scale = 0.6F;
        float x = MARGIN;
        float y0 = TOP;
        int rows = TerminalText.lines(h - y0 - 4, scale);
        int shown = 0;
        for (TerminalLog.Entry entry : log) {
            if (entry.at() <= age) shown++;
        }
        int first = Math.max(0, shown - rows);
        for (int i = first; i < shown; i++) {
            String text = log[i].text();
            TerminalText.logLine(c, text, x, TerminalText.line(i - first, y0, scale), scale);
        }
        if (age < freezeAt) cursor(c, x, shown - first, y0, scale, time);
    }

    private static void cursor(Canvas c, float x, int row, float origin, float scale, float time) {
        if (((int) (time * 2)) % 2 == 0) return;
        c.rect(x, TerminalText.line(row, origin, scale) + 1, 5, 7 * scale / 0.75F, TerminalText.TEXT);
    }

    private static String cbl(Snapshot s) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.cblLevel().length; i++) {
            if (i > 0) out.append(' ');
            out.append(String.format(Locale.ROOT, "%.0f", s.cblLevel()[i]));
        }
        return out.toString();
    }

    private static String monitorState(Snapshot s) {
        return switch (s.monitorState()) {
            case Snapshot.MONITORS_ON -> "ON";
            case Snapshot.MONITORS_OFF -> "OFF";
            case Snapshot.MONITORS_BLANK -> "BLANK";
            case Snapshot.MONITORS_EMERGENCY -> "EMERGENCY";
            case Snapshot.MONITORS_BSOD -> "CRASHED";
            case Snapshot.MONITORS_PURGE -> "PURGE";
            default -> "UNKNOWN";
        };
    }

    private static int tempColour(double temp) {
        if (temp >= ReactorTemps.HIGH_K) return TerminalText.RED;
        if (temp >= ReactorTemps.LOW_K) return TerminalText.AMBER;
        return TerminalText.GREEN;
    }

    private static int stressColour(double stress) {
        if (stress >= 75) return TerminalText.RED;
        if (stress >= 40) return TerminalText.AMBER;
        return TerminalText.GREEN;
    }
}
