package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.client.CrewHearts;
import dev.mirny.zarya.common.CrewRow;
import dev.mirny.zarya.common.Snapshot;
import dev.mirny.zarya.common.SuitSensors;
import java.util.List;
import java.util.Locale;

public final class CrewScreen {
    public static final int[] DAMAGE_COLOURS = {0xFFFF5544, 0xFFFF9933, 0xFF33D07A, 0xFF4FC3FF};
    public static final String[] DAMAGE_NAMES = {"BRUTE", "BURN", "TOXIN", "SUFF."};
    public static final String BLANK = "--";
    private static final float TALLEST = 42;
    private static final float SHORTEST = 35;
    private static final int HEART = 32;
    private static final float PAGE_SECONDS = 8;
    private static final float NAME = 26;
    private static final float JOB = 210;
    private static final float STATE = 418;
    private static final float[] DAMAGE = {650, 716, 788, 856};
    private static final float ZONE = 884;

    private CrewScreen() {
    }

    public static void draw(Canvas raw, int fw, int fh, Snapshot s, List<CrewRow> crew, float time) {
        Canvas c = Op.hi(raw, Op.MINI_SCALE);
        float w = fw * Op.MINI_SCALE;
        float h = fh * Op.MINI_SCALE;
        c.layer(0);
        c.rect(0, 0, w, h, Op.BG);
        long on = crew.stream().filter(row -> row.mode() != SuitSensors.OFF).count();
        float top = Op.chrome(c, w, h, "CREW MONITOR", s.alertCode(), on + " OF " + crew.size() + " ON SENSORS", Op.DIM2, "DATUM - CREW MONITOR", true);
        float bottom = Op.bottom(h, true);
        float right = w - 12;
        Op.box(c, 12, top, right - 12, bottom - top, Op.PAN, Op.DIM, 1.5F);
        c.rect(13, top + 1, right - 14, 25, Op.HDR);
        Op.t(c, "NAME", NAME, top + 18, 14, Op.LINE);
        Op.t(c, "JOB", JOB, top + 18, 14, Op.LINE);
        Op.t(c, "STATE", STATE, top + 18, 14, Op.LINE);
        for (int i = 0; i < DAMAGE.length; i++) Op.tr(c, DAMAGE_NAMES[i], DAMAGE[i], top + 18, 14, Op.LINE);
        Op.t(c, "ZONE", ZONE, top + 18, 14, Op.LINE);

        float first = top + 28;
        float room = bottom - 2 - first;
        int most = (int) (room / SHORTEST);
        int pages = Math.max(1, (crew.size() + most - 1) / most);
        int page = pages == 1 ? 0 : Math.floorMod((int) (time / PAGE_SECONDS), pages);
        if (pages > 1) Op.tr(c, "PAGE " + (page + 1) + " OF " + pages, right - 12, top + 18, 14, Op.DIM2);
        int shown = Math.min(most, crew.size() - page * most);
        float row = pages > 1 ? room / most : Math.max(SHORTEST, Math.min(TALLEST, room / Math.max(1, shown)));
        for (int i = 0; i < shown; i++) line(c, crew.get(page * most + i), first + i * row, row, right);
    }

    private static void line(Canvas c, CrewRow row, float y, float height, float right) {
        float base = y + height / 2 + 6;
        cell(c, row.name(), NAME, base, JOB - NAME - 10, Op.TX);
        cell(c, row.job().isEmpty() ? BLANK : row.job(), JOB, base, STATE - JOB - 10, Op.DIM2);
        if (row.state().isEmpty()) Op.t(c, BLANK, STATE, base, 18, Op.DIM);
        else CrewHearts.draw((x, top, w, h, argb) -> c.rect(x, top, w, h, argb), row, (int) STATE, Math.round(y + (height - HEART) / 2), HEART, 2);
        for (int i = 0; i < DAMAGE.length; i++) {
            boolean known = i < row.damage().size();
            int value = known ? row.damage().get(i) : 0;
            Op.tr(c, known ? String.format(Locale.ROOT, "%d", value) : BLANK, DAMAGE[i], base, 18, value > 0 ? DAMAGE_COLOURS[i] : known ? Op.DIM2 : Op.DIM);
        }
        boolean nowhere = row.zone().isEmpty() || row.zone().equals(CrewRow.NOWHERE);
        cell(c, row.zone().isEmpty() ? BLANK : row.zone(), ZONE, base, right - ZONE - 10, nowhere ? Op.DIM : Op.TX);
        c.rect(14, y + height - 1, right - 16, 1, Op.BTN);
    }

    private static void cell(Canvas c, String text, float x, float base, float width, int colour) {
        Op.t(c, text, x, base, Op.fit(c, text, 18, width), colour);
    }
}
