package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.BG;
import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.DIM;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER_TEXT;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.LED_ON;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;
import static dev.mirny.zarya.client.monitor.MonitorScreens.YELLOW;

import dev.mirny.zarya.common.SynthNet;
import dev.mirny.zarya.common.SynthView;
import java.util.Locale;

public final class SynthScreens {
    static final int BLUE = 0xFF4FB2FF;
    static final int CELL_EMPTY = 0xFF101A26;
    static final int CELL_FILLED = 0xFF2C5C86;
    static final int TRACK = 0xFF0E1822;
    private static final float MARGIN = 12;
    private static final float FOOTER_HEIGHT = 18;
    private static final String[] FACES = {"FRONT", "RIGHT", "BACK", "LEFT", "TOP", "BASE"};

    private SynthScreens() {
    }

    public static void draw(Canvas c, int w, int h, boolean lattice, SynthView v, float time) {
        c.layer(0);
        c.rect(0, 0, w, h, v.powered() ? Op.BG : MonitorScreens.OFF);
        if (!v.powered()) {
            c.layer(1);
            c.textCentered("NO POWER", w / 2F, h / 2F - 8, 1.6F, Op.DIM2);
            return;
        }
        Canvas hc = Op.hi(c, Op.MINI_SCALE);
        float hw = w * Op.MINI_SCALE;
        float hh = h * Op.MINI_SCALE;
        String title = lattice ? "SYN-01  LATTICE" : "SYN-01  FIELD";
        boolean idle = isIdle(v);
        String stage = stageName(v);
        float top = Op.chrome(hc, hw, hh, title, null, idle ? null : stage, op(stageTone(v)), "ZARYA - QPU SYNTHESIZER", true);
        if (idle) {
            standby(hc, hw, hh, top, v, lattice, stage);
            return;
        }
        float lt = top / Op.MINI_SCALE + 2;
        float lb = Op.bottom(hh, true) / Op.MINI_SCALE;
        if (lattice) lattice(c, w, lt, lb, v, time);
        else field(c, w, lt, lb, v, time);
    }

    static boolean isIdle(SynthView v) {
        return switch (v.stage()) {
            case SynthView.INTRO, SynthView.SYNTH, SynthView.LATTICE, SynthView.ANNEAL, SynthView.OUTRO -> false;
            default -> true;
        };
    }

    private static int op(int tone) {
        return tone == GREEN ? Op.OK : tone == AMBER || tone == YELLOW ? Op.WARN : tone == RED ? Op.AL : tone == BLUE ? Op.LINE : Op.DIM2;
    }

    static String stageName(SynthView v) {
        return switch (v.stage()) {
            case SynthView.INTRO -> "PRIMING";
            case SynthView.SYNTH -> "FRAME";
            case SynthView.LATTICE -> "LATTICE";
            case SynthView.ANNEAL -> v.quenchReady() ? "QUENCH" : v.vented() ? "VENTING" : "ANNEAL";
            case SynthView.OUTRO -> "COOLING";
            case SynthView.DONE -> "COMPLETE";
            default -> v.door() > 0 ? "LOADING" : "STANDBY";
        };
    }

    static int stageTone(SynthView v) {
        return switch (v.stage()) {
            case SynthView.SYNTH, SynthView.INTRO -> GREEN;
            case SynthView.LATTICE -> BLUE;
            case SynthView.ANNEAL, SynthView.OUTRO -> AMBER;
            case SynthView.DONE -> GREEN;
            default -> GREY;
        };
    }

    private static void field(Canvas c, int w, float top, float bottom, SynthView v, float time) {
        switch (v.stage()) {
            case SynthView.SYNTH -> fieldFrame(c, w, top, bottom, v, time);
            case SynthView.LATTICE -> fieldLattice(c, w, top, bottom, v, time);
            case SynthView.ANNEAL -> fieldAnneal(c, w, top, bottom, v, time);
            case SynthView.INTRO -> progress(c, w, top, "PRIMING FIELD", "RING RISING", v.stageTime() / 6.0, GREEN);
            case SynthView.OUTRO -> progress(c, w, top, "QUENCH CONFIRMED", "QPU COOLING", v.stageTime() / 4.0, AMBER);
            default -> {
            }
        }
    }

