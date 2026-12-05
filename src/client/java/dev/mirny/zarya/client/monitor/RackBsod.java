package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.client.RackFire;
import dev.mirny.zarya.common.ReactorConstants;
import java.util.Locale;

final class RackBsod {
    private static final int BLUE = 0xFF0000AA;
    private static final int TEXT = 0xFFE8E8F0;
    private static final int DARK = 0xFF020304;

    private static final float SCALE = 0.6F;
    private static final float LINE = 6.6F;
    private static final float MARGIN = 6;
    private static final double SLOTS = 9;

    private static final String[] PARAGRAPHS = {
            "A problem has been detected and the mainframe has been shut down to prevent damage to the facility.",
            "WHEA_UNCORRECTABLE_ERROR",
            "Restart the mainframe. If this screen appears again, check that all hardware is properly installed.",
            "Technical information:",
            "*** STOP: 0x00000124 (0x00000004, 0xA0000175, 0x0000C0DE, 0xDEAD0000)",
            "Beginning dump of physical memory"};

    private RackBsod() {
    }

    static double crash(long pos) {
        return 8 + 8 * RackFire.unit(pos, 10);
    }

    static double death(long pos) {
        return 30 + 50 * RackFire.unit(pos, 11);
    }

    private static int seed(long pos) {
        return (int) (pos ^ (pos >>> 32)) + 64;
    }

    static MonitorBsod.Frame frame(long pos, double age) {
        return frame(pos, age, crash(pos), death(pos));
    }

    static MonitorBsod.Frame frame(long pos, double age, double crash, double death) {
        if (age < crash) return MonitorBsod.Frame.EMERGENCY;
        if (age >= death) return MonitorBsod.Frame.DEAD;
        if (age < crash + ReactorConstants.BSOD_SETTLE) return MonitorBsod.Frame.BLACK;
        int slot = (int) (age * SLOTS);
        if (MonitorBsod.random(slot, seed(pos), 0) >= MonitorBsod.flickerChance(age, death)) return MonitorBsod.Frame.SHOWING;
        return MonitorBsod.random(slot, seed(pos), 1) < 0.5 ? MonitorBsod.Frame.BLACK : MonitorBsod.Frame.GLITCH;
    }

    static void draw(Canvas c, long pos, int w, int h, double age) {
        draw(c, pos, w, h, age, 1F);
    }

    static void draw(Canvas c, long pos, int w, int h, double age, float zoom) {
        draw(c, pos, w, h, age, zoom, crash(pos), death(pos));
    }

    static void draw(Canvas c, long pos, int w, int h, double age, float zoom, double crash, double death) {
        MonitorBsod.Frame frame = frame(pos, age, crash, death);
        c.layer(0);
        if (frame == MonitorBsod.Frame.DEAD || frame == MonitorBsod.Frame.BLACK || frame == MonitorBsod.Frame.EMERGENCY) {
            c.rect(0, 0, w, h, DARK);
            return;
        }
        c.rect(0, 0, w, h, BLUE);
        int slot = (int) (age * SLOTS);
        int seed = seed(pos);
        float shift = frame == MonitorBsod.Frame.GLITCH ? (float) (MonitorBsod.random(slot, seed, 2) - 0.5) * 12 * zoom : 0;
        text(c, w, h, age - crash, shift, zoom);
        if (frame == MonitorBsod.Frame.GLITCH) {
            c.layer(2);
            for (int i = 0; i < 3; i++) {
                float bar = (2 + (float) MonitorBsod.random(slot, seed, 6 + i) * 7) * zoom;
                float y = (float) MonitorBsod.random(slot, seed, 3 + i) * (h - bar);
                c.rect(0, y, w, bar, i == 0 ? TEXT : DARK);
            }
        }
    }

    private static void text(Canvas c, int w, int h, double age, float shift, float zoom) {
        c.layer(1);
        float margin = MARGIN * zoom;
        float x = margin + shift;
        float maxWidth = w - 2 * margin;
        float y = margin;
        for (String paragraph : PARAGRAPHS) {
            y = lines(c, paragraph, x, y, maxWidth, h, zoom);
            y += LINE * zoom * 0.5F;
        }
        int percent = (int) Math.min(100, age / 0.6);
        y = lines(c, String.format(Locale.ROOT, "Dumping physical memory to disk:  %d", percent), x, y, maxWidth, h, zoom);
        if (percent >= 100) {
            lines(c, "Physical memory dump complete. Contact your system administrator.", x, y, maxWidth, h, zoom);
        }
    }

    private static float lines(Canvas c, String paragraph, float x, float y, float maxWidth, int h, float zoom) {
        float scale = SCALE * zoom;
        for (String line : MonitorBsod.wrap(c, paragraph, maxWidth, scale)) {
            if (y + 9 * scale <= h - MARGIN * zoom) c.text(line, x, y, scale, TEXT);
            y += LINE * zoom;
        }
        return y;
    }
}
