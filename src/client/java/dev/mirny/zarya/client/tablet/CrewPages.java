package dev.mirny.zarya.client.tablet;

import static dev.mirny.zarya.client.tablet.TabletPaint.*;

import dev.mirny.zarya.client.CrewHearts;
import dev.mirny.zarya.client.CrewState;
import dev.mirny.zarya.client.monitor.CrewScreen;
import dev.mirny.zarya.common.CrewRow;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

final class CrewPages {
    static final int LIST = 0;
    static final int CUBE = 1;
    private static final int ROWS = 15;
    private static final int ROW = 42;
    private static final int LINE_COLOUR = 0xFF2A1F0E;
    private static final int[] DAMAGE = {588, 635, 688, 743};
    private static final int CUBE_X = 12;
    private static final int CUBE_Y = 58;
    private static final int CUBE_W = 726;
    private static final int CUBE_H = 662;
    private static final int SIDE_X = 750;
    private static final int SIDE_W = 308;
    private static final int WHO = 11;
    private static final double SCALE = 178;
    private static final double GLIDE = 6;
    private static final String LOST = "?";
    private static final int MARK = 170;
    private static final double BLINK = 1.2;
    private static final double BLINK_ON = 0.7;
    private static final double JUMP = 24;
    private static final long DOUBLE_CLICK = 350_000_000L;

    private final Pinpoint view = new Pinpoint();
    private final Map<Integer, double[]> places = new HashMap<>();
    private int page;
    private int whoPage;
    private int target;
    private boolean dragging;
    private long clicked;
    private long last = System.nanoTime();

    private Player player() {
        return Minecraft.getInstance().player;
    }

    private static List<CrewRow> rows() {
        return CrewState.tracked();
    }

    private static CrewRow find(int id) {
        for (CrewRow row : rows()) if (row.id() == id) return row;
        return null;
    }

    private void glide() {
        long now = System.nanoTime();
        double share = 1 - Math.exp(-(now - last) / 1e9 * GLIDE);
        last = now;
        places.keySet().removeIf(id -> {
            CrewRow row = find(id);
            return row == null || row.hidden();
        });
        for (CrewRow row : rows()) {
            if (row.hidden()) continue;
            double[] at = places.computeIfAbsent(row.id(), id -> new double[]{row.x(), row.y(), row.z()});
            double[] to = {row.x(), row.y(), row.z()};
            boolean far = Math.abs(to[0] - at[0]) + Math.abs(to[1] - at[1]) + Math.abs(to[2] - at[2]) > JUMP;
            for (int i = 0; i < 3; i++) at[i] = far ? to[i] : at[i] + (to[i] - at[i]) * share;
        }
    }

    private double[] offset(CrewRow row) {
        Player me = player();
        double[] at = places.getOrDefault(row.id(), new double[]{row.x(), row.y(), row.z()});
        float part = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        var here = me.getPosition(part);
        return Pinpoint.relative(at[0] - here.x, at[1] - here.y, at[2] - here.z, Pinpoint.heading(me.getViewYRot(part)));
    }

    void draw(TabletPaint p, int tab) {
        if (player() == null) return;
        glide();
        if (tab == LIST) list(p);
        else cube(p);
    }

    private static void fitted(TabletPaint p, String s, int x, int y, float px, int w, int colour) {
        int wide = p.width(s, px);
        float size = wide <= w ? px : px * w / wide;
        p.text(s, x, y + Math.round((px - size) / 2), size, colour);
    }

    private static int pages(int count, int size) {
        return Math.max(1, (count + size - 1) / size);
    }

