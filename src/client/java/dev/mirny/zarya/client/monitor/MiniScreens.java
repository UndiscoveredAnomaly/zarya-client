package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.BG;
import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.demandBand;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER_TEXT;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.LED_OFF;
import static dev.mirny.zarya.client.monitor.MonitorScreens.LED_ON;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;
import static dev.mirny.zarya.client.monitor.MonitorScreens.YELLOW;
import static dev.mirny.zarya.client.monitor.MonitorScreens.dim;
import static dev.mirny.zarya.client.monitor.MonitorScreens.fmt;
import static dev.mirny.zarya.client.monitor.MonitorScreens.gridBar;
import static dev.mirny.zarya.client.monitor.MonitorScreens.integrityColor;
import static dev.mirny.zarya.client.monitor.MonitorScreens.phaseColor;
import static dev.mirny.zarya.client.monitor.MonitorScreens.pressureColor;
import static dev.mirny.zarya.client.monitor.MonitorScreens.stressColor;
import static dev.mirny.zarya.client.monitor.MonitorScreens.tempColor;

import dev.mirny.zarya.block.MiniMonitorSize;
import dev.mirny.zarya.block.MiniMonitorVariant;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Phase;
import dev.mirny.zarya.common.Snapshot;

public final class MiniScreens {
    private MiniScreens() {
    }

    public static void draw(Canvas c, MiniMonitorVariant variant, Snapshot s, float time, float bootAge) {
        draw(c, variant, s, time, bootAge, s.bsodAge(), s.stageTimer(), s.purgeAge());
    }

    public static void draw(Canvas c, MiniMonitorVariant variant, Snapshot s, float time, float bootAge, double bsodAge,
                            double countdown, double purgeAge) {
        draw(c, variant, s, time, bootAge, bsodAge, countdown, purgeAge, 0L);
    }

    public static void draw(Canvas c, MiniMonitorVariant variant, Snapshot s, float time, float bootAge, double bsodAge,
                            double countdown, double purgeAge, long pos) {
        int w = variant.faceWidth();
        int h = variant.faceHeight();
        if (!variant.content().mainframe() && !variant.content().ownScreen() && dev.mirny.zarya.client.ShiftHud.quotaMet() && s.powerOn()) {
            QuotaScreen.draw(c, w, h, time, dev.mirny.zarya.client.ShiftHud.number());
            return;
        }
        if (!variant.content().mainframe() && !variant.content().dressing() && !variant.content().ownScreen()
                && ShutdownOverlay.active(s)) {
            ShutdownOverlay.draw(c, w, h, s, time, ShutdownOverlay.ageOf(s),
                    under -> drawScreen(under, variant, s, time, bootAge, bsodAge, countdown, purgeAge, pos));
            return;
        }
        drawScreen(c, variant, s, time, bootAge, bsodAge, countdown, purgeAge, pos);
    }

    private static void drawScreen(Canvas c, MiniMonitorVariant variant, Snapshot s, float time, float bootAge, double bsodAge,
                                   double countdown, double purgeAge, long pos) {
        int w = variant.faceWidth();
        int h = variant.faceHeight();
        if (variant.content().mainframe()) {
            MainframeScreens.draw(c, variant, s, time, bootAge, bsodAge, 0, 0L);
            return;
        }
        if (variant.content().dressing()) {
            DressingScreens.draw(c, variant, s, time, bsodAge, pos);
            return;
        }
        if (variant.content().cyclotron()) {
            CyclotronScreen.draw(c, w, h, s, time, bsodAge);
            return;
        }
        if (variant.content().synth()) {
            SynthScreens.draw(c, w, h, variant.content() == dev.mirny.zarya.block.MiniMonitorContent.SYNTH_LATTICE,
                    dev.mirny.zarya.client.SynthState.get(), time);
            return;
        }
        if (variant.content().terminal()) {
            DatumTerminalScreen.draw(c, variant, s, time, bsodAge);
            return;
        }
        if (s.monitorError() >= 0) {
            MiniError.draw(c, s.monitorError(), w, h);
            return;
        }
        if (s.monitorState() == Snapshot.MONITORS_PURGE) {
            MiniPurge.draw(c, w, h, s, time, Math.max(0, purgeAge));
            return;
        }
        if (s.monitorState() == Snapshot.MONITORS_BSOD) {
            if (MiniBsod.frame(variant.size(), bsodAge) == MonitorBsod.Frame.EMERGENCY) {
                MiniEmergency.draw(c, w, h, time, 0);
            } else {
                MiniBsod.draw(c, variant.size(), w, h, bsodAge);
            }
            return;
        }
        if (bootAge >= 0) {
            MonitorBoot.drawMini(c, variant.size(), bootAge, s.monitorState() == Snapshot.MONITORS_EMERGENCY, w, h);
            return;
        }
        if (s.monitorState() == Snapshot.MONITORS_OFF) {
            c.layer(0);
            c.rect(0, 0, w, h, MonitorScreens.OFF);
            return;
        }
        if (s.monitorState() == Snapshot.MONITORS_BLANK) {
            c.layer(0);
            c.rect(0, 0, w, h, MonitorScreens.BLANK);
            return;
        }
        if (s.monitorState() == Snapshot.MONITORS_EMERGENCY) {
            MiniEmergency.draw(c, w, h, time, countdown);
            return;
        }
        c.layer(0);
        c.rect(0, 0, w, h, BG);
        if (variant.content() == dev.mirny.zarya.block.MiniMonitorContent.COOLANT) {
            CoolantScreen.draw(c, w, h, s, time, variant.size());
        } else {
            statistics(c, w, h, s, time, variant.size());
        }
    }

