package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;

import dev.mirny.zarya.block.MiniMonitorSize;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

final class ExternalScreen {
    private static final String[] LABEL = {"OUTSIDE TEMPERATURE", "WIND", "VISIBILITY", "BACKGROUND DOSE"};
    private static final String[] SHORT = {"TEMP", "WIND", "VIS", "DOSE"};
    private static final String[] TALL = {"OUTSIDE TEMP", "WIND", "VISIBILITY", "BACKGROUND DOSE"};

    private ExternalScreen() {
    }

    static void draw(Canvas c, MiniMonitorSize size, int w, int h, Snapshot s, float time) {
        ScreenLogic.Weather weather = ScreenLogic.weather(time);
        String[] value = {
                String.format(Locale.ROOT, "%+.1f C", weather.tempC()),
                String.format(Locale.ROOT, "%.1f M/S %s", weather.windMs(), weather.windDirName()),
                String.format(Locale.ROOT, "%.1f KM", weather.visibilityKm()),
                String.format(Locale.ROOT, "%.2f uSv/H", weather.dose())};
        int[] color = {WHITE, WHITE, WHITE, CYAN};
        float top = DressingScreens.header(c, size, w, "EXTERNAL CONDITIONS", "EXTERNAL\nCONDITIONS", CYAN, null, 0);
        float edge = DressingScreens.edge(size);

        switch (size) {
            case W3H2 -> {
                for (int i = 0; i < LABEL.length; i++) {
                    DressingScreens.row(c, edge, w - edge, top + 2 + i * 20, LABEL[i], value[i], color[i], 1.35F);
                }
                trend(c, w, 134, 56, time);
                DressingScreens.footer(c, w, h, "DATUM - MIRNY STATION WEATHER MAST", s);
            }
            case W3H1 -> {
                float mid = w / 2F + 4;
                for (int i = 0; i < 2; i++) {
                    DressingScreens.row(c, edge, mid - 10, top + 10 + i * 28, SHORT[i], value[i], color[i], 1.2F);
                    DressingScreens.row(c, mid, w - edge, top + 10 + i * 28, SHORT[i + 2], value[i + 2], color[i + 2], 1.2F);
                }
            }
            case W2H1 -> {
                for (int i = 0; i < SHORT.length; i++) {
                    DressingScreens.row(c, edge, w - edge, top + 8 + i * 20, SHORT[i], value[i], color[i], 1F);
                }
            }
            case W1H2 -> {
                for (int i = 0; i < TALL.length; i++) {
                    DressingScreens.reading(c, edge, top + 6 + i * 40, w - 2 * edge, TALL[i], value[i], color[i]);
                }
            }
        }
    }

    private static void trend(Canvas c, int w, float top, float height, float time) {
        float x0 = DressingScreens.MARGIN;
        float x1 = w - DressingScreens.MARGIN;
        c.layer(2);
        c.text("TEMPERATURE / LAST 4 MIN", x0, top - 12, 1F, GREY);
        c.layer(1);
        c.rect(x0, top, x1 - x0, height, FOOTER);
        c.layer(2);
        float prevX = x0;
        float prevY = top + height / 2;
        for (int i = 1; i <= 40; i++) {
            float f = i / 40F;
            float x = x0 + (x1 - x0) * f;
            double v = Math.sin((time - (1 - f) * 240) / 90.0);
            float y = top + height / 2F - (float) v * height * 0.38F;
            c.quad(prevX, prevY - 0.6F, x, y - 0.6F, x, y + 0.6F, prevX, prevY + 0.6F, CYAN);
            prevX = x;
            prevY = y;
        }
    }
}
