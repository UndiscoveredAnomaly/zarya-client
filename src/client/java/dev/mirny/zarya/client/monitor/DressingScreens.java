package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.BG;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER_TEXT;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.LED_OFF;
import static dev.mirny.zarya.client.monitor.MonitorScreens.LED_ON;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;

import dev.mirny.zarya.block.MiniMonitorContent;
import dev.mirny.zarya.block.MiniMonitorSize;
import dev.mirny.zarya.block.MiniMonitorVariant;
import dev.mirny.zarya.client.RackFire;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.Snapshot;
import java.util.List;

public final class DressingScreens {
    static final int MARGIN = 12;
    static final int DARK = 0xFF020304;
    static final float MIN_TEXT = 0.8F;
    static final float FOOTER_HEIGHT = 18;

    private DressingScreens() {
    }

    public static void draw(Canvas c, MiniMonitorVariant variant, Snapshot s, float time, double bsodAge, long pos) {
        int w = variant.faceWidth();
        int h = variant.faceHeight();
        MiniMonitorSize size = variant.size();
        if (s.outcome() == Outcome.KABOOM.ordinal()) {
            dark(c, w, h);
            return;
        }
        if (s.meltdown() == Meltdown.P4.ordinal() && bsodAge >= 0
                && RackBsod.frame(pos, bsodAge, crash(pos), death(pos)) != MonitorBsod.Frame.EMERGENCY) {
            RackBsod.draw(c, pos, w, h, bsodAge, Math.max(0.55F, w / (float) RackScreen.W), crash(pos), death(pos));
            return;
        }
        c.layer(0);
        c.rect(0, 0, w, h, BG);
        switch (variant.content()) {
            case FACILITY -> FacilityScreen.draw(c, size, w, h, s, time, bsodAge);
            case EVACUATION -> AlertStrip.withStrip(c, size, w, h, s.alertCode(), (shifted, hh) -> EvacuationScreen.draw(shifted, size, w, hh, s));
            case NOTICE -> AlertStrip.withStrip(c, size, w, h, s.alertCode(), (shifted, hh) -> NoticeScreen.draw(shifted, size, w, hh, s, time));
            case EXTERNAL -> ExternalScreen.draw(c, size, w, h, s, time);
            case NO_SIGNAL -> NoSignalScreen.draw(c, w, h, time);
            case CHAMBER -> ChamberScreen.draw(c, size, w, h, s, time);
            default -> {
            }
        }
    }

    public static boolean isDressing(MiniMonitorContent content) {
        return content.dressing();
    }

    static void dark(Canvas c, int w, int h) {
        c.layer(0);
        c.rect(0, 0, w, h, DARK);
    }

    static double crash(long pos) {
        return 48 + 8 * RackFire.unit(pos, 30);
    }

    static double death(long pos) {
        return 92 + 34 * RackFire.unit(pos, 31);
    }

    static float edge(MiniMonitorSize size) {
        return switch (size) {
            case W3H2, W3H1 -> MARGIN;
            case W2H1 -> 10;
            case W1H2 -> 8;
        };
    }

    static float header(Canvas c, MiniMonitorSize size, int w, String title, String tallTitle, int accent, String status,
                        int statusColor) {
        c.layer(1);
        float edge = edge(size);
        switch (size) {
            case W3H2 -> {
                float room = w - 2 * edge - (status == null ? 0 : c.textWidth(status, 1.4F) + 14);
                float scale = MiniScreens.fit(c, title, 2.2F, room);
                c.text(title, edge, 8, scale, accent);
                c.rect(edge, 29, c.textWidth(title, scale) + 10, 2.5F, accent);
                if (status != null) c.textRight(status, w - edge, 14, 1.4F, statusColor);
                return 38;
            }
            case W3H1 -> {
                float room = w - 2 * edge - (status == null ? 0 : c.textWidth(status, 1.4F) + 14);
                float scale = MiniScreens.fit(c, title, 1.6F, room);
                c.text(title, edge, 6, scale, accent);
                c.rect(edge, 21, c.textWidth(title, scale) + 8, 2, accent);
                if (status != null) c.textRight(status, w - edge, 7, 1.4F, statusColor);
                return 29;
            }
            case W2H1 -> {
                float room = w - 2 * edge - (status == null ? 0 : c.textWidth(status, 1.1F) + 10);
                float scale = MiniScreens.fit(c, title, 1.2F, room);
                c.text(title, edge, 6, scale, accent);
                c.rect(edge, 17, c.textWidth(title, scale) + 8, 2, accent);
                if (status != null) c.textRight(status, w - edge, 7, 1.1F, statusColor);
                return 24;
            }
            default -> {
                String[] lines = tallTitle.split("\n");
                for (int i = 0; i < lines.length; i++) {
                    c.text(lines[i], edge, 5 + 12 * i, MiniScreens.fit(c, lines[i], 1.5F, w - 2 * edge), accent);
                }
                c.rect(edge, 31, w - 2 * edge, 2, accent);
                return 38;
            }
        }
    }