    private static void lattice(Canvas c, int w, float top, float bottom, SynthView v, float time) {
        switch (v.stage()) {
            case SynthView.SYNTH -> latticeAlign(c, w, top, bottom, v, time);
            case SynthView.LATTICE -> latticeNet(c, w, top, bottom, v, time);
            case SynthView.ANNEAL -> latticeVent(c, w, top, bottom, v, time);
            case SynthView.INTRO -> progress(c, w, top, "PRIMING FIELD", "STAND BY TO ALIGN", v.stageTime() / 6.0, GREEN);
            case SynthView.OUTRO -> progress(c, w, top, "QUENCH CONFIRMED", "QPU COOLING", v.stageTime() / 4.0, AMBER);
            default -> {
            }
        }
    }

    private static void standby(Canvas c, float w, float h, float y, SynthView v, boolean lattice, String stage) {
        float y1 = Op.bottom(h, true);
        boolean done = v.stage() == SynthView.DONE;
        int bc = done ? Op.OK : Op.DIM2;
        Op.box(c, 14, y, w - 28, 110, Op.PAN, bc, 3);
        c.rect(14, y, 14, 110, bc);
        Op.t(c, stage, 46, y + 80, Op.fit(c, stage, 70, w * 0.55F), bc);
        Op.tr(c, lattice ? "LATTICE" : "FIELD COIL", w - 34, y + 76, 42, Op.LINE);
        boolean loading = v.qpu() || !v.qcc();
        String door = v.door() >= 1 ? "OPEN" : v.door() <= 0 ? "SEALED" : String.format(Locale.ROOT, "%d%%", (int) (v.door() * 100));
        String[] names = {"POWER", "QCC", "DOOR", "CHAMBER"};
        boolean[] ok = {v.powered(), v.qcc() || v.qpu(), loading ? v.door() >= 1 : v.door() <= 0, loading || !v.occupied()};
        String[] vals = {v.powered() ? "ON" : "OFF", v.qpu() ? "QPU" : v.qcc() ? "SEATED" : "EMPTY", door,
                v.occupied() ? "OCCUPIED" : "CLEAR"};
        float iy = y + 122;
        float ih = 250;
        float fw = (w - 28 - 3 * 12) / 4;
        for (int i = 0; i < 4; i++) {
            float x = 14 + i * (fw + 12);
            int col = ok[i] ? Op.OK : Op.AL;
            Op.fpl(c, x, iy, fw, ih, names[i], null, 0);
            c.rect(x + fw / 2 - 36, iy + 66, 72, 72, col);
            Op.tc(c, vals[i], x + fw / 2, iy + 214, Op.fit(c, vals[i], 52, fw - 24), col);
        }
        String hint;
        int tone;
        if (v.qpu()) {
            hint = v.door() >= 1 ? "TAKE THE QPU" : "OPEN THE DOOR";
            tone = Op.OK;
        } else if (!v.qcc()) {
            hint = v.door() >= 1 ? "SEAT A QCC AT THE CENTRE" : "OPEN THE DOOR TO LOAD A QCC";
            tone = Op.FV;
        } else if (v.door() > 0) {
            hint = "SHUT THE DOOR";
            tone = Op.WARN;
        } else if (v.occupied()) {
            hint = "CHAMBER OCCUPIED";
            tone = Op.AL;
        } else {
            hint = lattice ? "FIELD CONSOLE: PRESS START" : "PRESS START";
            tone = Op.OK;
        }
        float ny = iy + ih + 12;
        Op.blk(c, 14, ny, w - 28, y1 - ny, "NEXT STEP", 28);
        float px = Op.fit(c, hint, 62, w - 80);
        Op.tc(c, hint, w / 2, ny + 44 + (y1 - ny - 44) / 2 + px * 0.35F, px, tone);
    }

    private static float check(Canvas c, float x, float y, String label, boolean ok, String good, String bad) {
        c.text(label, x, y, 1.1F, GREY);
        c.rect(x + 110, y - 1, 10, 10, ok ? GREEN : RED);
        c.text(ok ? good : bad, x + 128, y, 1.1F, ok ? WHITE : RED);
        return y + 18;
    }

    private static void progress(Canvas c, int w, float top, String head, String sub, double f, int tone) {
        c.layer(2);
        c.textCentered(head, w / 2F, top + 30, 2.0F, tone);
        c.textCentered(sub, w / 2F, top + 62, 1.2F, WHITE);
        bar(c, MARGIN + 30, top + 92, w - 2 * MARGIN - 60, 12, f, tone);
    }