    private void list(TabletPaint p) {
        List<CrewRow> rows = rows();
        int pages = pages(rows.size(), ROWS);
        page = Math.min(page, pages - 1);
        p.rect(12, 58, 1046, 662, PAN);
        p.outline(12, 58, 1046, 662, 2, DIM);
        p.rect(14, 60, 1042, 24, HDR);
        String[] heads = {"NAME", "JOB", "STATE", "ZONE"};
        int[] xs = {24, 188, 380, 762};
        for (int i = 0; i < heads.length; i++) p.text(heads[i], xs[i], 66, 12, LINE);
        for (int i = 0; i < DAMAGE.length; i++) p.right(CrewScreen.DAMAGE_NAMES[i], DAMAGE[i], 66, 12, LINE);
        for (int i = 0; i < ROWS && page * ROWS + i < rows.size(); i++) {
            CrewRow row = rows.get(page * ROWS + i);
            int y = 86 + i * ROW;
            fitted(p, row.name(), xs[0], y + 13, 17, xs[1] - xs[0] - 8, TX);
            fitted(p, row.job().isEmpty() ? CrewScreen.BLANK : row.job(), xs[1], y + 13, 17, xs[2] - xs[1] - 8, DIM2);
            heart(p, row, xs[2], y + 5, 32, 2);
            for (int k = 0; k < DAMAGE.length && k < row.damage().size(); k++) {
                int value = row.damage().get(k);
                p.right(String.format(Locale.ROOT, "%d", value), DAMAGE[k], y + 13, 17, value > 0 ? CrewScreen.DAMAGE_COLOURS[k] : DIM2);
            }
            fitted(p, row.zone(), xs[3], y + 13, 17, 204, row.zone().equals(CrewRow.NOWHERE) ? DIM : TX);
            if (row.id() != CrewState.self()) p.button("track:" + row.id(), "TRACK", 974, y + 5, 76, 32, 0, 14);
            p.rect(14, y + ROW - 1, 1042, 1, LINE_COLOUR);
        }
        if (pages > 1) {
            p.text("PAGE " + (page + 1) + " OF " + pages, 350, 755, 13, DIM2);
            p.button("crewprev", "PREV", 470, 742, 90, 40, page > 0 ? 0 : 2, 15);
            p.button("crewnext", "NEXT", 570, 742, 90, 40, page < pages - 1 ? 0 : 2, 15);
        }
    }

    private static void heart(TabletPaint p, CrewRow row, int x, int y, int height, int cell) {
        p.g.drawManaged(() -> CrewHearts.draw(p::rect, row, x, y, height, cell));
    }

    private void cube(TabletPaint p) {
        List<CrewRow> others = rows().stream().filter(row -> row.id() != CrewState.self()).toList();
        if (target == 0 && !others.isEmpty()) target = others.get(0).id();
        CrewRow row = find(target);
        double[] offset = row == null ? null : offset(row);
        p.rect(CUBE_X, CUBE_Y, CUBE_W, CUBE_H, FBG);
        space(p, row, offset);
        p.outline(CUBE_X, CUBE_Y, CUBE_W, CUBE_H, 2, DIM);

        int pages = pages(others.size(), WHO);
        whoPage = Math.min(whoPage, pages - 1);
        p.block("CREW", SIDE_X, 58, SIDE_W, 406);
        if (pages > 1) {
            p.button("whoprev", "<", SIDE_X + SIDE_W - 66, 61, 28, 20, whoPage > 0 ? 0 : 2, 13);
            p.button("whonext", ">", SIDE_X + SIDE_W - 34, 61, 28, 20, whoPage < pages - 1 ? 0 : 2, 13);
        }
        for (int i = 0; i < WHO && whoPage * WHO + i < others.size(); i++) {
            CrewRow who = others.get(whoPage * WHO + i);
            int y = 86 + i * 34;
            if (who.id() == target) p.rect(SIDE_X + 2, y, SIDE_W - 4, 33, BTN_ON);
            else if (p.over(SIDE_X + 2, y, SIDE_W - 4, 33)) p.rect(SIDE_X + 2, y, SIDE_W - 4, 33, BTN);
            fitted(p, who.name(), SIDE_X + 12, y + 9, 16, 200, TX);
            p.right(who.hidden() ? LOST : Pinpoint.metres(offset(who)) + " m", SIDE_X + SIDE_W - 12, y + 9, 16, who.id() == target ? TX : DIM2);
            p.hits.add(new Hit("track:" + who.id(), SIDE_X + 2, y, SIDE_W - 4, 33));
        }

        p.block("TARGET", SIDE_X, 474, SIDE_W, 246);
        if (row == null) {
            p.centre("NO SIGNAL", SIDE_X + SIDE_W / 2, 580, 26, DIM2);
            return;
        }
        fitted(p, row.name().toUpperCase(Locale.ROOT), SIDE_X + 12, 506, 20, SIDE_W - 24, TX);
        heart(p, row, SIDE_X + (SIDE_W - CrewHearts.width(3)) / 2, 534, 48, 3);
        p.row("DISTANCE", row.hidden() ? LOST : Pinpoint.metres(offset) + " m", FV, SIDE_X + 12, 592, SIDE_W - 24);
        p.row("HEIGHT", row.hidden() ? LOST : Pinpoint.height(offset[1]), FV, SIDE_X + 12, 632, SIDE_W - 24);
        p.text("ZONE", SIDE_X + 12, 678, 13, DIM2);
        int w = Math.min(p.width(row.zone(), 17), 210);
        fitted(p, row.zone(), SIDE_X + SIDE_W - 12 - w, 675, 17, 210, row.zone().equals(CrewRow.NOWHERE) ? DIM2 : FV);
    }

