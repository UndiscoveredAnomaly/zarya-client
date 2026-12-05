package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.block.MiniMonitorSize;
import dev.mirny.zarya.block.MonitorKind;
import dev.mirny.zarya.common.ReactorConstants;
import java.util.Locale;

final class MiniBsod {
    private static final int BLUE = 0xFF0000AA;
    private static final int TEXT = 0xFFE8E8F0;
    private static final int DARK = 0xFF020304;

    private static final float SCALE = 1F;
    private static final float LINE = 10.5F;
    private static final double SLOTS = 9;

    private static final String P1 = "A problem has been detected and the DATUM mainframe has been shut down to prevent damage to the facility.";
    private static final String STOP = "*** STOP: 0x00000124 (0x00000004, 0xA0000175, 0x0000C0DE, 0xDEAD0000)";

    private static final String[] FULL = {
            P1,
            "WHEA_UNCORRECTABLE_ERROR",
            "If this is the first time you have seen this Stop error screen, restart the mainframe. If this screen "
                    + "appears again, check that all hardware is properly installed.",
            "Technical information:",
            STOP,
            "***  zarya_core.sys - Address F7E3A1B0 base at F7E32000, DateStamp 3f7a21c9",
            "Beginning dump of physical memory"};
    private static final String[] STRIP = {P1, "WHEA_UNCORRECTABLE_ERROR", STOP};
    private static final String[] SMALL = {
            "A problem has been detected and the mainframe has been shut down.",
            "WHEA_UNCORRECTABLE_ERROR",
            "*** STOP: 0x00000124"};
    private static final String[] TALL = {
            "A problem has been detected and the mainframe has been shut down.",
            "WHEA_ UNCORRECTABLE_ ERROR",
            STOP,
            "Beginning dump of physical memory"};

    private MiniBsod() {
    }

    static double crash(MiniMonitorSize size) {
        return switch (size) {
            case W3H1 -> 9.7;
            case W2H1 -> 11.8;
            case W3H2 -> 13.5;
            case W1H2 -> 15.1;
        };
    }

    static double death(MiniMonitorSize size) {
        return switch (size) {
            case W3H1 -> 36;
            case W3H2 -> 49;
            case W2H1 -> 61;
            case W1H2 -> 74;
        };
    }

    private static int seed(MiniMonitorSize size) {
        return MonitorKind.values().length + size.ordinal();
    }

    static MonitorBsod.Frame frame(MiniMonitorSize size, double age) {
        double death = death(size);
        double crash = crash(size);
        if (age < crash) return MonitorBsod.Frame.EMERGENCY;
        if (age >= death) return MonitorBsod.Frame.DEAD;
        if (age < crash + ReactorConstants.BSOD_SETTLE) return MonitorBsod.Frame.BLACK;
        int slot = (int) (age * SLOTS);
        if (MonitorBsod.random(slot, seed(size), 0) >= MonitorBsod.flickerChance(age, death)) return MonitorBsod.Frame.SHOWING;
        return MonitorBsod.random(slot, seed(size), 1) < 0.5 ? MonitorBsod.Frame.BLACK : MonitorBsod.Frame.GLITCH;
    }

    static void draw(Canvas c, MiniMonitorSize size, int w, int h, double age) {
        MonitorBsod.Frame frame = frame(size, age);
        c.layer(0);
        if (frame == MonitorBsod.Frame.DEAD || frame == MonitorBsod.Frame.BLACK || frame == MonitorBsod.Frame.EMERGENCY) {
            c.rect(0, 0, w, h, DARK);
            return;
        }
        c.rect(0, 0, w, h, BLUE);
        int slot = (int) (age * SLOTS);
        int seed = seed(size);
        float shift = frame == MonitorBsod.Frame.GLITCH ? (float) (MonitorBsod.random(slot, seed, 2) - 0.5) * Math.min(30, w / 6F) : 0;
        text(c, size, w, h, age - crash(size), shift);
        if (frame == MonitorBsod.Frame.GLITCH) {
            c.layer(2);
            for (int i = 0; i < 3; i++) {
                float y = (float) MonitorBsod.random(slot, seed, 3 + i) * h;
                float bar = 3 + (float) MonitorBsod.random(slot, seed, 6 + i) * 12;
                c.rect(0, y, w, bar, i == 0 ? TEXT : DARK);
            }
        }
    }

    private static void text(Canvas c, MiniMonitorSize size, int w, int h, double age, float shift) {
        c.layer(1);
        String[] paragraphs = switch (size) {
            case W3H2 -> FULL;
            case W3H1 -> STRIP;
            case W2H1 -> SMALL;
            case W1H2 -> TALL;
        };
        float margin = w < 150 ? 8 : 16;
        float x = margin + shift;
        float maxWidth = w - 2 * margin;
        float y = h < 150 ? 8 : 14;
        for (String paragraph : paragraphs) {
            for (String line : MonitorBsod.wrap(c, paragraph, maxWidth, SCALE)) {
                c.text(line, x, y, SCALE, TEXT);
                y += LINE;
            }
            y += LINE * 0.5F;
        }
        int percent = (int) Math.min(100, age / 0.6);
        boolean full = size == MiniMonitorSize.W3H2;
        for (String line : MonitorBsod.wrap(c, String.format(Locale.ROOT, full ? "Dumping physical memory to disk:  %d"
                : "Dumping memory:  %d", percent), maxWidth, SCALE)) {
            c.text(line, x, y, SCALE, TEXT);
            y += LINE;
        }
        if (percent >= 100) {
            String done = full ? "Physical memory dump complete. Contact your system administrator or technical support group for further assistance."
                    : "Memory dump complete.";
            for (String line : MonitorBsod.wrap(c, done, maxWidth, SCALE)) {
                c.text(line, x, y, SCALE, TEXT);
                y += LINE;
            }
        }
    }
}