    private static void fieldFrame(Canvas c, int w, float top, float bottom, SynthView v, float time) {
        c.layer(2);
        float barH = bottom - top - 26;
        c.textCentered("RING", MARGIN + 14, top, 1F, WHITE);
        vertical(c, MARGIN, top + 14, 28, barH, v.heat(), v.overheat() ? (blink(time, 3) ? RED : TRACK) : heatTone(v.heat()));
        c.textCentered("FIELD", w - MARGIN - 14, top, 1F, WHITE);
        segments(c, w - MARGIN - 28, top + 14, 28, barH, v.power() + 1, SynthView.NOTCHES, CYAN);
        float cx = w / 2F;
        String layer = String.format(Locale.ROOT, "LAYER %d / %d", Math.min(SynthView.LAYERS, v.layers() + 1), SynthView.LAYERS);
        c.textCentered(layer, cx, top + 6, 2.0F, GREEN);
        float bw = 22, gap = 6, total = SynthView.LAYERS * bw + (SynthView.LAYERS - 1) * gap;
        for (int i = 0; i < SynthView.LAYERS; i++) {
            int tone = i < v.layers() ? GREEN : i == v.layers() ? (blink(time, 1.5) ? 0xFF2A6A40 : 0xFF183824) : TRACK;
            c.rect(cx - total / 2 + i * (bw + gap), top + 34, bw, 12, tone);
        }
        float trackX = cx - 100, trackW = 200, trackY = top + 64;
        c.text("RING POSITION", trackX, trackY, 1F, GREY);
        c.rect(trackX, trackY + 14, trackW, 8, TRACK);
        double p = (v.ringY() - SynthView.PRINT_LO) / (SynthView.PRINT_HI - SynthView.PRINT_LO);
        c.rect(trackX + (float) (Math.max(0, Math.min(1, p)) * (trackW - 10)), trackY + 11, 10, 14, GREEN);
        String hint;
        int tone = GREY;
        if (v.overheat()) {
            hint = "OVERHEAT. RING COOLING";
            tone = RED;
        } else if (v.dwelling()) {
            hint = "ALIGNMENT WINDOW. LATTICE CONSOLE LOCKS";
            tone = YELLOW;
        } else if (v.heat() > 0.75) {
            hint = "RING HOT. EASE THE FIELD POWER";
            tone = AMBER;
        } else {
            hint = "FASTER RING NARROWS THE LOCK WINDOW";
        }
        c.textCentered(hint, cx, top + 104, fit(c, hint, 1.1F, w - 2 * MARGIN - 80), tone);
        flash(c, cx, top + 124, v, w);
    }

    private static void fieldLattice(Canvas c, int w, float top, float bottom, SynthView v, float time) {
        c.layer(2);
        float barH = bottom - top - 26;
        c.textCentered("GRID", MARGIN + 14, top, 1F, WHITE);
        segments(c, MARGIN, top + 14, 28, barH, v.power() + 1, SynthView.NOTCHES, BLUE);
        c.textCentered("RING", w - MARGIN - 14, top, 1F, WHITE);
        vertical(c, w - MARGIN - 28, top + 14, 28, barH, v.heat(), v.overheat() ? (blink(time, 3) ? RED : TRACK) : heatTone(v.heat()));
        int filled = SynthNet.count(v.filled());
        int red = SynthNet.count(v.red());
        float cx = w / 2F;
        float room = w - 2 * MARGIN - 80;
        c.textCentered(String.format(Locale.ROOT, "FILL %d%%", Math.round(100F * filled / SynthNet.CELLS)), cx, top + 6, 2.0F, BLUE);
        bar(c, cx - 110, top + 34, 220, 10, filled / (double) SynthNet.CELLS, BLUE);
        c.textCentered(red == 0 ? "NO DEFECTS" : red + (red == 1 ? " DEFECT" : " DEFECTS"), cx, top + 54, 1.4F, red == 0 ? GREEN : RED);
        String pulse;
        int pulseTone;
        if (v.overheat()) {
            pulse = "RING HOT. PULSE LOCKED";
            pulseTone = blink(time, 2) ? RED : 0xFF7A1A14;
        } else if (v.pulse() > 0) {
            pulse = String.format(Locale.ROOT, "FIELD HOLDING  %d S", (int) Math.ceil(v.pulse()));
            pulseTone = BLUE;
        } else {
            pulse = "PULSE READY. PRESS START";
            pulseTone = GREEN;
        }
        c.textCentered(pulse, cx, top + 78, fit(c, pulse, 1.4F, room), pulseTone);
        spreadClock(c, cx - 110, top + 102, 220, v);
        String hint;
        int tone = GREY;
        if (v.stalled()) {
            hint = "FILL STALLED. LATTICE CONSOLE CLEARS DEFECTS";
            tone = RED;
        } else if (red >= 3 && v.pulse() <= 0) {
            hint = "DEFECTS SPREADING. PULSE TO HOLD THEM";
            tone = AMBER;
        } else if (red == 0 && v.power() < SynthView.NOTCHES - 1) {
            hint = "CLEAN GRID. RAISE POWER TO FILL FASTER";
            tone = GREEN;
        } else {
            hint = "PULSE HEATS THE RING. POWER BRINGS DEFECTS";
        }
        c.textCentered(hint, cx, top + 134, fit(c, hint, 1.1F, room), tone);
        faces(c, cx, top + 156, v, time);
    }

