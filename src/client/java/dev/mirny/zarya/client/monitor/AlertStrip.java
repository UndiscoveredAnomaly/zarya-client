package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.BG;
import static dev.mirny.zarya.client.monitor.MonitorScreens.INK;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;

import dev.mirny.zarya.block.MiniMonitorSize;
import dev.mirny.zarya.common.AlertCode;

final class AlertStrip {
    private static final int BLACK_BG = 0xFF050505;
    private static final float CALM_MIX = 0.2F;

    interface Body {
        void draw(Canvas c, int h);
    }

    private AlertStrip() {
    }

    static int height(MiniMonitorSize size) {
        return size == MiniMonitorSize.W3H2 ? 14 : 12;
    }

    static void withStrip(Canvas c, MiniMonitorSize size, int w, int h, AlertCode code, Body body) {
        int strip = height(size);
        draw(c, size, w, code);
        body.draw(new Shifted(c, strip), h - strip);
    }

    static void draw(Canvas c, MiniMonitorSize size, int w, AlertCode code) {
        int height = height(size);
        float scale = size == MiniMonitorSize.W3H2 ? 1F : 0.9F;
        int color = 0xFF000000 | code.rgb();
        boolean epsilon = code == AlertCode.EPSILON;
        boolean calm = code.tier() == AlertCode.Tier.CALM;
        int bg = epsilon ? BLACK_BG : calm ? mix(color, BG, CALM_MIX) : color;
        int ink = epsilon ? RED : calm ? color : INK;
        float edge = DressingScreens.edge(size);
        float y = (height - 9 * scale) / 2;
        c.layer(1);
        c.rect(0, 0, w, height, bg);
        if (epsilon) c.rect(0, height - 1.5F, w, 1.5F, RED);
        c.layer(2);
        c.text(code.title(), edge, y, scale, ink);
        if (size == MiniMonitorSize.W3H2 || size == MiniMonitorSize.W3H1) {
            float used = c.textWidth(code.title(), scale) + 14;
            float room = w - 2 * edge - used;
            if (c.textWidth(code.strip(), DressingScreens.MIN_TEXT) <= room) {
                float fit = MiniScreens.fit(c, code.strip(), scale, room);
                c.textRight(code.strip(), w - edge, (height - 9 * fit) / 2, fit, ink);
            }
        }
    }

    static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) * t + ((b >> 16) & 0xFF) * (1 - t));
        int g = Math.round(((a >> 8) & 0xFF) * t + ((b >> 8) & 0xFF) * (1 - t));
        int bl = Math.round((a & 0xFF) * t + (b & 0xFF) * (1 - t));
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }

    private record Shifted(Canvas inner, float dy) implements Canvas {
        @Override
        public void layer(int layer) {
            inner.layer(layer);
        }

        @Override
        public void rect(float x, float y, float w, float h, int argb) {
            inner.rect(x, y + dy, w, h, argb);
        }

        @Override
        public void tri(float x0, float y0, float x1, float y1, float x2, float y2, int argb) {
            inner.tri(x0, y0 + dy, x1, y1 + dy, x2, y2 + dy, argb);
        }

        @Override
        public void text(String text, float x, float y, float scale, int argb) {
            inner.text(text, x, y + dy, scale, argb);
        }

        @Override
        public float textWidth(String text, float scale) {
            return inner.textWidth(text, scale);
        }
    }
}
