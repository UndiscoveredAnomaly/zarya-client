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
    private static final float MARGIN = 12;
    private static final float FOOTER_HEIGHT = 18;
    private static final float TOP = 38;
    private static final float BAR_PITCH = 36;
    private static final float BAR_TEXT = 1.2F;
    private static final float BAR_HEIGHT = 12;
    private static final float SIDE_LEFT = 250;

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
        switch (variant.size()) {
            case W3H2 -> {
                if (variant.content() == dev.mirny.zarya.block.MiniMonitorContent.COOLANT) {
                    CoolantScreen.draw(c, w, h, s, time);
                } else {
                    statistics(c, w, h, s, time);
                }
            }
            case W3H1 -> strip(c, w, s);
            case W2H1 -> small(c, w, s);
            case W1H2 -> tall(c, w, s);
        }
    }

    private static void statistics(Canvas c, int w, int h, Snapshot s, float time) {
        c.layer(1);
        String title = "REACTOR STATISTICS";
        c.text(title, MARGIN, 8, 2.2F, CYAN);
        c.rect(MARGIN, 29, c.textWidth(title, 2.2F) + 10, 2.5F, CYAN);

        float barW = SIDE_LEFT - 14 - MARGIN;
        double peakCbl = 0;
        for (double pressure : s.cbl()) peakCbl = Math.max(peakCbl, pressure);
        int cblColor = peakCbl >= 80 ? RED : peakCbl >= 60 ? AMBER : GREEN;

        float y = TOP;
        bar(c, MARGIN, y, barW, "CORE TEMPERATURE", Snapshot.kelvin(s.temp()), s.temp() / 12000, tempColor(s.temp()), WHITE,
                3000 / 12000.0, 4500 / 12000.0, 6500 / 12000.0, 8000 / 12000.0, 9500 / 12000.0);
        y += BAR_PITCH;
        bar(c, MARGIN, y, barW, "CHAMBER PRESSURE", fmt("%,.0f KPA", s.pressure()), s.pressure() / 16000,
                pressureColor(s.pressure()), WHITE, ReactorConstants.STALL_PRESSURE / 16000, 10000 / 16000.0);
        y += BAR_PITCH;
        if (s.stressErr()) {
            bar(c, MARGIN, y, barW, "MRSA STRESS", "ERR", 1, RED, RED, 0.75);
        } else {
            bar(c, MARGIN, y, barW, "MRSA STRESS", fmt("%.0f %%", s.stress()), s.stress() / 100, stressColor(s.stress()), WHITE, 0.75);
        }
        y += BAR_PITCH;
        bar(c, MARGIN, y, barW, "FUEL", fmt("%.0f %%", s.fuel()), s.fuel() / 100, s.fuel() < 20 ? AMBER : GREEN, WHITE, 0.2);
        y += BAR_PITCH;
        bar(c, MARGIN, y, barW, "CBL PRESSURE (PEAK)", fmt("%.0f %%", peakCbl), peakCbl / 100, cblColor, WHITE, 0.6, 0.8);

        side(c, w, s, time);
        footer(c, w, h, s);
    }

    private static void side(Canvas c, int w, Snapshot s, float time) {
        Phase phase = Phase.values()[s.phase()];
        Mode mode = Mode.values()[s.mode()];
        float x0 = SIDE_LEFT;
        float x1 = w - MARGIN;

        float cx = (x0 + x1) / 2;
        float cy = TOP + 36;
        double heat = Math.min(1, s.temp() / 12000);
        float pulse = (float) (0.5 + 0.5 * Math.sin(time * (2 + 6 * heat)));
        int core = mode == Mode.OFFLINE ? 0xFF2A3743 : tempColor(s.temp());
        c.layer(1);
        c.disc(cx, cy, 34, 0xFF2A3D4E);
        c.disc(cx, cy, 31.5F, BG);
        c.disc(cx, cy, 29, 0xFF1B2B39);
        c.disc(cx, cy, 27, BG);
        c.layer(2);
        float coreR = 11 + (float) (9 * heat) + 1.8F * pulse * (float) heat;
        c.disc(cx, cy, coreR + 3, dim(tempColor(s.temp()), 0.25F));
        c.layer(3);
        c.disc(cx, cy, coreR, core);

        int lasers = ReactorConstants.CBLS;
        for (int i = 0; i < ReactorConstants.CBLS; i++) if (s.tripped(i)) lasers--;
        boolean live = mode == Mode.RUNNING || mode == Mode.STARTUP;
        c.layer(2);
        float y = TOP + 76;
        reading(c, x0, x1, y, "STATE", phase.display, phaseColor(phase));
        reading(c, x0, x1, y + 26, "NET OUTPUT", fmt("%.0f MW", s.powerMw()), s.powerMw() > 0 ? CYAN : GREY);
        reading(c, x0, x1, y + 52, "MRSA INTEGRITY", s.auxiliaryShielding() ? MonitorScreens.AUXILIARY : fmt("%.0f %%", s.integrity()),
                s.auxiliaryShielding() ? YELLOW : integrityColor(s.integrity()));
        reading(c, x0, x1, y + 78, "LASERS", lasers < ReactorConstants.CBLS ? (ReactorConstants.CBLS - lasers) + " TRIPPED"
                : live ? lasers + "/" + ReactorConstants.CBLS + " ONLINE" : "OFFLINE",
                lasers < ReactorConstants.CBLS ? RED : live ? GREEN : GREY);
    }

    private static void reading(Canvas c, float x0, float x1, float y, String label, String value, int color) {
        c.text(label, x0, y, 1F, GREY);
        c.text(value, x0, y + 9.5F, fit(c, value, 1.4F, x1 - x0), color);
    }

    private static void footer(Canvas c, int w, int h, Snapshot s) {
        c.layer(1);
        c.rect(0, h - FOOTER_HEIGHT, w, FOOTER_HEIGHT, FOOTER);
        c.layer(2);
        c.text("ZARYA - REACTOR STATISTICS", 10, h - 14, 1.2F, FOOTER_TEXT);
        for (int i = 0; i < 3; i++) {
            c.rect(w - 50 + i * 14, h - 13, 10, 8, s.powerOn() ? LED_ON : LED_OFF);
        }
    }

    private static void bar(Canvas c, float x, float y, float w, String label, String value, double fraction, int color,
                            int valueColor, double... marks) {
        c.layer(2);
        c.text(label, x, y, BAR_TEXT, WHITE);
        c.textRight(value, x + w, y, BAR_TEXT, valueColor);
        gridBar(c, x, y + 12, w, BAR_HEIGHT, fraction, color);
        c.layer(3);
        for (double mark : marks) c.rect(x + (float) (w * mark) - 0.6F, y + 11, 1.2F, BAR_HEIGHT + 4, WHITE);
    }

    private static void vitals(Canvas c, float x, float y, float w, float pitch, Snapshot s) {
        compactBar(c, x, y, w, "CORE TEMPERATURE", Snapshot.kelvin(s.temp()), s.temp() / 12000, tempColor(s.temp()), WHITE,
                3000 / 12000.0, 4500 / 12000.0, 6500 / 12000.0, 8000 / 12000.0, 9500 / 12000.0);
        compactBar(c, x, y + pitch, w, "CHAMBER PRESSURE", fmt("%,.0f KPA", s.pressure()), s.pressure() / 16000,
                pressureColor(s.pressure()), WHITE, ReactorConstants.STALL_PRESSURE / 16000, 10000 / 16000.0);
        stress(c, x, y + 2 * pitch, w, s);
    }

    private static void stress(Canvas c, float x, float y, float w, Snapshot s) {
        if (s.stressErr()) {
            compactBar(c, x, y, w, "MRSA STRESS", "ERR", 1, RED, RED, 0.75);
        } else {
            compactBar(c, x, y, w, "MRSA STRESS", fmt("%.0f %%", s.stress()), s.stress() / 100, stressColor(s.stress()), WHITE, 0.75);
        }
    }

    private static void fuel(Canvas c, float x, float y, float w, Snapshot s) {
        compactBar(c, x, y, w, "FUEL", fmt("%.0f %%", s.fuel()), s.fuel() / 100, s.fuel() < 20 ? AMBER : GREEN, WHITE, 0.2);
    }

    private static void peakCbl(Canvas c, float x, float y, float w, Snapshot s) {
        double peak = 0;
        for (double pressure : s.cbl()) peak = Math.max(peak, pressure);
        compactBar(c, x, y, w, "CBL PRESSURE (PEAK)", fmt("%.0f %%", peak), peak / 100,
                peak >= 80 ? RED : peak >= 60 ? AMBER : GREEN, WHITE, 0.6, 0.8);
    }

    private static void title(Canvas c, float x, float y, String text, float scale, float ruleY) {
        c.layer(1);
        c.text(text, x, y, scale, CYAN);
        c.rect(x, ruleY, c.textWidth(text, scale) + 8, 2, CYAN);
    }

    private static void strip(Canvas c, int w, Snapshot s) {
        title(c, MARGIN, 6, "REACTOR STATISTICS", 1.6F, 21);
        Phase phase = Phase.values()[s.phase()];
        String state = phase.display;
        float room = w - MARGIN - (MARGIN + c.textWidth("REACTOR STATISTICS", 1.6F) + 16);
        c.textRight(state, w - MARGIN, 7, fit(c, state, 1.4F, room), phaseColor(phase));

        float colW = (w - 2 * MARGIN - 16) / 2;
        float x1 = MARGIN + colW + 16;
        vitals(c, MARGIN, 29, colW, 27, s);
        fuel(c, x1, 29, colW, s);
        peakCbl(c, x1, 56, colW, s);
        int colour = OutputBand.colour(s, CYAN, GREEN);
        compactBar(c, x1, 83, colW, "NET OUTPUT", OutputBand.value(s), OutputBand.fraction(s), colour, s.meetingDemand() ? GREEN : WHITE);
        demandBand(c, x1, 93, colW, 9, s, colour);
    }

    private static void small(Canvas c, int w, Snapshot s) {
        title(c, 10, 6, "REACTOR STATISTICS", 1.2F, 17);
        Phase phase = Phase.values()[s.phase()];
        float room = w - 10 - (10 + c.textWidth("REACTOR STATISTICS", 1.2F) + 10);
        c.textRight(phase.display, w - 10, 7, fit(c, phase.display, 1.1F, room), phaseColor(phase));
        vitals(c, 10, 24, w - 20, 28, s);
    }

    private static void tall(Canvas c, int w, Snapshot s) {
        c.layer(1);
        c.text("REACTOR", 8, 5, 1.5F, CYAN);
        c.text("STATISTICS", 8, 17, fit(c, "STATISTICS", 1.5F, w - 16), CYAN);
        c.rect(8, 31, w - 16, 2, CYAN);

        float x = 8;
        float bw = w - 16;
        stacked(c, x, 38, bw, "CORE TEMP", Snapshot.kelvin(s.temp()), s.temp() / 12000, tempColor(s.temp()), WHITE,
                3000 / 12000.0, 4500 / 12000.0, 6500 / 12000.0, 8000 / 12000.0, 9500 / 12000.0);
        stacked(c, x, 74, bw, "PRESSURE", fmt("%,.0f KPA", s.pressure()), s.pressure() / 16000, pressureColor(s.pressure()),
                WHITE, ReactorConstants.STALL_PRESSURE / 16000, 10000 / 16000.0);
        if (s.stressErr()) {
            stacked(c, x, 110, bw, "MRSA STRESS", "ERR", 1, RED, RED, 0.75);
        } else {
            stacked(c, x, 110, bw, "MRSA STRESS", fmt("%.0f %%", s.stress()), s.stress() / 100, stressColor(s.stress()), WHITE, 0.75);
        }
        stacked(c, x, 146, bw, "FUEL", fmt("%.0f %%", s.fuel()), s.fuel() / 100, s.fuel() < 20 ? AMBER : GREEN, WHITE, 0.2);

        Phase phase = Phase.values()[s.phase()];
        c.layer(2);
        reading(c, x, x + bw, 184, "STATE", phase.display, phaseColor(phase));
        reading(c, x, x + bw, 210, "NET OUTPUT", fmt("%.0f MW", s.powerMw()), s.powerMw() > 0 ? CYAN : GREY);
    }

    private static void compactBar(Canvas c, float x, float y, float w, String label, String value, double fraction,
                                   int color, int valueColor, double... marks) {
        if (Double.isNaN(fraction)) value = "ERR";
        c.layer(2);
        c.text(label, x, y, 1F, WHITE);
        c.textRight(value, x + w, y, 1F, valueColor);
        gridBar(c, x, y + 10, w, 9, fraction, color);
        c.layer(3);
        for (double mark : marks) c.rect(x + (float) (w * mark) - 0.6F, y + 9, 1.2F, 13, WHITE);
    }

    private static void stacked(Canvas c, float x, float y, float w, String label, String value, double fraction, int color,
                                int valueColor, double... marks) {
        if (Double.isNaN(fraction)) value = "ERR";
        c.layer(2);
        c.text(label, x, y, 1F, WHITE);
        c.text(value, x, y + 9.5F, fit(c, value, 1.2F, w), valueColor);
        gridBar(c, x, y + 23, w, 8, fraction, color);
        c.layer(3);
        for (double mark : marks) c.rect(x + (float) (w * mark) - 0.6F, y + 22, 1.2F, 12, WHITE);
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