    private static void spreadClock(Canvas c, float x, float y, float width, SynthView v) {
        if (SynthNet.count(v.red()) == 0) return;
        if (v.stalled()) {
            c.text("SPREAD STOPPED. FILL STALLED", x, y, 1F, RED);
            return;
        }
        boolean held = v.pulse() > 0;
        c.text(held ? "SPREAD HELD" : "NEXT SPREAD", x, y, 1F, held ? BLUE : GREY);
        bar(c, x, y + 12, width, 8, held ? v.pulse() / SynthView.PULSE_SECONDS : v.spread(), held ? BLUE : v.spread() > 0.75 ? RED : AMBER);
    }

    private static void faces(Canvas c, float cx, float y, SynthView v, float time) {
        float bw = 44, gap = 6, total = 6 * bw + 5 * gap;
        for (int f = 0; f < 6; f++) {
            boolean red = dev.mirny.zarya.panel.SynthLive.faceRed(v.red(), f);
            float x = cx - total / 2 + f * (bw + gap);
            c.rect(x, y, bw, 14, red ? (blink(time, 3) ? RED : 0xFF4A1410) : TRACK);
            c.textCentered(FACES[f], x + bw / 2, y + 3, 0.8F, red ? WHITE : GREY);
        }
    }

    private static void fieldAnneal(Canvas c, int w, float top, float bottom, SynthView v, float time) {
        c.layer(1);
        float gx = MARGIN + 34, gy = top + 6, gw = w - 2 * MARGIN - 80, gh = bottom - top - 40;
        c.rect(gx, gy, gw, gh, TRACK);
        double span = 30;
        double now = Math.min(span, v.stageTime());
        for (int i = 0; i < 60; i++) {
            double t0 = span * i / 60, t1 = span * (i + 1) / 60;
            double target = target(t0);
            float x0 = gx + (float) (t0 / span * gw);
            float x1 = gx + (float) (t1 / span * gw);
            float yTop = gy + gh - (float) ((target + v.band()) * gh);
            float yBot = gy + gh - (float) ((target - v.band()) * gh);
            c.rect(x0, yTop, x1 - x0 + 0.5F, yBot - yTop, 0xFF3A2A10);
        }
        c.layer(2);
        float nx = gx + (float) (now / span * gw);
        c.rect(nx - 1, gy, 2, gh, DIM);
        boolean in = Math.abs(v.temp() - v.target()) <= v.band() && v.stageTime() >= 10;
        float ty = gy + gh - (float) (Math.max(0, Math.min(1, v.temp())) * gh);
        c.disc(nx, ty, 5, v.vented() ? CYAN : in ? GREEN : RED);
        c.text("HEAT", MARGIN, gy, 1F, WHITE);
        c.textRight(String.format(Locale.ROOT, "%d%%", Math.round(v.temp() * 100)), gx - 4, gy + 14, 1.1F, AMBER);
        float sx = w - MARGIN - 28;
        c.textCentered("SOAK", sx + 14, top - 2, 1F, WHITE);
        vertical(c, sx, top + 12, 28, bottom - top - 34, v.soak(), v.soak() >= 1 ? GREEN : AMBER);
        String hint;
        int tone = GREY;
        if (v.quenchReady()) {
            hint = "QUENCH READY. PRESS WITH LATTICE";
            tone = blink(time, 2) ? GREEN : WHITE;
        } else if (v.vented()) {
            hint = String.format(Locale.ROOT, "VENTING %d%%", Math.round(v.gas() * 100));
            tone = CYAN;
        } else if (v.soak() >= 1) {
            hint = "SOAK COMPLETE. LATTICE VENTS";
            tone = GREEN;
        } else if (v.stageTime() < 10) {
            hint = "RAMP UP. FOLLOW THE BAND";
            tone = AMBER;
        } else {
            hint = in ? "HOLD THE HEAT IN THE BAND" : "OUT OF BAND. ADJUST THE HEATER";
            tone = in ? GREEN : RED;
        }
        c.textCentered(hint, w / 2F, bottom - 24, fit(c, hint, 1.1F, w - 2 * MARGIN - 40), tone);
    }

