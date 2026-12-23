package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;
import static dev.mirny.zarya.client.monitor.MonitorScreens.dim;

import dev.mirny.zarya.block.MiniMonitorSize;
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
        boolean blink = state != ScreenLogic.ChamberState.DO_NOT_ENTER || ((long) (time * 2) & 1) == 0;
        int color = switch (state) {
            case SAFE_TO_ENTER -> Op.OK;
            case SUIT_REQUIRED -> Op.WARN;
            case DO_NOT_ENTER -> Op.AL;
        };
        String first = switch (state) {
            case SAFE_TO_ENTER -> "SAFE TO";
            case SUIT_REQUIRED -> "SUIT";
            case DO_NOT_ENTER -> "DO NOT";
        };
        String second = state == ScreenLogic.ChamberState.SUIT_REQUIRED ? "REQUIRED" : "ENTER";
        if (size == MiniMonitorSize.W3H1 || size == MiniMonitorSize.W2H1) {
            warning(c, size, w, h, state, first, second, blink ? color : dim(color, 0.35F));
            return;
        }
        readings(c, size, w, h, s, time, state, first + " " + second, color, blink ? color : dim(color, 0.35F));
    }

    private static void warning(Canvas c, MiniMonitorSize size, float w, float h, ScreenLogic.ChamberState state, String first,
                                String second, int fill) {
        c.rect(14, 14, w - 28, h - 28, fill);
        boolean wide = size == MiniMonitorSize.W3H1;
        float icon = wide ? 230 : 180;
        float cx = 14 + 28 + icon / 2;
        float left = cx + icon / 2 + 28;
        float room = w - 14 - 24 - left;
        float want = wide ? 150 : 110;
        float px = Math.min(Op.fit(c, first, want, room), Op.fit(c, second, want, room));
        int ink = state == ScreenLogic.ChamberState.DO_NOT_ENTER ? Op.WHITE : 0xFF0D0A05;
        icon(c, state, cx, h / 2, icon, ink, fill);
        float top = h / 2 - px * 0.8F;
        Op.tc(c, first, left + room / 2, top + px * 0.7F, px, ink);
        Op.tc(c, second, left + room / 2, top + px * 1.6F, px, ink);
    }

    private static void icon(Canvas c, ScreenLogic.ChamberState state, float cx, float cy, float size, int ink, int back) {
        float k = size / 100;
        switch (state) {
            case SAFE_TO_ENTER -> AlertEmblem.check(c, cx, cy, k, ink);
            case SUIT_REQUIRED -> {
                for (int i = 0; i < 3; i++) c.arc(cx, cy, 15 * k, 48 * k, -30 + i * 120, 30 + i * 120, ink);
                c.disc(cx, cy, 9.5F * k, ink);
            }
            case DO_NOT_ENTER -> {
                c.disc(cx, cy, 48 * k, ink);
                c.rect(cx - 33 * k, cy - 9 * k, 66 * k, 18 * k, back);
            }
        }
    }

    private static void readings(Canvas c, MiniMonitorSize size, float w, float h, Snapshot s, float time,
                                 ScreenLogic.ChamberState state, String banner, int color, int bannerColor) {
        double dose = switch (state) {
            case SAFE_TO_ENTER -> 0.3;
            case SUIT_REQUIRED -> 14.0 + 3 * Math.sin(time / 7.0);
            case DO_NOT_ENTER -> 180 + 20 * Math.sin(time / 3.0);
        };
        int ic = MonitorScreens.integrityColor(s.integrity());
        Op.F temp = Op.F.temp("CORE TEMP  TI-101", s.temp(), MonitorScreens.tempState(s.temp()));
        Op.F pressure = new Op.F("PRESSURE  PI-102", MonitorScreens.num(s.pressure()), "KPA", MonitorScreens.pressureState(s.pressure()));
        Op.F stress = new Op.F("STRESS  SI-103", s.stressErr() ? "ERR" : Op.pct(s.stress()), s.stressErr() ? "" : "%",
                s.stressErr() ? 2 : MonitorScreens.stressState(s.stress()));
        Op.F integrity = s.auxiliaryShielding() ? new Op.F("INTEGRITY  ZI-104", "AUX", "", 0, Op.AUX_YELLOW)
                : new Op.F("INTEGRITY  ZI-104", Op.pct(s.integrity()), "%", ic == RED ? 2 : ic == AMBER ? 1 : 0);
        Op.F fuel = new Op.F("FUEL  LI-201", Op.pct(s.fuel()), "%", s.fuel() < 20 ? 1 : 0);
        Op.F output = new Op.F("OUTPUT  JI-202", MonitorScreens.num(s.powerMw()), "MW", 0);
        Op.F overclock = new Op.F("OVERCLOCK  SC-203", Op.pct(s.overclock()), "%", 0);
        Op.F doseF = new Op.F("DOSE  RE-905", String.format(Locale.ROOT, "%.1f", dose), "uSv/H",
                state == ScreenLogic.ChamberState.SAFE_TO_ENTER ? 0 : state == ScreenLogic.ChamberState.SUIT_REQUIRED ? 1 : 2);
        boolean footer = h >= 500;
        float y = Op.chrome(c, w, h, "REACTOR CHAMBER ENTRY", s.alertCode(), null, 0, "ZARYA - REACTOR CHAMBER ENTRY", footer);
        float y1 = Op.bottom(h, footer);
        boolean big = size == MiniMonitorSize.W3H2;
        float bh = big ? 300 : 112;
        float stripe = big ? 26 : 12;
        Op.box(c, 14, y, w - 28, bh, Op.PAN, color, 3);
        Op.stripes(c, 14, y, w - 28, stripe);
        Op.stripes(c, 14, y + bh - stripe, w - 28, stripe);
        if (big) {
            float px = Op.fit(c, banner, 130, w - 90);
            Op.tc(c, banner, w / 2, y + bh / 2 + px * 0.36F, px, bannerColor);
            Op.grid(c, 14, y + bh + 10, w - 28, y1 - y - bh - 10,
                    new Op.F[]{temp, fuel, pressure, output, stress, overclock, integrity, doseF}, 4, 14, 30);
            return;
        }
        int cut = banner.lastIndexOf(' ');
        String a = banner.substring(0, cut);
        String b = banner.substring(cut + 1);
        float px = Math.min(Op.fit(c, a, 42, w - 50), Op.fit(c, b, 42, w - 50));
        Op.tc(c, a, w / 2, y + 50, px, bannerColor);
        Op.tc(c, b, w / 2, y + 92, px, bannerColor);
        Op.grid(c, 14, y + bh + 8, w - 28, y1 - y - bh - 8, new Op.F[]{doseF, temp, pressure, stress, integrity}, 1, 6, 22);
    }
}
