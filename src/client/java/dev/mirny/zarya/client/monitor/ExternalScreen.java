package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;

import dev.mirny.zarya.block.MiniMonitorSize;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

final class ExternalScreen {
    private ExternalScreen() {
    }

    static void draw(Canvas raw, MiniMonitorSize size, int fw, int fh, Snapshot s, float time) {
        Canvas c = Op.hi(raw, Op.MINI_SCALE);
        float w = fw * Op.MINI_SCALE;
        float h = fh * Op.MINI_SCALE;
        c.rect(0, 0, w, h, Op.BG);
        ScreenLogic.Weather weather = ScreenLogic.weather(time);
        boolean footer = h >= 500;
        float y = Op.chrome(c, w, h, "EXTERNAL CONDITIONS", s.alertCode(), null, 0, "DATUM - MIRNY STATION WEATHER MAST", footer);
        float y1 = Op.bottom(h, footer);
        boolean big = size == MiniMonitorSize.W3H2;
        Op.F[] f = {
                new Op.F(big ? "OUTSIDE TEMPERATURE  TE-901" : "OUTSIDE TEMPERATURE", String.format(Locale.ROOT, "%+.1f", weather.tempC()), "C", 0),
                new Op.F(big ? "WIND  WS-902" : "WIND", String.format(Locale.ROOT, "%.1f", weather.windMs()), "M/S " + weather.windDirName(), 0),
                new Op.F(big ? "VISIBILITY  VI-903" : "VISIBILITY", String.format(Locale.ROOT, "%.1f", weather.visibilityKm()), "KM", 0),
                new Op.F(big ? "BACKGROUND DOSE  RE-904" : "BACKGROUND DOSE", String.format(Locale.ROOT, "%.2f", weather.dose()), "uSv/H", 0)};
        if (!big) {
            Op.grid(c, 14, y, w - 28, y1 - y, f, size == MiniMonitorSize.W1H2 ? 1 : 2, 12, 26);
            return;
        }
        float tiles = 370;
        Op.grid(c, 14, y, w - 28, tiles, f, 2, 12, 32);
        float gy = y + tiles + 12;
        float gh = y1 - gy;
        Op.blk(c, 14, gy, w - 28, gh, "TEMPERATURE  LAST 4 MIN", 26);
        float px = 80;
        float pw = w - 112;
        float py = gy + 58;
        float ph = gh - 92;
        int n = 60;
        double[] v = new double[n];
        double lo = Double.MAX_VALUE;
        double hi = -Double.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            v[i] = ScreenLogic.weather(time - 240 + 240F * i / (n - 1)).tempC();
            lo = Math.min(lo, v[i]);
            hi = Math.max(hi, v[i]);
        }
        double mid = (lo + hi) / 2;
        double span = Math.max(2, hi - lo + 1);
        lo = Math.floor(mid - span / 2);
        hi = Math.ceil(mid + span / 2);
        for (int i = 0; i <= 2; i++) Op.hline(c, px, px + pw, py + i * ph / 2, 1, Op.DIM);
        for (int i = 0; i <= 4; i++) Op.tc(c, i == 4 ? "NOW" : "-" + (4 - i) + " MIN", px + i * pw / 4, py + ph + 26, 20, Op.DIM2);
        Op.tr(c, String.format(Locale.ROOT, "%.0f", hi), px - 10, py + 7, 20, Op.TX);
        Op.tr(c, String.format(Locale.ROOT, "%.0f", lo), px - 10, py + ph + 7, 20, Op.TX);
        for (int i = 1; i < n; i++) {
            float xa = px + (i - 1) * pw / (n - 1);
            float xb = px + i * pw / (n - 1);
            float ya = py + ph - (float) ((v[i - 1] - lo) / (hi - lo)) * ph;
            float yb = py + ph - (float) ((v[i] - lo) / (hi - lo)) * ph;
            Op.line(c, xa, ya, xb, yb, 3, Op.FV);
        }
    }
}