    static double target(double t) {
        if (t < 10) return 0.2 + (0.75 - 0.2) * t / 10;
        return 0.75;
    }

    private static void latticeAlign(Canvas c, int w, float top, float bottom, SynthView v, float time) {
        c.layer(2);
        float cx = w / 2F;
        c.textCentered(String.format(Locale.ROOT, "LAYER %d / %d", Math.min(SynthView.LAYERS, v.layers() + 1), SynthView.LAYERS), cx, top + 4, 1.6F, GREEN);
        float tx = MARGIN + 10, tw = w - 2 * MARGIN - 20, ty = top + 48, th = 30;
        c.rect(tx, ty, tw, th, TRACK);
        float win = (float) (v.dwelling() ? v.window() : 0.25);
        c.rect(cx - win * tw / 2, ty, win * tw, th, v.dwelling() ? 0xFF1F5A2E : 0xFF13251A);
        c.rect(cx - 1, ty - 6, 2, th + 12, WHITE);
        double needle = dev.mirny.zarya.client.SynthState.needle();
        if (v.dwelling() && needle > -1) {
            float nx = cx + (float) (needle * tw / 2);
            boolean inside = Math.abs(needle) <= v.window();
            c.rect(nx - 3, ty - 10, 6, th + 20, inside ? GREEN : AMBER);
        }
        String hint;
        int tone;
        if (v.overheat()) {
            hint = "RING COOLING. STAND BY";
            tone = RED;
        } else if (v.dwelling()) {
            hint = "PRESS ENTER INSIDE THE WINDOW";
            tone = YELLOW;
        } else {
            hint = "RING PRINTING. WAIT FOR THE NEEDLE";
            tone = GREY;
        }
        c.textCentered(hint, cx, ty + th + 22, fit(c, hint, 1.2F, w - 2 * MARGIN), tone);
        flash(c, cx, ty + th + 48, v, w);
    }

    private static void latticeNet(Canvas c, int w, float top, float bottom, SynthView v, float time) {
        float room = bottom - top - 44;
        float size = Math.min((w - 2 * MARGIN) / (float) SynthNet.WIDTH, room / SynthNet.HEIGHT);
        float ox = (w - size * SynthNet.WIDTH) / 2F;
        float oy = top + 4;
        c.layer(1);
        for (int i = 0; i < SynthNet.CELLS; i++) {
            float x = ox + SynthNet.x(i) * size;
            float y = oy + SynthNet.y(i) * size;
            int tone = SynthNet.has(v.red(), i) ? (blink(time, 3) ? RED : 0xFF5A1410)
                    : SynthNet.has(v.filled(), i) ? CELL_FILLED : CELL_EMPTY;
            c.rect(x + 1, y + 1, size - 2, size - 2, tone);
        }
        c.layer(2);
        float x = ox + SynthNet.x(v.cursor()) * size;
        float y = oy + SynthNet.y(v.cursor()) * size;
        frame(c, x - 1, y - 1, size + 2, size + 2, 2, WHITE);
        for (int f = 0; f < 6; f++) {
            int first = f * SynthNet.SIDE * SynthNet.SIDE;
            c.text(FACES[f], ox + SynthNet.x(first) * size + 2, oy + SynthNet.y(first) * size + 2, 0.7F, GREY);
        }
        int red = SynthNet.count(v.red());
        c.textRight(red == 0 ? "CLEAN" : red + " DEFECTS", w - MARGIN, oy + 2, 1.1F, red == 0 ? GREEN : RED);
        c.text(String.format(Locale.ROOT, "FILL %d%%", Math.round(100F * SynthNet.count(v.filled()) / SynthNet.CELLS)), MARGIN, oy + 2, 1.1F, BLUE);
        spreadClock(c, w / 2F - 110, oy + SynthNet.HEIGHT * size + 4, 220, v);
        String hint;
        int tone = GREY;
        if (red > 0 && SynthNet.has(v.red(), v.cursor())) {
            hint = "PRESS ENTER TO CLEAR";
            tone = GREEN;
        } else if (red >= 3 && v.pulse() <= 0 && !v.stalled()) {
            hint = "CALL THE FIELD CONSOLE FOR A PULSE";
            tone = AMBER;
        } else {
            hint = red == 0 ? "MOVE TO A RED CELL, PRESS ENTER" : "MOVE TO A RED CELL";
        }
        c.textCentered(hint, w / 2F, bottom - 10, 1F, tone);
    }