    static void footer(Canvas c, int w, int h, String text, Snapshot s) {
        c.layer(1);
        c.rect(0, h - FOOTER_HEIGHT, w, FOOTER_HEIGHT, FOOTER);
        c.layer(2);
        c.text(text, 10, h - 14, MiniScreens.fit(c, text, 1.2F, w - 70), FOOTER_TEXT);
        for (int i = 0; i < 3; i++) {
            c.rect(w - 50 + i * 14, h - 13, 10, 8, s.powerOn() ? LED_ON : LED_OFF);
        }
    }

    static void row(Canvas c, float x0, float x1, float y, String label, String value, int color, float scale) {
        c.layer(2);
        c.text(label, x0, y, scale, GREY);
        c.textRight(value, x1, y, MiniScreens.fit(c, value, scale, Math.max(8, x1 - x0 - c.textWidth(label, scale) - 6)),
                color);
    }

    static void reading(Canvas c, float x, float y, float w, String label, String value, int color) {
        c.layer(2);
        c.text(label, x, y, MiniScreens.fit(c, label, 1F, w), GREY);
        c.text(value, x, y + 9.5F, MiniScreens.fit(c, value, 1.2F, w), color);
    }

    static void fitted(Canvas c, String text, float x, float y, float wanted, float maxWidth, int color) {
        c.layer(2);
        c.text(text, x, y, MiniScreens.fit(c, text, wanted, maxWidth), color);
    }

    static float centered(Canvas c, int w, float y, String text, float wanted, int color) {
        float scale = MiniScreens.fit(c, text, wanted, w - 2 * MARGIN);
        c.layer(2);
        c.textCentered(text, w / 2F, y, scale, color);
        return y + 9 * scale + 5;
    }

    static void wrapped(Canvas c, String text, float x, float y, float maxWidth, float scale, float lineHeight,
                        int color, int maxLines) {
        c.layer(2);
        List<String> lines = MonitorBsod.wrap(c, text, maxWidth, scale);
        int n = Math.min(lines.size(), maxLines);
        for (int i = 0; i < n; i++) {
            String line = lines.get(i);
            if (i == n - 1 && lines.size() > n) line = MiniScreens.clip(c, line + "..", scale, maxWidth);
            c.text(line, x, y + i * lineHeight, scale, color);
        }
    }

    static void takeover(Canvas c, int w, int h, int bg, int accent) {
        c.layer(0);
        c.rect(0, 0, w, h, bg);
        c.layer(1);
        c.rect(0, 0, w, 3, accent);
        c.rect(0, h - 3, w, 3, accent);
    }

    static void arrowRight(Canvas c, float cx, float cy, float size, int color) {
        float half = size / 2;
        float shaft = size * 0.3F;
        float neck = cx + half * 0.05F;
        c.layer(2);
        c.rect(cx - half, cy - shaft / 2, neck - (cx - half), shaft, color);
        c.tri(neck, cy - half * 0.9F, neck, cy + half * 0.9F, cx + half, cy, color);
    }

    static void arrowUp(Canvas c, float cx, float cy, float size, int color) {
        float half = size / 2;
        float shaft = size * 0.3F;
        float neck = cy - half * 0.05F;
        c.layer(2);
        c.rect(cx - shaft / 2, neck, shaft, cy + half - neck, color);
        c.tri(cx - half * 0.9F, neck, cx + half * 0.9F, neck, cx, cy - half, color);
    }

    static void hazard(Canvas c, float x, float y, float w, float h) {
        c.layer(1);
        c.rect(x, y, w, h, 0xFF161000);
        c.layer(2);
        float band = 9;
        float gap = 9;
        float step = band + gap;
        for (float yy = y; yy < y + h; yy += 4) {
            float rowH = Math.min(4, y + h - yy);
            float shift = ((yy - y) * 1.4F) % step;
            for (float sx = x - step + shift; sx < x + w; sx += step) {
                float x0 = Math.max(x, sx);
                float x1 = Math.min(x + w, sx + band);
                if (x1 > x0) c.rect(x0, yy, x1 - x0, rowH, AMBER);
            }
        }
        c.layer(1);
        c.rect(x, y, w, 1.5F, 0xFF000000);
        c.rect(x, y + h - 1.5F, w, 1.5F, 0xFF000000);
    }

    static String shortStage(ScreenLogic.EvacStage stage) {
        return switch (stage) {
            case CLOSED -> "CLOSED";
            case INBOUND -> "TRAIN INBOUND";
            case ARRIVING -> "ARRIVING";
            case BOARDING -> "BOARDING";
            case DOORS_CLOSING -> "DOORS CLOSING";
            case DEPARTED -> "DEPARTED";
        };
    }

    static String countdown(double seconds) {
        int s = (int) Math.ceil(Math.max(0, seconds));
        return String.format(java.util.Locale.ROOT, "T-%02d:%02d", s / 60, s % 60);
    }

    static int powerColor(Snapshot s) {
        return switch (s.powerSource()) {
            case "OFFLINE" -> RED;
            case "AUXILIARY" -> AMBER;
            default -> GREEN;
        };
    }

    static String powerWord(Snapshot s) {
        return s.powerSource();
    }
}
