package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.block.MonitorKind;
import dev.mirny.zarya.common.ReactorConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class MonitorBsod {
    private static final int BLUE = 0xFF0000AA;
    private static final int TEXT = 0xFFE8E8F0;
    private static final int DARK = 0xFF020304;

    private static final float MARGIN = 26;
    private static final float TOP = 22;
    private static final float SCALE = 1.4F;
    private static final float LINE = 13.5F;

    private static final double SLOTS = 9;
    private static final double FAILING_FOR = 20;
    private static final double IDLE_CHANCE = 0.015;
    private static final double DYING_CHANCE = 0.85;
    private static final double LAST_GASP = 3;

    private static final String[] PARAGRAPHS = {
            "A problem has been detected and the DATUM mainframe has been shut down to prevent damage to the facility.",
            "WHEA_UNCORRECTABLE_ERROR",
            "If this is the first time you have seen this Stop error screen, restart the mainframe. If this screen "
                    + "appears again, check that all hardware is properly installed and disable any recently added components.",
            "Technical information:",
            "*** STOP: 0x00000124 (0x00000004, 0xA0000175, 0x0000C0DE, 0xDEAD0000)",
            "***  datum_core.sys - Address F7E3A1B0 base at F7E32000, DateStamp 3f7a21c9",
            "Beginning dump of physical memory"};

    private MonitorBsod() {
    }

    private static final double NEVER = 1e9;

    static double crash(MonitorKind kind) {
        return switch (kind) {
            case COOLING -> 8.6;
            case CBL_1_4 -> 10.9;
            case AUXILIARY -> 12.7;
            case CBL_5_8 -> 14.3;
            case CENTRAL -> 15.8;
            case SHIFT_STATUS, UPGRADE_SHOP, FACILITY_STATUS -> NEVER;
        };
    }

    static double death(MonitorKind kind) {
        return switch (kind) {
            case COOLING -> 30;
            case CBL_5_8 -> 42;
            case CBL_1_4 -> 55;
            case AUXILIARY -> 67;
            case CENTRAL -> 80;
            case SHIFT_STATUS, UPGRADE_SHOP, FACILITY_STATUS -> NEVER;
        };
    }

    static double flickerChance(double age, double death) {
        double u = Math.max(0, Math.min(1, (age - (death - FAILING_FOR)) / FAILING_FOR));
        double chance = IDLE_CHANCE + (DYING_CHANCE - IDLE_CHANCE) * u * u;
        return death - age < LAST_GASP ? Math.max(chance, 0.92) : chance;
    }

    enum Frame { EMERGENCY, SHOWING, BLACK, GLITCH, DEAD }

    static Frame frame(MonitorKind kind, double age) {
        double death = death(kind);
        double crash = crash(kind);
        if (age < crash) return Frame.EMERGENCY;
        if (age >= death) return Frame.DEAD;
        if (age < crash + ReactorConstants.BSOD_SETTLE) return Frame.BLACK;
        int slot = (int) (age * SLOTS);
        if (random(slot, kind, 0) >= flickerChance(age, death)) return Frame.SHOWING;
        return random(slot, kind, 1) < 0.5 ? Frame.BLACK : Frame.GLITCH;
    }

    static void draw(Canvas c, MonitorKind kind, double age) {
        Frame frame = frame(kind, age);
        c.layer(0);
        if (frame == Frame.DEAD || frame == Frame.BLACK || frame == Frame.EMERGENCY) {
            c.rect(0, 0, MonitorScreens.W, MonitorScreens.H, DARK);
            return;
        }
        c.rect(0, 0, MonitorScreens.W, MonitorScreens.H, BLUE);
        int slot = (int) (age * SLOTS);
        float shift = frame == Frame.GLITCH ? (float) (random(slot, kind, 2) - 0.5) * 36 : 0;
        text(c, age - crash(kind), shift);
        if (frame == Frame.GLITCH) {
            c.layer(2);
            for (int i = 0; i < 3; i++) {
                float bar = 4 + (float) random(slot, kind, 6 + i) * 16;
                float y = (float) random(slot, kind, 3 + i) * (MonitorScreens.H - bar);
                c.rect(0, y, MonitorScreens.W, bar, i == 0 ? TEXT : DARK);
            }
        }
    }

    private static void text(Canvas c, double age, float shift) {
        c.layer(1);
        float x = MARGIN + shift;
        float maxWidth = MonitorScreens.W - 2 * MARGIN;
        float y = TOP;
        for (String paragraph : PARAGRAPHS) {
            for (String line : wrap(c, paragraph, maxWidth)) {
                c.text(line, x, y, SCALE, TEXT);
                y += LINE;
            }
            y += LINE * 0.6F;
        }
        int percent = (int) Math.min(100, age / 0.6);
        c.text(String.format(Locale.ROOT, "Dumping physical memory to disk:  %d", percent), x, y, SCALE, TEXT);
        y += LINE;
        if (percent >= 100) {
            for (String line : wrap(c, "Physical memory dump complete. Contact your system administrator or technical "
                    + "support group for further assistance.", maxWidth)) {
                c.text(line, x, y, SCALE, TEXT);
                y += LINE;
            }
        }
    }

    private static List<String> wrap(Canvas c, String text, float maxWidth) {
        return wrap(c, text, maxWidth, SCALE);
    }

    static List<String> wrap(Canvas c, String text, float maxWidth, float scale) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String trial = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && c.textWidth(trial, scale) > maxWidth) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(trial);
            }
        }
        if (!line.isEmpty()) lines.add(line.toString());
        return lines;
    }

    static double random(int slot, MonitorKind kind, int salt) {
        return random(slot, kind.ordinal(), salt);
    }

    static double random(int slot, int seed, int salt) {
        int h = slot * 0x9E3779B1 ^ (seed + 1) * 0x85EBCA6B ^ (salt + 1) * 0xC2B2AE35;
        h ^= h >>> 15;
        h *= 0x2C1B3C6D;
        h ^= h >>> 12;
        h *= 0x297A2D39;
        h ^= h >>> 15;
        return (h & 0xFFFFFF) / (double) 0x1000000;
    }
}
