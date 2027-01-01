package dev.mirny.zarya.client;

import dev.mirny.zarya.common.ChemReading;
import dev.mirny.zarya.common.VitalsReading;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

public final class VitalsToast {
    private static final double SLIDE = 0.25;
    private static final double HOLD = 8;
    private static final int MARGIN = 8;
    private static final int WIDTH = 216;
    private static final int PAD = 9;
    private static final float SMALL = 0.75F;
    private static final int PANEL = 0xD1030509;
    private static final int LINE = 0x38FFFFFF;
    private static final int THIN = 0x1FFFFFFF;
    private static final int SWATCH = 0x59FFFFFF;
    private static final int NAME = 9;
    private static final int UNITS = 38;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int CREAM = 0xFFF1EDE6;
    private static final int LABEL = 0xFF8F8A80;
    private static final int SOFT = 0xFFD9D4CB;
    private static final int GREEN = 0xFF35D84A;
    private static final int YELLOW = 0xFFFFCC33;
    private static final int ORANGE = 0xFFFF9933;
    private static final int RED = 0xFFFF3333;
    private static final int[] SEVERITY = {YELLOW, ORANGE, RED};
    private static final String[] COLUMNS = {"BRUTE", "BURN", "TOXIN", "SUFF."};
    private static final int[] COLOURS = {RED, ORANGE, 0xFF00CC66, 0xFF33CCFF};
    private static final int[] RIGHT = {104, 132, 162, WIDTH - PAD};

    private static VitalsReading shown;
    private static ChemReading chems;
    private static long since;

    private final GuiGraphics g;
    private final Font font;

    private VitalsToast(GuiGraphics g, Font font) {
        this.g = g;
        this.font = font;
    }

    static void show(VitalsReading reading) {
        shown = reading;
        chems = null;
        since = Util.getMillis();
    }

    static void show(ChemReading reading) {
        shown = null;
        chems = reading;
        since = Util.getMillis();
    }

    static void clear() {
        shown = null;
        chems = null;
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (shown == null && chems == null || mc.player == null) return;
        double age = (Util.getMillis() - since) / 1000.0;
        double hold = HOLD;
        if (age > hold + SLIDE) {
            clear();
            return;
        }
        if (mc.options.hideGui || RecordMode.on()) return;
        double slide = age < SLIDE ? ease(age / SLIDE) : age < hold ? 1 : 1 - ease((age - hold) / SLIDE);
        int height = new VitalsToast(null, mc.font).layout();
        int room = mc.getWindow().getGuiScaledHeight() - 2 * MARGIN;
        float scale = Math.min(1F, room / (float) height);
        double x = mc.getWindow().getGuiScaledWidth() - MARGIN - WIDTH * scale + (WIDTH * scale + MARGIN + 2) * (1 - slide);
        double y = mc.getWindow().getGuiScaledHeight() - MARGIN - height * scale;
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        g.fill(0, 0, WIDTH, height, PANEL);
        g.renderOutline(0, 0, WIDTH, height, LINE);
        Dyslexia.enter();
        new VitalsToast(g, mc.font).layout();
        Dyslexia.leave();
        g.pose().popPose();
    }

    private static double ease(double v) {
        return 1 - Math.pow(1 - Math.min(1, v), 3);
    }

    private int layout() {
        return chems != null ? layout(chems) : layout(shown);
    }

    private int layout(ChemReading r) {
        int c = PAD;
        text(r.name().toUpperCase(Locale.ROOT), PAD, c, WHITE, 1);
        right(r.time(), WIDTH - PAD, c + 1, LABEL);
        c += 12;
        text("CHEMICALS", PAD, c, CREAM, SMALL);
        if (r.dead()) right("DECEASED", WIDTH - PAD, c, RED);
        c += 12;
        c = block("BLOOD", r.blood(), c);
        c = block("STOMACH", r.stomach(), c);
        if (!r.skin().isEmpty()) c = block("SKIN", r.skin(), c);
        if (!r.withdrawal().isEmpty()) {
            fill(0, c, WIDTH, LINE);
            c += 6;
            text("WITHDRAWAL", PAD, c, LABEL, SMALL);
            c += 10;
            for (String name : r.withdrawal()) {
                text(name, PAD + NAME, c, YELLOW, SMALL);
                c += 10;
            }
            c++;
        }
        return c + PAD - 5;
    }

    private int block(String title, List<ChemReading.Row> rows, int c) {
        fill(0, c, WIDTH, LINE);
        c += 6;
        text(title, PAD, c, LABEL, SMALL);
        if (rows.isEmpty()) right("None", WIDTH - PAD, c, LABEL);
        c += 10;
        for (ChemReading.Row row : rows) {
            if (g != null) {
                g.fill(PAD, c, PAD + 5, c + 5, SWATCH);
                g.pose().pushPose();
                g.pose().translate(PAD + 0.5F, c + 0.5F, 0);
                g.fill(0, 0, 4, 4, 0xFF000000 | row.color());
                g.pose().popPose();
            }
            text(row.name(), PAD + NAME, c, row.overdosing() ? RED : SOFT, SMALL);
            right(String.format(Locale.ROOT, "%.1f u", row.units()), WIDTH - PAD, c, row.overdosing() ? RED : CREAM);
            if (row.overdosing()) right("OVERDOSING", WIDTH - PAD - UNITS, c, RED);
            c += 10;
        }
        return c + 1;
    }