    private float[] at(double right, double up, double forward) {
        double[] q = view.project(right, up, forward);
        return new float[]{(float) (CUBE_X + CUBE_W / 2.0 + q[0] * SCALE), (float) (CUBE_Y + CUBE_H / 2.0 + q[1] * SCALE), (float) q[2]};
    }

    private static void join(TabletPaint p, float[] a, float[] b, float w, int colour) {
        p.line(a[0], a[1], b[0], b[1], w, colour);
    }

    private void space(TabletPaint p, CrewRow row, double[] offset) {
        int deepest = 0;
        float[][] corner = new float[8][];
        for (int i = 0; i < 8; i++) {
            corner[i] = at((i & 1) * 2 - 1, (i >> 1 & 1) * 2 - 1, (i >> 2 & 1) * 2 - 1);
            if (corner[i][2] > corner[deepest][2]) deepest = i;
        }
        int far = deepest;
        p.g.drawManaged(() -> {
            for (int back = 1; back >= 0; back--) {
                for (int i = 0; i < 8; i++) {
                    for (int bit = 1; bit < 8; bit <<= 1) {
                        int j = i | bit;
                        boolean hidden = i == far || j == far;
                        if (j != i && hidden == (back == 1)) join(p, corner[i], corner[j], hidden ? 1 : 2, hidden ? DIM : LINE);
                    }
                }
            }
            for (int k = -4; k <= 4; k++) {
                int colour = k == 0 ? 0x80C99A3A : 0x33C99A3A;
                join(p, at(k / 4.0, 0, -1), at(k / 4.0, 0, 1), 1, colour);
                join(p, at(-1, 0, k / 4.0), at(1, 0, k / 4.0), 1, colour);
            }
        });
        double heading = Pinpoint.heading(player().getViewYRot(1));
        String[] winds = {"N", "E", "S", "W"};
        for (int i = 0; i < 4; i++) {
            double a = i * Math.PI / 2 - heading;
            double x = Math.sin(a);
            double z = Math.cos(a);
            double reach = 1.12 / Math.max(Math.abs(x), Math.abs(z));
            float[] q = at(x * reach, 0, z * reach);
            p.centre(winds[i], Math.round(q[0]), Math.round(q[1]) - 9, 18, i == 0 ? FV : DIM2);
        }
        p.g.drawManaged(() -> {
            join(p, at(0, 0, 0.24), at(0, 0, 1), 1.5F, 0x48F0E2BF);
            float[] nose = at(0, 0, 0.24);
            float[] left = at(-0.13, 0, -0.13);
            float[] tail = at(0, 0, -0.05);
            float[] right = at(0.13, 0, -0.13);
            p.triangle(nose, left, tail, TX);
            p.triangle(nose, tail, right, TX);
        });
        float[] me = at(0, 0, 0);
        p.centre("YOU", Math.round(me[0]) + 4, Math.round(me[1]) + 27, 14, TX);
        if (row == null) return;
        if (row.hidden()) {
            p.text("CUBE " + LOST, CUBE_X + 14, CUBE_Y + CUBE_H - 26, 14, DIM2);
            if (System.nanoTime() / 1e9 % BLINK >= BLINK_ON) return;
            float[] mark = at(0, 0.5, 0);
            p.centre(LOST, Math.round(mark[0]), Math.round(mark[1]) - MARK / 2, MARK, WARN);
            return;
        }
        double half = Pinpoint.half(offset);
        double x = offset[0] / half;
        double y = offset[1] / half;
        double z = offset[2] / half;
        int colour = CrewHearts.colour(row);
        float[] dot = at(x, y, z);
        p.g.drawManaged(() -> {
            float[] foot = at(x, 0, z);
            dashes(p, me, foot, 0x73F0E2BF);
            join(p, foot, dot, 2, colour);
            float[] before = at(x + 0.045, 0, z);
            for (int i = 1; i <= 24; i++) {
                double a = i * Math.PI / 12;
                float[] next = at(x + 0.045 * Math.cos(a), 0, z + 0.045 * Math.sin(a));
                join(p, before, next, 1.5F, colour);
                before = next;
            }
            double pulse = System.nanoTime() / 1e9 * 1.2 % 1;
            p.ring(dot[0], dot[1], (float) (9 + 22 * pulse), 2, colour & 0xFFFFFF | (int) (255 * (1 - pulse)) << 24);
            p.disc(dot[0], dot[1], 9, colour);
        });
        p.text(row.name().toUpperCase(Locale.ROOT), Math.round(dot[0]) + 18, Math.round(dot[1]) - 22, 16, 0xFFFFFFFF);
        p.text("CUBE " + (int) (half * 2) + " m", CUBE_X + 14, CUBE_Y + CUBE_H - 26, 14, DIM2);
    }

