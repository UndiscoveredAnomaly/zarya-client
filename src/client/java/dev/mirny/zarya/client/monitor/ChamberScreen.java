package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;
import static dev.mirny.zarya.client.monitor.MonitorScreens.dim;
import static dev.mirny.zarya.client.monitor.MonitorScreens.fmt;

import dev.mirny.zarya.block.MiniMonitorSize;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

final class ChamberScreen {
    private static final String[] LABEL = {"CORE TEMP", "PRESSURE", "STRESS", "INTEGRITY", "FUEL", "OUTPUT", "CBL POWER",
            "DOSE"};

    private ChamberScreen() {
    }

    static void draw(Canvas c, MiniMonitorSize size, int w, int h, Snapshot s, float time) {
        ScreenLogic.ChamberState state = ScreenLogic.chamberState(s);
        String banner = switch (state) {
            case SAFE_TO_ENTER -> "SAFE TO ENTER";
            case SUIT_REQUIRED -> "SUIT REQUIRED";
            case DO_NOT_ENTER -> "DO NOT ENTER";
        };
        int color = switch (state) {
            case SAFE_TO_ENTER -> GREEN;
            case SUIT_REQUIRED -> AMBER;
            case DO_NOT_ENTER -> RED;
        };
        boolean blink = state != ScreenLogic.ChamberState.DO_NOT_ENTER || ((long) (time * 2) & 1) == 0;
        int bannerColor = blink ? color : dim(color, 0.35F);
        double dose = switch (state) {
            case SAFE_TO_ENTER -> 0.3;
            case SUIT_REQUIRED -> 14.0 + 3 * Math.sin(time / 7.0);
            case DO_NOT_ENTER -> 180 + 20 * Math.sin(time / 3.0);
        };
        String[] value = {
                Snapshot.kelvin(s.temp()), fmt("%,.0f KPA", s.pressure()),
                s.stressErr() ? "ERR" : fmt("%.0f %%", s.stress()),
                s.auxiliaryShielding() ? "AUXILIARY" : fmt("%.0f %%", s.integrity()),
                fmt("%.0f %%", s.fuel()), fmt("%.0f MW", s.powerMw()),
                fmt("%.0f %%", ReactorConstants.laserPercent(s.cblPower())),
                String.format(Locale.ROOT, "%.1f uSv/H", dose)};
        int[] colors = {MonitorScreens.tempColor(s.temp()), MonitorScreens.pressureColor(s.pressure()),
                s.stressErr() ? RED : MonitorScreens.stressColor(s.stress()),
                s.auxiliaryShielding() ? AMBER : MonitorScreens.integrityColor(s.integrity()),
                s.fuel() < 20 ? AMBER : WHITE, s.powerMw() > 0 ? CYAN : GREY, WHITE, color};
        float edge = DressingScreens.edge(size);

        switch (size) {
            case W3H2 -> {
                DressingScreens.hazard(c, 0, 0, w, 8);
                oneLine(c, banner, w / 2F, 18, 3F, w - 2 * edge, bannerColor);
                rule(c, edge, 54, w - 2 * edge, color);
                float mid = w / 2F + 4;
                for (int i = 0; i < 4; i++) {
                    DressingScreens.row(c, edge, mid - 8, 68 + i * 34, LABEL[i], value[i], colors[i], 1.2F);
                    DressingScreens.row(c, mid, w - edge, 68 + i * 34, LABEL[i + 4], value[i + 4], colors[i + 4], 1.2F);
                }
                DressingScreens.footer(c, w, h, "ZARYA - REACTOR CHAMBER ENTRY", s);
            }
            case W3H1 -> {
                DressingScreens.hazard(c, 0, 0, w, 5);
                DressingScreens.hazard(c, 0, h - 5, w, 5);
                float panel = 148;
                oneLine(c, banner, panel / 2F, h / 2F - 8, 1.8F, panel - 16, bannerColor);
                c.layer(1);
                c.rect(panel, 14, 1.5F, h - 28, dim(color, 0.6F));
                int[] pick = {7, 0, 1, 2, 3};
                for (int i = 0; i < pick.length; i++) {
                    DressingScreens.row(c, panel + 12, w - edge, 14 + i * 19, LABEL[pick[i]], value[pick[i]], colors[pick[i]], 1F);
                }
            }
            case W2H1 -> {
                DressingScreens.hazard(c, 0, 0, w, 5);
                DressingScreens.hazard(c, 0, h - 5, w, 5);
                oneLine(c, banner, w / 2F, 11, 1.8F, w - 2 * edge, bannerColor);
                rule(c, edge, 31, w - 2 * edge, color);
                int[] pick = {7, 0, 1, 3};
                for (int i = 0; i < pick.length; i++) {
                    DressingScreens.row(c, edge, w - edge, 38 + i * 17, LABEL[pick[i]], value[pick[i]], colors[pick[i]], 1F);
                }
            }
            case W1H2 -> {
                DressingScreens.hazard(c, 0, 0, w, 7);
                DressingScreens.hazard(c, 0, h - 7, w, 7);
                twoLines(c, banner, w / 2F, 16, 1.5F, w - 2 * edge, bannerColor);
                rule(c, edge, 53, w - 2 * edge, color);
                int[] pick = {7, 0, 1, 2, 3};
                for (int i = 0; i < pick.length; i++) {
                    DressingScreens.reading(c, edge, 60 + i * 33, w - 2 * edge, LABEL[pick[i]], value[pick[i]], colors[pick[i]]);
                }
            }
        }
    }

    private static void oneLine(Canvas c, String text, float cx, float y, float wanted, float room, int color) {
        c.layer(2);
        c.textCentered(text, cx, y, MiniScreens.fit(c, text, wanted, room), color);
    }

    private static void twoLines(Canvas c, String text, float cx, float y, float wanted, float room, int color) {
        int cut = text.lastIndexOf(' ');
        String first = text.substring(0, cut);
        String second = text.substring(cut + 1);
        float scale = Math.min(MiniScreens.fit(c, first, wanted, room), MiniScreens.fit(c, second, wanted, room));
        c.layer(2);
        c.textCentered(first, cx, y, scale, color);
        c.textCentered(second, cx, y + 9 * scale + 4, scale, color);
    }

    private static void rule(Canvas c, float x, float y, float w, int color) {
        c.layer(1);
        c.rect(x, y, w, 1.5F, dim(color, 0.6F));
    }
}