    private int layout(VitalsReading r) {
        int c = PAD;
        text(r.name().toUpperCase(Locale.ROOT), PAD, c, WHITE, 1);
        right(r.time(), WIDTH - PAD, c + 1, LABEL);
        c += 12;
        text(r.dead() ? "DECEASED" : r.percent() + "% HEALTHY", PAD, c, r.dead() || r.percent() <= 0 ? RED : r.percent() < 34 ? ORANGE : r.percent() < 67 ? YELLOW : GREEN, SMALL);
        c += 12;
        if (r.arrest()) {
            fill(0, c, WIDTH, LINE);
            c += 6;
            text("CARDIAC ARREST", PAD, c, RED, SMALL);
            c = wrapped("Repair tissue damage and apply defibrillation.", PAD, c + 9, SOFT) + 2;
        }
        if (r.dead()) {
            fill(0, c, WIDTH, LINE);
            c += 6;
            text("TIME OF DEATH", PAD, c, LABEL, SMALL);
            right(r.diedAt() + "  " + r.diedAgo(), WIDTH - PAD, c, CREAM);
            c += 10;
            text("BRAIN DAMAGE", PAD, c, LABEL, SMALL);
            right(r.brain() + " / 200", WIDTH - PAD, c, r.brain() >= 200 ? RED : YELLOW);
            c += 11;
        }
        fill(0, c, WIDTH, LINE);
        c += 6;
        for (int i = 0; i < COLUMNS.length; i++) right(COLUMNS[i], RIGHT[i], c, COLOURS[i]);
        c += 10;
        text("OVERALL", PAD, c, CREAM, SMALL);
        numbers(c, true, r.brute(), r.burn(), r.toxin(), r.suffocation());
        c += 10;
        for (VitalsReading.Part part : r.parts()) {
            fill(PAD, c, WIDTH - PAD, THIN);
            c += 4;
            text(part.name().toUpperCase(Locale.ROOT), PAD, c, SOFT, SMALL);
            numbers(c, false, part.brute(), part.burn(), part.toxin(), part.suffocation());
            c += 10;
            for (VitalsReading.Wound w : part.wounds()) {
                int colour = SEVERITY[Math.min(w.severity(), SEVERITY.length - 1)];
                text(w.name(), PAD + 6, c, colour, SMALL);
                right(w.severityLabel(), WIDTH - PAD, c, colour);
                c = wrapped(w.treatment(), PAD + 6, c + 8, LABEL) + 2;
            }
        }
        c++;
        if (!r.organs().isEmpty()) {
            fill(0, c, WIDTH, LINE);
            c += 6;
            for (VitalsReading.Organ o : r.organs()) {
                text(o.name().toUpperCase(Locale.ROOT), PAD, c, SOFT, SMALL);
                right(o.condition() + "  " + o.damage(), WIDTH - PAD, c, o.condition().startsWith("Mild") ? YELLOW : o.condition().startsWith("Severe") ? ORANGE : RED);
                c += 10;
            }
            c++;
        }
        if (!r.traumas().isEmpty()) {
            fill(0, c, WIDTH, LINE);
            c += 6;
            text("MENTAL TRAUMA", PAD, c, LABEL, SMALL);
            c += 10;
            for (String trauma : r.traumas()) c = wrapped(trauma, PAD + 6, c, YELLOW) + 1;
            c++;
        }
        if (r.dose() > 0) {
            fill(0, c, WIDTH, LINE);
            c += 6;
            text("RADIATION", PAD, c, SOFT, SMALL);
            right((r.irradiated() ? "IRRADIATED  " : "") + String.format(Locale.ROOT, "%.2f Sv", r.dose()), WIDTH - PAD, c, r.irradiated() ? RED : YELLOW);
            c = r.irradiated() ? wrapped("Supply Potassium Iodide or Pentetic Acid.", PAD + 6, c + 8, LABEL) + 3 : c + 11;
        }
        fill(0, c, WIDTH, LINE);
        c += 6;
        text("BLOOD", PAD, c, SOFT, SMALL);
        String label = r.bloodLabel();
        right((label.isEmpty() ? "" : label + "  ") + r.bloodPercent() + "%  " + r.bloodVolume() + " / " + r.bloodNormal(), WIDTH - PAD, c,
                label.isEmpty() ? CREAM : label.equals("LOW") ? YELLOW : RED);
        return c + 8 + PAD - 3;
    }

    private void numbers(int y, boolean zeros, int... values) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] != 0 || zeros) right(String.valueOf(values[i]), RIGHT[i], y, values[i] != 0 ? COLOURS[i] : LABEL);
        }
    }

    private void fill(int x0, int y, int x1, int colour) {
        if (g != null) g.fill(x0, y, x1, y + 1, colour);
    }

    private void right(String s, int x, int y, int colour) {
        text(s, x - font.width(s) * SMALL, y, colour, SMALL);
    }

    private int wrapped(String s, int x, int y, int colour) {
        for (FormattedCharSequence line : font.split(FormattedText.of(s), (int) ((WIDTH - PAD - x) / SMALL))) {
            if (g != null) {
                g.pose().pushPose();
                g.pose().translate(x, y, 0);
                g.pose().scale(SMALL, SMALL, 1);
                g.drawString(font, line, 0, 0, colour, false);
                g.pose().popPose();
            }
            y += 8;
        }
        return y;
    }

    private void text(String s, float x, int y, int colour, float scale) {
        if (g == null) return;
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, s, 0, 0, colour, false);
        g.pose().popPose();
    }
}
