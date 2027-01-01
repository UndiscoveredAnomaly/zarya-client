package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.ClientPlant;
import dev.mirny.zarya.common.PlantControl;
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
import dev.mirny.zarya.common.ReactorTemps;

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
            if (ClientPlant.get().get(PlantControl.BREAKER_52F2) != 1) {
                c.layer(0);
                c.rect(0, 0, w, h, MonitorScreens.OFF);
                return;
            }
            CyclotronScreen.draw(c, w, h, s, time, bsodAge);
            return;
        }
        if (variant.content() == dev.mirny.zarya.block.MiniMonitorContent.CREW) {
            CrewScreen.draw(c, w, h, s, dev.mirny.zarya.client.CrewState.crew(), time);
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
                Op.F.temp("CORE TEMPERATURE  TI-101", s.temp(), MonitorScreens.tempState(s.temp())),
                new Op.F("CHAMBER PRESSURE  PI-102", MonitorScreens.num(s.pressure()), "KPA", MonitorScreens.pressureState(s.pressure())),
                new Op.F("MRSA STRESS  SI-103", s.stressErr() ? "ERR" : Op.pct(s.stress()), "%", s.stressErr() ? 2 : MonitorScreens.stressState(s.stress())),
                new Op.F("FUEL CELLS  LI-201", Op.pct(s.fuel()), "%", s.fuel() < 20 ? 1 : 0),
                new Op.F("CBL PRESSURE (PEAK)  PI-111", Op.pct(peak), "%", peak >= 100 ? 2 : peak >= 60 ? 1 : 0),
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
                float gH = y1 - y;
                float lw = 740;
                float rx = 14 + lw + 12;
                float rw = w - 28 - lw - 12;
                boolean live = s.lasersFiring() && s.mode() != dev.mirny.zarya.common.Mode.OFFLINE.ordinal();
                int tripped = 0;
                for (int i = 0; i < ReactorConstants.CBLS; i++) if (s.tripped(i)) tripped++;
                String lasers = tripped > 0 ? tripped + " TRIPPED" : live ? ReactorConstants.CBLS + " / " + ReactorConstants.CBLS : "OFF";
                int ic = MonitorScreens.integrityColor(s.integrity());
                double rate = TempRate.rate(s.temp(), time);
                Op.F[] all = java.util.Arrays.copyOf(f, f.length + 4);
                all[f.length] = new Op.F("STATE", phase.display, "", 0, pc);
                all[f.length + 1] = new Op.F("MRSA INTEGRITY", s.auxiliaryShielding() ? MonitorScreens.AUXILIARY : Op.pct(s.integrity()),
                        s.auxiliaryShielding() ? "" : "%", 0,
                        s.auxiliaryShielding() ? Op.AUX_YELLOW : ic == RED ? Op.AL : ic == AMBER ? Op.WARN : 0);
                all[f.length + 2] = Op.F.rate("DELTA", rate,
                        rate >= ReactorTemps.RATE_WARN_K ? Op.WARN : rate <= -ReactorTemps.RATE_WARN_K ? Op.OK : Op.FV);
                all[f.length + 3] = new Op.F("LASERS", lasers, "", 0, tripped > 0 ? Op.AL : live ? Op.OK : Op.DIM2);
                float namePx = 27;
                Op.grid(c, 14, y, lw, gH + Math.max(13, namePx * 0.56F) + 4, all, 2, 12, namePx);
                Op.blk(c, rx, y, rw, gH, "REACTOR", 26);
                float u = Math.min(105, (gH - 42) / 3.1F);
                ReactorFan.draw(c, rx + rw / 2, y + 42 + (gH - 42) / 2, u, MonitorScreens.lasers(s), s.coreLit(),
                        ReactorFan.Labels.NONE);
            }
            case W3H1 -> Op.grid(c, 14, y, w - 28, y1 - y, f, 3, 12, 27);
            case W2H1 -> Op.grid(c, 14, y, w - 28, y1 - y, java.util.Arrays.copyOf(f, 4), 2, 12, 27);
            case W1H2 -> Op.grid(c, 14, y, w - 28, y1 - y, java.util.Arrays.copyOf(f, 5), 1, 12, 23);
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
