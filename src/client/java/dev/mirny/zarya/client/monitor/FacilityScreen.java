package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.DressingScreens.MARGIN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;

import dev.mirny.zarya.block.MiniMonitorSize;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.AlertCode;
import dev.mirny.zarya.common.Snapshot;
import java.util.ArrayList;
import java.util.List;

final class FacilityScreen {
    private static final int YELLOW_BG = 0xFF2A1E00;
    private static final int RED_BG = 0xFF2A0404;
    private static final int LOCK_BG = 0xFF120608;
    private static final float TINT = 0.16F;
    private static final String[] LABEL = {"FACILITY POWER", "RCMS", "EVACUATION", "REACTOR", "TIME"};
    private static final String[] SHORT = {"POWER", "RCMS", "EVAC", "REACTOR", "TIME"};
    private static final String[] TALL = {"POWER", "RCMS", "EVACUATION", "REACTOR", "TIME"};

    private FacilityScreen() {
    }

    static void draw(Canvas c, MiniMonitorSize size, int w, int h, Snapshot s, float time, double p4Age) {
        AlertCode code = s.alertCode();
        switch (code) {
            case YELLOW -> takeover(c, w, h, YELLOW_BG, AMBER, List.of("CODE YELLOW", "MRSA INTEGRITY DEGRADING",
                    "REACTOR OPERATIONS RESTRICTED", s.standDown() >= 0
                            ? "STAND-DOWN IN " + standDown(s.standDown()) : "AWAIT INSTRUCTIONS"));
            case ORANGE -> takeover(c, w, h, tint(code), accent(code), List.of("CODE ORANGE", "MRSA INTEGRITY BELOW 50%",
                    "REACTOR OPERATIONS RESTRICTED", "AWAIT INSTRUCTIONS"));
            case RED -> takeover(c, w, h, RED_BG, RED, codeRedLines(s));
            case BLACK -> {
                c.layer(0);
                c.rect(0, 0, w, h, LOCK_BG);
                float band = Math.max(10, h / 10F);
                DressingScreens.hazard(c, 0, 0, w, band);
                DressingScreens.hazard(c, 0, h - band, w, band);
                textBlock(c, w, h, ScreenLogic.lockdown(s, p4Age)
                        ? List.of("CODE BLACK", "FACILITY LOCKDOWN", "REMAIN INSIDE", "SEAL ALL DOORS")
                        : List.of("CODE BLACK", "CONTAINMENT LOST"), RED);
            }
            case CYAN -> takeover(c, w, h, tint(code), accent(code), List.of("CODE CYAN", "COOLANT SYSTEM FAULT", "AWAIT INSTRUCTIONS"));
            case GRAY -> takeover(c, w, h, tint(code), accent(code), List.of("CODE GRAY", "FACILITY POWER LOST", "AWAIT INSTRUCTIONS"));
            case VIOLET -> takeover(c, w, h, tint(code), accent(code),
                    List.of("CODE VIOLET", "RADIOLOGICAL HAZARD", "DO NOT ENTER THE REACTOR CHAMBER"));
            default -> AlertStrip.withStrip(c, size, w, h, code, (shifted, hh) -> normal(shifted, size, w, hh, s, time));
        }
    }

    private static int accent(AlertCode code) {
        return 0xFF000000 | code.rgb();
    }

    private static int tint(AlertCode code) {
        return AlertStrip.mix(accent(code), 0xFF000000, TINT);
    }

    private static String standDown(double seconds) {
        int t = (int) Math.ceil(seconds);
        return String.format(java.util.Locale.ROOT, "%d:%02d", t / 60, t % 60);
    }

    private static List<String> codeRedLines(Snapshot s) {
        ScreenLogic.EvacStage stage = ScreenLogic.evacStage(s.evacAge());
        String evac = stage == ScreenLogic.EvacStage.CLOSED ? "EVACUATION CLOSED"
                : ScreenLogic.evacHeadline(stage);
        return List.of("CODE RED", "REACTOR EMERGENCY", evac, "FOLLOW EVACUATION ROUTE");
    }

    private static void takeover(Canvas c, int w, int h, int bg, int accent, List<String> lines) {
        DressingScreens.takeover(c, w, h, bg, accent);
        textBlock(c, w, h, lines, accent);
    }

