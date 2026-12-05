package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.BG;
import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.DIM;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER_TEXT;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.OFF;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;

import dev.mirny.zarya.block.MiniMonitorContent;
import dev.mirny.zarya.block.MiniMonitorVariant;
import dev.mirny.zarya.client.RackFire;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.panel.MainframeLive;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

public final class MainframeScreens {
    private static final float MARGIN = 12;
    private static final float TEXT = 1.1F;
    private static final float SMALL = 0.95F;

    private MainframeScreens() {
    }

    public static void draw(Canvas c, MiniMonitorVariant variant, Snapshot s, float time, float bootAge, double bsodAge,
                            double elapsed, long pos) {
        int w = variant.faceWidth();
        int h = variant.faceHeight();
        if (s.outcome() == Outcome.KABOOM.ordinal()) {
            c.layer(0);
            c.rect(0, 0, w, h, OFF);
            return;
        }
        if (MainframeReboot.active(s, bootAge)) {
            MainframeReboot.draw(c, s, bootAge, w, h, 1F);
            return;
        }
        if (s.meltdown() == Meltdown.P4.ordinal() && bsodAge >= 0
                && RackBsod.frame(pos, bsodAge) != MonitorBsod.Frame.EMERGENCY) {
            RackBsod.draw(c, pos, w, h, bsodAge, w / (float) RackScreen.W);
            return;
        }
        if (variant.content() == MiniMonitorContent.QPU_STATUS) {
            QpuStatusScreen.draw(c, w, h, s);
            return;
        }
        c.layer(0);
        c.rect(0, 0, w, h, BG);
        c.layer(1);
        if (variant.content() == MiniMonitorContent.MAINFRAME_SAFETY) safety(c, w, h, s, time, elapsed);
        else status(c, w, h, s, time, elapsed, pos);
    }

    private static double clamp(double v) {
        return Math.max(0.02, Math.min(0.99, v));
    }

    private static int levelColor(double v) {
        return v < 0.7 ? GREEN : v < 0.9 ? AMBER : RED;
    }

    private static void title(Canvas c, int w, String title, String state, int stateColor) {
        c.text(title, MARGIN, 8, 1.8F, CYAN);
        c.textRight(state, w - MARGIN, 10, 1.3F, stateColor);
        c.rect(MARGIN, 28, w - 2 * MARGIN, 1.5F, DIM);
    }

    private static void footer(Canvas c, int w, int h, String text) {
        c.rect(0, h - 20, w, 20, FOOTER);
        c.text(text, MARGIN, h - 14, SMALL, FOOTER_TEXT);
    }

    private static void status(Canvas c, int w, int h, Snapshot s, float time, double elapsed, long pos) {
        boolean down = MainframeLive.link("datum", s, elapsed) == MainframeLive.Link.DOWN;
        title(c, w, "MAINFRAME STATUS", down ? "FAILING" : "ONLINE", down ? RED : GREEN);

        double[] load = new double[8];
        double mean = 0;
        for (int i = 0; i < 8; i++) {
            load[i] = MainframeLive.load(i, s, elapsed, time);
            mean += load[i] / 8;
        }
        c.text("PROCESSOR ARRAY", MARGIN, 36, SMALL, GREY);
        float top = 54;
        float bottom = 138;
        for (int i = 0; i < 8; i++) {
            float x = MARGIN + i * 24;
            c.rect(x, top, 16, bottom - top, 0xFF04080D);
            float fill = (float) ((bottom - top) * Math.min(1, load[i]));
            c.rect(x, bottom - fill, 16, fill, levelColor(load[i]));
            c.textCentered("P" + (i + 1), x + 8, bottom + 4, SMALL, GREY);
            c.textCentered(String.format(Locale.ROOT, "%d", Math.round(load[i] * 100)), x + 8, bottom + 15, SMALL, WHITE);
        }

        double seed = RackFire.unit(pos, 40) * 100;
        double[] value = {
                clamp(0.38 + 0.4 * mean + 0.03 * RackScreen.wobble(time, seed, 0.2)),
                clamp(0.62 + 0.02 * RackScreen.wobble(time, seed + 5, 0.05)),
                clamp(0.2 + 0.6 * mean + 0.1 * RackScreen.wobble(time, seed + 7, 1.3)),
                clamp(0.25 + 0.5 * mean + 0.1 * RackScreen.wobble(time, seed + 9, 1.1))};
        if (down) java.util.Arrays.fill(value, 0.02);
        String[] label = {"MEMORY", "STORAGE", "I/O", "NETWORK"};
        float x0 = 222;
        float bw = w - MARGIN - x0;
        for (int i = 0; i < value.length; i++) {
            float y = 36 + i * 31;
            c.text(label[i], x0, y, SMALL, GREY);
            c.textRight(String.format(Locale.ROOT, "%d%%", Math.round(value[i] * 100)), x0 + bw, y, SMALL, WHITE);
            c.rect(x0, y + 11, bw, 8, 0xFF04080D);
            c.rect(x0, y + 11, (float) (bw * value[i]), 8, levelColor(value[i]));
        }

        c.rect(MARGIN, 162, w - 2 * MARGIN, 1.5F, DIM);
        String[] name = {"RCMS", "POWER", "DATUM", "AEAS"};
        String[] state = {s.rcmsLinked() ? "CONNECTED" : "SEVERED", s.powerSource(),
                linkWord(MainframeLive.link("datum", s, elapsed)), linkWord(MainframeLive.link("aeas", s, elapsed))};
        int[] colour = {s.rcmsLinked() ? GREEN : RED, DressingScreens.powerColor(s),
                linkColor(MainframeLive.link("datum", s, elapsed)), linkColor(MainframeLive.link("aeas", s, elapsed))};
        for (int i = 0; i < name.length; i++) {
            float x = i % 2 == 0 ? MARGIN : 196;
            float y = 170 + i / 2 * 14;
            c.text(name[i], x, y, TEXT, GREY);
            c.textRight(state[i], x + 160, y, TEXT, colour[i]);
        }
        c.text("UPTIME", MARGIN, 198, TEXT, GREY);
        c.textRight(RackScreen.uptime(time, pos), MARGIN + 160, 198, TEXT, WHITE);
        footer(c, w, h, RackScreen.log(s, (long) Math.floor(time / 2.4), pos));
    }

