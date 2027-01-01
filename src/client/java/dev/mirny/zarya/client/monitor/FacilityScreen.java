package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.block.MiniMonitorSize;
import dev.mirny.zarya.common.AlertCode;
import dev.mirny.zarya.common.Mode;
import dev.mirny.zarya.common.Snapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class FacilityScreen {
    private static final int OMEGA_FILL = 0xFF134975;
    private static final int DARK_INK = 0xFF0D0A05;
    private static final int EPSILON_INK = 0xFFFF2A20;

    private record Reading(String name, String value, int colour) {
    }

    private FacilityScreen() {
    }

    static void draw(Canvas c, MiniMonitorSize size, int w, int h, Snapshot s, float time, double p4Age) {
        sign(Op.hi(c, Op.MINI_SCALE), size, w * Op.MINI_SCALE, h * Op.MINI_SCALE, s, time);
    }

    static int fill(AlertCode code) {
        return code == AlertCode.OMEGA ? OMEGA_FILL : 0xFF000000 | code.rgb();
    }

    static int ink(AlertCode code) {
        return switch (code) {
            case RED, DELTA, OMEGA -> Op.WHITE;
            case EPSILON -> EPSILON_INK;
            default -> DARK_INK;
        };
    }

    private static List<Reading> readings(MiniMonitorSize size, Snapshot s, float time) {
        ScreenLogic.EvacStage stage = ScreenLogic.evacStage(s.evacAge(), s.evacDepartAt());
        boolean offline = s.mode() == Mode.OFFLINE.ordinal();
        boolean starting = s.mode() == Mode.STARTUP.ordinal();
        boolean closed = stage == ScreenLogic.EvacStage.CLOSED;
        String evac = DressingScreens.shortStage(stage);
        if (!closed && size == MiniMonitorSize.W3H2) {
            double next = ScreenLogic.evacSecondsToNext(s.evacAge(), s.evacDepartAt());
            if (next > 0) {
                int left = (int) Math.ceil(next);
                evac += String.format(Locale.ROOT, " %d:%02d", left / 60, left % 60);
            }
        }
        return List.of(new Reading("TIME", ScreenLogic.clock(time), Op.FV),
                new Reading(ScreenLogic.evacName(s.evacTransfer()), evac, closed ? Op.DIM2 : Op.AL),
                new Reading("REACTOR", offline ? "OFFLINE" : starting ? "STARTING" : "ONLINE", offline ? Op.DIM2 : starting ? Op.WARN : Op.OK));
    }

    private static void sign(Canvas c, MiniMonitorSize size, float w, float h, Snapshot s, float time) {
        AlertCode code = s.alertCode();
        List<Reading> rows = readings(size, s, time);
        c.rect(0, 0, w, h, Op.BG);
        switch (size) {
            case W3H2 -> {
                block(c, code, 14, 14, 1076, 520);
                emblem(c, code, 256, 274, 390);
                words(c, code, 780, 274, 540, 64, 170, 42, true);
                for (int i = 0; i < rows.size(); i++) reading(c, 14 + i * 362, 548, 352, 158, rows.get(i), 34, 66);
            }
            case W3H1 -> {
                block(c, code, 14, 14, 756, 308);
                emblem(c, code, 162, 168, 246);
                words(c, code, 534, 168, 430, 40, 112, 27, true);
                for (int i = 0; i < rows.size(); i++) reading(c, 784, 14 + i * 105, 306, 98, rows.get(i), 25, 48);
            }
            case W2H1 -> {
                block(c, code, 14, 14, 458, 308);
                boolean wrapped = wrap(c, code.strip(), 22, 430).size() > 1;
                float big = code == AlertCode.OMEGA || code == AlertCode.EPSILON ? 1.4F : 1;
                emblem(c, code, 243, wrapped ? 90 : 98, (wrapped ? 136 : 150) * big);
                words(c, code, 243, wrapped ? 164 : 180, 430, 27, 80, 22, false);
                for (int i = 0; i < rows.size(); i++) reading(c, 486, 14 + i * 105, 220, 98, rows.get(i), 24, 44);
            }
            case W1H2 -> {
                block(c, code, 14, 14, 308, 452);
                boolean tall = wrap(c, code.strip(), 26, 284).size() > 2;
                emblem(c, code, 168, tall ? 130 : 146, tall ? 204 : 232);
                words(c, code, 168, tall ? 250 : 284, 284, 34, 84, 26, false);
                for (int i = 0; i < rows.size(); i++) reading(c, 14, 478 + i * 78, 308, 72, rows.get(i), 22, 38);
            }
        }
    }

    private static void block(Canvas c, AlertCode code, float x, float y, float w, float h) {
        c.rect(x, y, w, h, fill(code));
        if (code == AlertCode.EPSILON) Op.frame(c, x + 3, y + 3, w - 6, h - 6, ink(code), 6);
    }

    private static void emblem(Canvas c, AlertCode code, float cx, float cy, float size) {
        AlertEmblem.draw(c, code, cx, cy, size, ink(code), fill(code));
    }

    private static void words(Canvas c, AlertCode code, float cx, float y, float room, float codePx, float wordPx,
                              float stripPx, boolean centred) {
        float word = Op.fit(c, code.word(), wordPx, room);
        List<String> lines = wrap(c, code.strip(), stripPx, room);
        if (centred) y -= (codePx * 0.7F + word * 0.7F + codePx * 0.34F + stripPx * 1.55F + (lines.size() - 1) * stripPx * 1.05F) / 2;
        int ink = ink(code);
        float base = y + codePx * 0.7F;
        Op.tc(c, "CODE", cx, base, codePx, ink);
        base += word * 0.7F + codePx * 0.34F;
        Op.tc(c, code.word(), cx, base, word, ink);
        base += stripPx * 1.55F;
        for (int i = 0; i < lines.size(); i++) {
            Op.tc(c, lines.get(i), cx, base + i * stripPx * 1.05F, Op.fit(c, lines.get(i), stripPx, room), ink);
        }
    }

    private static List<String> wrap(Canvas c, String text, float px, float room) {
        List<String> out = new ArrayList<>();
        String line = "";
        for (String word : text.split(" ")) {
            String joined = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && Op.width(c, joined, px) > room) {
                out.add(line);
                line = word;
            } else {
                line = joined;
            }
        }
        out.add(line);
        return out;
    }

    private static void reading(Canvas c, float x, float y, float w, float h, Reading r, float namePx, float valPx) {
        float np = Op.fit(c, r.name, namePx, w);
        Op.t(c, r.name, x, y + np * 0.7F, np, Op.TX);
        float fy = y + np * 0.7F + 9;
        float fh = h - (fy - y);
        Op.box(c, x, fy, w, fh, Op.FBG, Op.DIM, 1.5F);
        float px = Op.fit(c, r.value, Math.min(valPx, fh * 0.8F), w - 24);
        Op.tc(c, r.value, x + w / 2, fy + fh / 2 + px * 0.35F, px, r.colour);
    }

    static int op(int colour) {
        return colour == MonitorScreens.GREEN ? Op.OK : colour == MonitorScreens.AMBER ? Op.WARN : colour == MonitorScreens.RED ? Op.AL : Op.DIM2;
    }
}