    private static void textBlock(Canvas c, int w, int h, List<String> lines, int accent) {
        float title = Math.min(w / 11F, h / 5.5F);
        float room = w - 2F * MARGIN;
        List<String> text = new ArrayList<>();
        List<Float> scales = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        float block;
        for (float k = 1; ; k *= 0.92F) {
            text.clear();
            scales.clear();
            colors.clear();
            block = 0;
            boolean floor = true;
            for (int i = 0; i < lines.size(); i++) {
                float wanted = (i == 0 ? title : title * 0.42F) * k;
                float scale = Math.max(DressingScreens.MIN_TEXT, MiniScreens.fit(c, lines.get(i), wanted, room));
                floor &= scale <= DressingScreens.MIN_TEXT + 0.001F;
                for (String part : MonitorBsod.wrap(c, lines.get(i), room, scale)) {
                    text.add(part);
                    scales.add(scale);
                    colors.add(i == 0 ? accent : WHITE);
                    block += 9 * scale + 6;
                }
            }
            if (block <= h - 2 * MARGIN || floor) break;
        }
        float y = Math.max(MARGIN, (h - block) / 2);
        for (int i = 0; i < text.size(); i++) {
            c.layer(2);
            c.textCentered(text.get(i), w / 2F, y, scales.get(i), colors.get(i));
            y += 9 * scales.get(i) + 6;
        }
    }

    private static void normal(Canvas c, MiniMonitorSize size, int w, int h, Snapshot s, float time) {
        ScreenLogic.EvacStage stage = ScreenLogic.evacStage(s.evacAge());
        boolean offline = s.mode() == Mode.OFFLINE.ordinal();
        boolean evacClosed = stage == ScreenLogic.EvacStage.CLOSED;
        String evac = evacClosed ? "CLOSED" : DressingScreens.shortStage(stage);
        String evacTimed = evacClosed ? evac
                : evac + " " + DressingScreens.countdown(ScreenLogic.evacSecondsToNext(s.evacAge()));
        String[] value = {DressingScreens.powerWord(s), s.rcmsLinked() ? "CONNECTED" : "SEVERED", evac,
                offline ? "OFFLINE" : "ONLINE", ScreenLogic.clock(time)};
        int[] color = {DressingScreens.powerColor(s), s.rcmsLinked() ? GREEN : RED, evacClosed ? GREY : RED,
                offline ? GREY : GREEN, WHITE};
        float top = DressingScreens.header(c, size, w, "FACILITY STATUS", "FACILITY\nSTATUS", CYAN, null, 0);
        float edge = DressingScreens.edge(size);

        switch (size) {
            case W3H2 -> {
                value[2] = evacTimed;
                float step = Math.min(30, (h - DressingScreens.FOOTER_HEIGHT - 6 - top) / LABEL.length);
                for (int i = 0; i < LABEL.length; i++) {
                    DressingScreens.row(c, edge, w - edge, top + 2 + i * step, LABEL[i], value[i], color[i], 1.35F);
                }
                DressingScreens.footer(c, w, h, "DATUM - FACILITY MANAGEMENT", s);
            }
            case W3H1 -> {
                float mid = w / 2F + 4;
                for (int i = 0; i < 3; i++) {
                    DressingScreens.row(c, edge, mid - 10, top + 8 + i * 22, SHORT[i], value[i], color[i], 1F);
                    if (i < 2) DressingScreens.row(c, mid, w - edge, top + 8 + i * 22, SHORT[i + 3], value[i + 3], color[i + 3], 1F);
                }
            }
            case W2H1 -> {
                int[] pick = {0, 2, 3, 4};
                for (int i = 0; i < pick.length; i++) {
                    DressingScreens.row(c, edge, w - edge, top + 6 + i * 16, SHORT[pick[i]], value[pick[i]], color[pick[i]], 1F);
                }
            }
            case W1H2 -> {
                for (int i = 0; i < TALL.length; i++) {
                    DressingScreens.reading(c, edge, top + 6 + i * 32, w - 2 * edge, TALL[i], value[i], color[i]);
                }
            }
        }
    }
}