    private static void latticeVent(Canvas c, int w, float top, float bottom, SynthView v, float time) {
        c.layer(2);
        float cx = w / 2F;
        c.textCentered("SOAK", cx, top + 4, 1.4F, WHITE);
        bar(c, MARGIN + 20, top + 28, w - 2 * MARGIN - 40, 22, v.soak(), v.soak() >= 1 ? GREEN : AMBER);
        c.textCentered("GAS", cx, top + 62, 1.2F, WHITE);
        bar(c, MARGIN + 20, top + 80, w - 2 * MARGIN - 40, 12, v.gas(), CYAN);
        String hint;
        int tone;
        if (v.quenchReady()) {
            hint = "QUENCH READY. PRESS WITH FIELD";
            tone = blink(time, 2) ? GREEN : WHITE;
        } else if (v.vented()) {
            hint = "VENTING. WAIT FOR QUENCH";
            tone = CYAN;
        } else if (v.soak() >= 1) {
            hint = "VENT READY. PRESS ENTER";
            tone = blink(time, 2) ? GREEN : WHITE;
        } else {
            hint = "DO NOT VENT BEFORE THE BAR IS FULL";
            tone = AMBER;
        }
        c.textCentered(hint, cx, top + 106, fit(c, hint, 1.3F, w - 2 * MARGIN), tone);
        c.textCentered(lamp("A", v.quenchA()) + "    " + lamp("B", v.quenchB()), cx, top + 132, 1.2F, v.quenchA() || v.quenchB() ? GREEN : DIM);
        flash(c, cx, top + 152, v, w);
    }

    private static String lamp(String side, boolean held) {
        return side + (held ? " HELD" : " WAITING");
    }

    private static void flash(Canvas c, float cx, float y, SynthView v, int w) {
        if (v.flashAge() > 1.2) return;
        String text;
        int tone;
        switch (v.flash()) {
            case SynthView.FLASH_LOCK -> {
                text = "LAYER LOCKED";
                tone = GREEN;
            }
            case SynthView.FLASH_MISS -> {
                text = "MISSED. REPRINTING";
                tone = RED;
            }
            case SynthView.FLASH_CLEAR -> {
                text = "DEFECT CLEARED";
                tone = GREEN;
            }
            case SynthView.FLASH_CRACK -> {
                text = "CURE CRACKED. SOAK RESTARTED";
                tone = RED;
            }
            default -> {
                return;
            }
        }
        c.textCentered(text, cx, y, fit(c, text, 1.4F, w - 2 * MARGIN), tone);
    }

    private static void bar(Canvas c, float x, float y, float w, float h, double f, int tone) {
        c.rect(x, y, w, h, TRACK);
        c.rect(x, y, (float) (Math.max(0, Math.min(1, f)) * w), h, tone);
    }

    private static void vertical(Canvas c, float x, float y, float w, float h, double f, int tone) {
        c.rect(x, y, w, h, TRACK);
        float fill = (float) (Math.max(0, Math.min(1, f)) * h);
        c.rect(x, y + h - fill, w, fill, tone);
    }

    private static void segments(Canvas c, float x, float y, float w, float h, int lit, int n, int tone) {
        float gap = 4;
        float sh = (h - gap * (n - 1)) / n;
        for (int i = 0; i < n; i++) {
            float sy = y + h - (i + 1) * sh - i * gap;
            c.rect(x, sy, w, sh, i < lit ? tone : TRACK);
        }
    }

    private static void frame(Canvas c, float x, float y, float w, float h, float t, int tone) {
        c.rect(x, y, w, t, tone);
        c.rect(x, y + h - t, w, t, tone);
        c.rect(x, y, t, h, tone);
        c.rect(x + w - t, y, t, h, tone);
    }

    private static int heatTone(double heat) {
        return heat > 0.85 ? RED : heat > 0.6 ? AMBER : GREEN;
    }

    private static boolean blink(double time, double hz) {
        return ((long) Math.floor(time * hz * 2) & 1) == 0;
    }

    private static float fit(Canvas c, String text, float wanted, float room) {
        return Math.min(wanted, room / Math.max(1F, c.textWidth(text, 1F)));
    }

}
