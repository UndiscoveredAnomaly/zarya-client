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
import dev.mirny.zarya.common.ReactorTemps;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

final class ChamberScreen {
    private ChamberScreen() {
    }

    static void draw(Canvas raw, MiniMonitorSize size, int fw, int fh, Snapshot s, float time) {
        Canvas c = Op.hi(raw, Op.MINI_SCALE);
        float w = fw * Op.MINI_SCALE;
        float h = fh * Op.MINI_SCALE;
        c.rect(0, 0, w, h, Op.BG);
        ScreenLogic.ChamberState state = ScreenLogic.chamberState(s);
        String banner = switch (state) {
            case SAFE_TO_ENTER -> "SAFE TO ENTER";
            case SUIT_REQUIRED -> "SUIT REQUIRED";
            case DO_NOT_ENTER -> "DO NOT ENTER";
        };
        int color = switch (state) {
            case SAFE_TO_ENTER -> Op.OK;
            case SUIT_REQUIRED -> Op.WARN;
            case DO_NOT_ENTER -> Op.AL;
        };
        boolean blink = state != ScreenLogic.ChamberState.DO_NOT_ENTER || ((long) (time * 2) & 1) == 0;
        int bannerColor = blink ? color : dim(color, 0.35F);
        double dose = switch (state) {
            case SAFE_TO_ENTER -> 0.3;
            case SUIT_REQUIRED -> 14.0 + 3 * Math.sin(time / 7.0);
            case DO_NOT_ENTER -> 180 + 20 * Math.sin(time / 3.0);
        };
        int ic = MonitorScreens.integrityColor(s.integrity());
        Op.F temp = Op.F.temp("CORE TEMP  TI-101", s.temp(), MonitorScreens.tempState(s.temp()));
        Op.F pressure = new Op.F("PRESSURE  PI-102", MonitorScreens.num(s.pressure()), "KPA", MonitorScreens.pressureState(s.pressure()));
        Op.F stress = new Op.F("STRESS  SI-103", s.stressErr() ? "ERR" : Op.pct(s.stress()), "%", s.stressErr() ? 2 : MonitorScreens.stressState(s.stress()));
        Op.F integrity = s.auxiliaryShielding() ? new Op.F("INTEGRITY  ZI-104", "AUX", "", 0, Op.AUX_YELLOW)
                : new Op.F("INTEGRITY  ZI-104", Op.pct(s.integrity()), "%", ic == RED ? 2 : ic == AMBER ? 1 : 0);
        Op.F fuel = new Op.F("FUEL  LI-201", Op.pct(s.fuel()), "%", s.fuel() < 20 ? 1 : 0);
        Op.F output = new Op.F("OUTPUT  JI-202", MonitorScreens.num(s.powerMw()), "MW", 0);
        Op.F overclock = new Op.F("OVERCLOCK  SC-203", Op.pct(s.overclock()), "%", 0);
        Op.F doseF = new Op.F("DOSE  RE-905", String.format(Locale.ROOT, "%.1f", dose), "uSv/H", state == ScreenLogic.ChamberState.SAFE_TO_ENTER ? 0 : state == ScreenLogic.ChamberState.SUIT_REQUIRED ? 1 : 2);
        boolean footer = h >= 500;
        float y = Op.chrome(c, w, h, "REACTOR CHAMBER ENTRY", s.alertCode(), null, 0, "ZARYA - REACTOR CHAMBER ENTRY", footer);
        float y1 = Op.bottom(h, footer);
        switch (size) {
            case W3H2 -> {
                float sh = 230;
                Op.stripes(c, 14, y, w - 28, 22);
                Op.box(c, 14, y + 22, w - 28, sh - 44, Op.PAN, color, 3);
                float px = Op.fit(c, banner, 110, w - 80);
                Op.tc(c, banner, w / 2, y + 22 + (sh - 44) / 2 + px * 0.36F, px, bannerColor);
                Op.stripes(c, 14, y + sh - 22, w - 28, 22);
                float y2 = y + sh + 14;
                Op.grid(c, 14, y2, w - 28, y1 - y2, new Op.F[]{temp, fuel, pressure, output, stress, overclock, integrity, doseF}, 4, 12);
            }
            case W1H2 -> {
                Op.stripes(c, 14, y, w - 28, 12);
                Op.box(c, 14, y + 12, w - 28, 118, Op.PAN, color, 3);
                int cut = banner.lastIndexOf(' ');
                String a = banner.substring(0, cut);
                String b = banner.substring(cut + 1);
                float px = Math.min(Op.fit(c, a, 38, w - 56), Op.fit(c, b, 38, w - 56));
                Op.tc(c, a, w / 2, y + 66, px, bannerColor);
                Op.tc(c, b, w / 2, y + 112, px, bannerColor);
                float fy = y + 144;
                Op.grid(c, 14, fy, w - 28, y1 - fy, new Op.F[]{doseF, temp, pressure, stress, integrity}, 1, 10);
            }
            default -> {
                float bh = 66;
                Op.stripes(c, 14, y, w - 28, 12);
                Op.box(c, 14, y + 12, w - 28, bh, Op.PAN, color, 3);
                float px = Op.fit(c, banner, 40, w - 60);
                Op.tc(c, banner, w / 2, y + 12 + bh / 2 + px * 0.36F, px, bannerColor);
                float fy = y + bh + 24;
                Op.F[] f = size == MiniMonitorSize.W3H1 ? new Op.F[]{doseF, temp, pressure, stress, integrity, fuel}
                        : new Op.F[]{doseF, temp, pressure, integrity};
                Op.grid(c, 14, fy, w - 28, y1 - fy, f, size == MiniMonitorSize.W3H1 ? 3 : 2, 10);
            }
        }
    }
}