    private static void safety(Canvas c, int w, int h, Snapshot s, float time, double elapsed) {
        boolean cut = !s.rcmsLinked();
        int holding = MainframeLive.healthy(s, elapsed);
        boolean blink = ((long) (time * 3) & 1) == 0;
        String state = cut ? "DISENGAGED" : holding == 0 ? "OFFLINE" : "ENGAGED " + holding + "/" + MainframeLive.INTERLOCKS;
        int stateColor = cut ? (blink ? RED : DIM) : holding == MainframeLive.INTERLOCKS ? GREEN : holding > 4 ? AMBER : RED;
        title(c, w, "SAFETY AND NETWORK", state, stateColor);

        c.text("SAFETY INTERLOCKS", MARGIN, 36, SMALL, GREY);
        for (int i = 0; i < MainframeLive.INTERLOCKS; i++) {
            float y = 50 + i * 20;
            boolean ok = MainframeLive.lamp("mf_si_" + (i + 1) + "_ok", s, elapsed, time);
            boolean fault = MainframeLive.lamp("mf_si_" + (i + 1) + "_fault", s, elapsed, time);
            int colour = ok ? GREEN : fault ? RED : DIM;
            c.rect(MARGIN, y + 1, 8, 8, colour);
            c.text(MainframeLive.INTERLOCK_NAMES[i], MARGIN + 14, y, TEXT, ok || fault ? WHITE : GREY);
            c.textRight(ok ? "HOLDING" : fault ? "FAULT" : "---", 206, y, TEXT, colour);
        }

        float x0 = 222;
        float bw = w - MARGIN - x0;
        c.text("FACILITY NETWORK", x0, 36, SMALL, GREY);
        String[] id = {"datum", "aeas", "node"};
        String[] label = {"DATUM LINK", "AEAS LINK", "TELECOM NODE"};
        for (int i = 0; i < id.length; i++) {
            float y = 50 + i * 38;
            MainframeLive.Link link = MainframeLive.link(id[i], s, elapsed);
            c.text(label[i], x0, y, TEXT, WHITE);
            c.textRight(linkWord(link), x0 + bw, y, SMALL, linkColor(link));
            float seg = bw / 12;
            for (int k = 0; k < 12; k++) {
                boolean on = MainframeLive.lamp("mf_net_" + id[i] + "_" + k, s, elapsed, time);
                c.rect(x0 + k * seg, y + 13, seg - 1.5F, 9, on ? linkColor(link) : 0xFF04080D);
            }
        }
        c.rect(x0, 166, bw, 1.5F, DIM);
        c.text("RCMS LINK", x0, 174, TEXT, GREY);
        c.textRight(cut ? "SEVERED" : "CONNECTED", x0 + bw, 174, TEXT, cut ? RED : GREEN);
        footer(c, w, h, cut ? "RCMS LINK LOST. SAFETY SYSTEMS DISENGAGED." : holding == MainframeLive.INTERLOCKS
                ? "ALL SAFETY INTERLOCKS HOLDING." : "SAFETY INTERLOCK FAULT. SEE THE RCMS PANEL.");
    }

    private static String linkWord(MainframeLive.Link link) {
        return switch (link) {
            case UP -> "ONLINE";
            case DEGRADED -> "DEGRADED";
            case DOWN -> "DOWN";
            case STANDBY -> "STANDBY";
            case BOOTING -> "BOOTING";
            case UPLOADING -> "UPLOADING";
            case COMPLETE -> "UPLOAD COMPLETE";
        };
    }

    private static int linkColor(MainframeLive.Link link) {
        return switch (link) {
            case UP, COMPLETE -> GREEN;
            case DEGRADED, BOOTING, UPLOADING -> AMBER;
            case DOWN -> RED;
            case STANDBY -> GREY;
        };
    }
}