    private static void dashes(TabletPaint p, float[] a, float[] b, int colour) {
        double length = Math.hypot(b[0] - a[0], b[1] - a[1]);
        for (double s = 0; s < length; s += 10) {
            double e = Math.min(length, s + 5);
            p.line((float) (a[0] + (b[0] - a[0]) * s / length), (float) (a[1] + (b[1] - a[1]) * s / length),
                    (float) (a[0] + (b[0] - a[0]) * e / length), (float) (a[1] + (b[1] - a[1]) * e / length), 1.5F, colour);
        }
    }

    int click(String id, int tab) {
        switch (id) {
            case "crewprev" -> page = Math.max(0, page - 1);
            case "crewnext" -> page++;
            case "whoprev" -> whoPage = Math.max(0, whoPage - 1);
            case "whonext" -> whoPage++;
            default -> {
                if (id.startsWith("track:")) {
                    target = Integer.parseInt(id.substring(6));
                    return CUBE;
                }
            }
        }
        return tab;
    }

    void press(int x, int y) {
        dragging = x >= CUBE_X && x < CUBE_X + CUBE_W && y >= CUBE_Y && y < CUBE_Y + CUBE_H;
        if (!dragging) return;
        long now = System.nanoTime();
        if (now - clicked < DOUBLE_CLICK) view.home();
        clicked = now;
    }

    void release() {
        dragging = false;
    }

    void drag(double dx, double dy) {
        if (dragging) view.turn(dx, dy);
    }
}
