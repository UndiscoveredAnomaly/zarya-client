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
        Canvas hc = Op.hi(c, Op.MINI_SCALE);
        float hw = w * Op.MINI_SCALE;
        float hh = h * Op.MINI_SCALE;
        hc.layer(0);
        hc.rect(0, 0, hw, hh, Op.BG);
        if (variant.content() == MiniMonitorContent.MAINFRAME_SAFETY) safety(hc, hw, hh, s, time, elapsed);
        else status(hc, hw, hh, s, time, elapsed, pos);
    }

    private static double clamp(double v) {
        return Math.max(0.02, Math.min(0.99, v));
    }

    private static int levelColor(double v) {
        return v < 0.7 ? Op.OK : v < 0.9 ? Op.WARN : Op.AL;
    }

    private static void status(Canvas c, float w, float h, Snapshot s, float time, double elapsed, long pos) {
        boolean down = MainframeLive.link("datum", s, elapsed) == MainframeLive.Link.DOWN;
        float y = Op.chrome(c, w, h, "MAINFRAME STATUS", s.alertCode(), down ? "FAILING" : "ONLINE", down ? Op.AL : Op.OK,
                RackScreen.log(s, (long) Math.floor(time / 2.4), pos), true);
        float y1 = Op.bottom(h, true);
        float lh = 118;
        float ah = y1 - y - lh - 12;
        double[] load = new double[8];
        double mean = 0;
        for (int i = 0; i < 8; i++) {
            load[i] = MainframeLive.load(i, s, elapsed, time);
            mean += load[i] / 8;
        }
        float aw = w * 0.58F;
        Op.blk(c, 14, y, aw, ah, "PROCESSOR ARRAY");
        float cw = (aw - 28 - 3 * 10) / 4;
        float chh = (ah - 40 - 10) / 2;
        for (int i = 0; i < 8; i++) {
            float x = 28 + (i % 4) * (cw + 10);
            float yy = y + 34 + (i / 4) * (chh + 10);
            Op.box(c, x, yy, cw, chh, Op.PAN2, Op.DIM, 1.5F);
            Op.t(c, "P" + (i + 1), x + 12, yy + 24, 16, Op.DIM2);
            String v = Math.round(load[i] * 100) + "%";
            Op.tr(c, v, x + cw - 12, yy + chh / 2 + 14, Op.fit(c, v, Math.min(48, chh * 0.4F), cw - 24), Op.FV);
            Op.lbar(c, x + 12, yy + chh - 30, cw - 24, 14, Math.min(1, load[i]), levelColor(load[i]), -1, 16);
        }

        double seed = RackFire.unit(pos, 40) * 100;
        double[] value = {
                clamp(0.38 + 0.4 * mean + 0.03 * RackScreen.wobble(time, seed, 0.2)),
                clamp(0.62 + 0.02 * RackScreen.wobble(time, seed + 5, 0.05)),
                clamp(0.2 + 0.6 * mean + 0.1 * RackScreen.wobble(time, seed + 7, 1.3)),
                clamp(0.25 + 0.5 * mean + 0.1 * RackScreen.wobble(time, seed + 9, 1.1))};
        if (down) java.util.Arrays.fill(value, 0.02);
        String[] label = {"MEMORY", "STORAGE", "I/O", "NETWORK"};
        float rx = 14 + aw + 14;
        float rw = w - 14 - rx;
        Op.blk(c, rx, y, rw, ah, "RESOURCES");
        float rh = (ah - 40) / 4;
        for (int i = 0; i < 4; i++) {
            float yy = y + 34 + i * rh;
            Op.t(c, label[i], rx + 14, yy + 22, 14, Op.DIM2);
            Op.tr(c, Math.round(value[i] * 100) + "%", rx + rw - 14, yy + rh * 0.55F, Math.min(46, rh * 0.5F), Op.FV);
            Op.lbar(c, rx + 14, yy + rh - 34, rw - 28, 16, value[i], levelColor(value[i]), -1, 30);
        }

        float ly = y + ah + 12;
        String[] name = {"RCMS", "DATUM", "POWER", "AEAS", "UPTIME"};
        MainframeLive.Link datum = MainframeLive.link("datum", s, elapsed);
        MainframeLive.Link aeas = MainframeLive.link("aeas", s, elapsed);
        String[] state = {s.rcmsLinked() ? "CONNECTED" : "SEVERED", linkWord(datum), s.powerSource(), linkWord(aeas),
                RackScreen.uptime(time, pos)};
        int[] colour = {s.rcmsLinked() ? Op.OK : Op.AL, linkColor(datum), FacilityScreen.op(DressingScreens.powerColor(s)),
                linkColor(aeas), Op.TX};
        float tw = (w - 28 - 4 * 10) / 5;
        for (int i = 0; i < 5; i++) {
            float x = 14 + i * (tw + 10);
            Op.box(c, x, ly, tw, lh, Op.PAN, Op.DIM, 1.5F);
            Op.t(c, name[i], x + 12, ly + 24, 14, Op.DIM2);
            boolean lamp = colour[i] != Op.TX;
            if (lamp) Op.sq(c, x + 22, ly + lh - 34, 8, colour[i] == Op.DIM2 ? Op.DIM : colour[i]);
            float vx = x + (lamp ? 42 : 12);
            Op.t(c, state[i], vx, ly + lh - 26, Op.fit(c, state[i], 26, x + tw - 10 - vx), colour[i]);
        }
    }

    private static void safety(Canvas c, float w, float h, Snapshot s, float time, double elapsed) {
        boolean cut = !s.rcmsLinked();
        int holding = MainframeLive.healthy(s, elapsed);
        boolean blink = ((long) (time * 3) & 1) == 0;
        String state = cut ? "DISENGAGED" : holding == 0 ? "OFFLINE" : "ENGAGED " + holding + "/" + MainframeLive.INTERLOCKS;
        int stateColor = cut ? (blink ? Op.AL : Op.DIM) : holding == MainframeLive.INTERLOCKS ? Op.OK : holding > 4 ? Op.WARN : Op.AL;
        String foot = cut ? "RCMS LINK LOST. SAFETY SYSTEMS DISENGAGED." : holding == MainframeLive.INTERLOCKS
                ? "ALL SAFETY INTERLOCKS HOLDING." : "SAFETY INTERLOCK FAULT.";
        float y = Op.chrome(c, w, h, "SAFETY AND NETWORK", s.alertCode(), state, stateColor, foot, true);
        float y1 = Op.bottom(h, true);
        float nh = 210;
        float ih = y1 - y - nh - 12;
        Op.blk(c, 14, y, w - 28, ih, "SAFETY INTERLOCKS");
        float tw = (w - 28 - 28 - 3 * 12) / 4;
        float th = (ih - 40 - 12) / 2;
        for (int i = 0; i < MainframeLive.INTERLOCKS; i++) {
            float x = 28 + (i % 4) * (tw + 12);
            float yy = y + 34 + (i / 4) * (th + 12);
            boolean ok = MainframeLive.lamp("mf_si_" + (i + 1) + "_ok", s, elapsed, time);
            boolean fault = MainframeLive.lamp("mf_si_" + (i + 1) + "_fault", s, elapsed, time);
            int colour = ok ? Op.OK : fault ? Op.AL : Op.DIM;
            Op.box(c, x, yy, tw, th, Op.PAN2, Op.DIM, 1.5F);
            c.rect(x, yy, 10, th, colour);
            String n = MainframeLive.INTERLOCK_NAMES[i];
            Op.t(c, n, x + 24, yy + 28, Op.fit(c, n, 16, tw - 34), ok || fault ? Op.TX : Op.DIM2);
            String v = ok ? "HOLDING" : fault ? "FAULT" : "---";
            Op.t(c, v, x + 24, yy + th - 22, Op.fit(c, v, 26, tw - 34), colour == Op.DIM ? Op.DIM2 : colour);
        }
        float ny = y + ih + 12;
        Op.blk(c, 14, ny, w - 28, nh, "FACILITY NETWORK");
        String[] id = {"datum", "aeas", "node"};
        String[] label = {"DATUM LINK", "AEAS LINK", "TELECOM NODE", "RCMS LINK"};
        float nw = (w - 28 - 28 - 3 * 12) / 4;
        for (int i = 0; i < 4; i++) {
            float x = 28 + i * (nw + 12);
            String word;
            int col;
            if (i < 3) {
                MainframeLive.Link link = MainframeLive.link(id[i], s, elapsed);
                word = linkWord(link);
                col = linkColor(link);
            } else {
                word = cut ? "SEVERED" : "CONNECTED";
                col = cut ? Op.AL : Op.OK;
            }
            Op.box(c, x, ny + 34, nw, nh - 46, Op.PAN2, Op.DIM, 1.5F);
            Op.t(c, label[i], x + 14, ny + 58, Op.fit(c, label[i], 15, nw - 28), Op.DIM2);
            Op.t(c, word, x + 14, ny + 96, Op.fit(c, word, 30, nw - 28), col);
            if (i < 3) {
                float seg = (nw - 28) / 12;
                for (int k = 0; k < 12; k++) {
                    boolean on = MainframeLive.lamp("mf_net_" + id[i] + "_" + k, s, elapsed, time);
                    if (on) c.rect(x + 14 + k * seg, ny + nh - 44, seg - 2.5F, 12, col);
                    else Op.box(c, x + 14 + k * seg, ny + nh - 44, seg - 2.5F, 12, Op.PAN2, Op.DIM, 1);
                }
            }
        }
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
            case UP, COMPLETE -> Op.OK;
            case DEGRADED, BOOTING, UPLOADING -> Op.WARN;
            case DOWN -> Op.AL;
            case STANDBY -> Op.DIM2;
        };
    }
}