    static Op.F[] vitals(Snapshot s) {
        double peak = 0;
        for (double pressure : s.cbl()) peak = Math.max(peak, pressure);
        return new Op.F[]{
                new Op.F("CORE TEMPERATURE  TI-101", MonitorScreens.num(s.temp()), "K", MonitorScreens.tempState(s.temp())),
                new Op.F("CHAMBER PRESSURE  PI-102", MonitorScreens.num(s.pressure()), "KPA", MonitorScreens.pressureState(s.pressure())),
                new Op.F("MRSA STRESS  SI-103", s.stressErr() ? "ERR" : Op.pct(s.stress()), "%", s.stressErr() ? 2 : MonitorScreens.stressState(s.stress())),
                new Op.F("FUEL  LI-201", Op.pct(s.fuel()), "%", s.fuel() < 20 ? 1 : 0),
                new Op.F("CBL PRESSURE (PEAK)  PI-111", Op.pct(peak), "%", peak >= 80 ? 2 : peak >= 60 ? 1 : 0),
                new Op.F("NET OUTPUT  JI-202", MonitorScreens.num(s.powerMw()), "MW", 0)};
    }

    private static void statistics(Canvas raw, int fw, int fh, Snapshot s, float time, MiniMonitorSize size) {
        Canvas c = Op.hi(raw, Op.MINI_SCALE);
        float w = fw * Op.MINI_SCALE;
        float h = fh * Op.MINI_SCALE;
        c.rect(0, 0, w, h, Op.BG);
        Phase phase = Phase.values()[s.phase()];
        int pc = MonitorScreens.phaseOp(phase);
        boolean footer = h >= 500;
        float y = Op.chrome(c, w, h, "REACTOR STATISTICS", s.alertCode(), phase.display, pc, "DATUM - REACTOR STATISTICS", footer);
        float y1 = Op.bottom(h, footer);
        Op.F[] f = vitals(s);
        switch (size) {
            case W3H2 -> {
                float stH = 150;
                float gH = y1 - y - stH - 12;
                float lw = 720;
                Op.grid(c, 14, y, lw, gH, f, 2, 10);
                float rx = 14 + lw + 12;
                float rw = w - 28 - lw - 12;
                Op.blk(c, rx, y, rw, gH, "REACTOR");
                float u = Math.min(78, (gH - 40) / 3.1F);
                ReactorFan.draw(c, rx + rw / 2, y + 26 + (gH - 26) / 2 + 4, u, MonitorScreens.lasers(s, 0, 8), MonitorScreens.live(s), false);
                Op.blk(c, 14, y + gH + 12, w - 28, stH, "STATUS");
                int tripped = 0;
                for (int i = 0; i < ReactorConstants.CBLS; i++) if (s.tripped(i)) tripped++;
                boolean live = MonitorScreens.live(s);
                String lasers = tripped > 0 ? tripped + " TRIPPED" : live ? ReactorConstants.CBLS + " / " + ReactorConstants.CBLS : "OFFLINE";
                int ic = MonitorScreens.integrityColor(s.integrity());
                double rate = TempRate.rate(s.temp(), time);
                Op.F[] st = {
                        new Op.F("STATE", phase.display, "", 0, pc),
                        new Op.F("MRSA INTEGRITY", s.auxiliaryShielding() ? MonitorScreens.AUXILIARY : Op.pct(s.integrity()) + " %", "", 0,
                                s.auxiliaryShielding() ? Op.AUX_YELLOW : ic == RED ? Op.AL : ic == AMBER ? Op.WARN : Op.OK),
                        new Op.F("DELTA", String.format(java.util.Locale.ROOT, "%+.1f K/S", rate), "", 0,
                                rate >= 1 ? Op.WARN : rate <= -1 ? Op.OK : Op.FV),
                        new Op.F("LASERS", lasers, "", 0, tripped > 0 ? Op.AL : live ? Op.OK : Op.DIM2)};
                float cw = (w - 28 - 28 - 3 * 14) / 4;
                for (int i = 0; i < 4; i++) {
                    Op.bf(c, 28 + i * (cw + 14), y + gH + 44, cw, stH - 58, st[i].label(), st[i].val(), "", 0, st[i].col(), 30);
                }
            }
            case W3H1 -> Op.grid(c, 14, y, w - 28, y1 - y, f, 3, 12);
            case W2H1 -> Op.grid(c, 14, y, w - 28, y1 - y, java.util.Arrays.copyOf(f, 4), 2, 12);
            case W1H2 -> Op.grid(c, 14, y, w - 28, y1 - y, java.util.Arrays.copyOf(f, 5), 1, 12);
        }
    }

    static float fit(Canvas c, String text, float wanted, float maxWidth) {
        float width = c.textWidth(text, wanted);
        return width <= maxWidth ? wanted : wanted * maxWidth / width;
    }

    static String clip(Canvas c, String text, float scale, float maxWidth) {
        if (c.textWidth(text, scale) <= maxWidth) return text;
        String cut = text;
        while (cut.length() > 1 && c.textWidth(cut + "..", scale) > maxWidth) cut = cut.substring(0, cut.length() - 1);
        return cut + "..";
    }
}
