package dev.mirny.zarya.client.monitor;

import static dev.mirny.zarya.client.monitor.MonitorScreens.AMBER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.BG;
import static dev.mirny.zarya.client.monitor.MonitorScreens.CYAN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER;
import static dev.mirny.zarya.client.monitor.MonitorScreens.FOOTER_TEXT;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREEN;
import static dev.mirny.zarya.client.monitor.MonitorScreens.GREY;
import static dev.mirny.zarya.client.monitor.MonitorScreens.LED_OFF;
import static dev.mirny.zarya.client.monitor.MonitorScreens.LED_ON;
import static dev.mirny.zarya.client.monitor.MonitorScreens.RED;
import static dev.mirny.zarya.client.monitor.MonitorScreens.WHITE;
import static dev.mirny.zarya.client.monitor.MonitorScreens.YELLOW;
import static dev.mirny.zarya.client.monitor.MonitorScreens.verticalBar;

import dev.mirny.zarya.common.CyclotronParts;
import dev.mirny.zarya.common.CyclotronRecipes;
import dev.mirny.zarya.common.CyclotronView;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;

public final class CyclotronScreen {
    public enum Status { IDLE, OFF_TARGET, ON_TARGET, CRITICAL }

    public record Display(String recipe, String phase, double value, double low, double high, double beam, double coolant,
                          boolean running, double stray, String headline, String sub, String hint, int tone, int hintTone, String requirement,
                          boolean requirementMet) {
        public static final Display IDLE = new Display("", "", 0, 0, 0, 0, 0, false, 0, "STANDBY", "NO BATCH LOADED",
                "LOCK THE MOUNTS TO BEGIN", GREY, FOOTER_TEXT, "", true);

        public Status status() {
            if (!running) return Status.IDLE;
            if (value >= low && value <= high) return stray >= CRITICAL_STRAY ? Status.CRITICAL : Status.ON_TARGET;
            double margin = (high - low) * CRITICAL_MARGIN;
            return stray >= CRITICAL_STRAY || value < low - margin || value > high + margin ? Status.CRITICAL : Status.OFF_TARGET;
        }

        public static Display of(CyclotronView v) {
            double beam = v.beam() / (double) (CyclotronRecipes.LEVELS - 1);
            double coolant = v.coolant() / (double) (CyclotronRecipes.LEVELS - 1);
            if (v.state() == 2) {
                String phase = String.format(Locale.ROOT, "STEP %d/%d  %s  %d:%02d", v.phase() + 1, v.phases(), v.phaseName(),
                        (int) v.phaseLeft() / 60, (int) Math.ceil(v.phaseLeft()) % 60);
                String need = v.requiredMw() > 0 ? String.format(Locale.ROOT, "REACTOR OUTPUT %,.0f / %,.0f MW", v.outputMw(), v.requiredMw()) : "";
                return new Display(v.recipe(), phase, v.temp(), v.low(), v.high(), beam, coolant, true, v.stray(), "", "", "", GREY, GREY,
                        need, v.outputMw() >= v.requiredMw());
            }
            String head;
            String sub;
            String hint;
            int tone = GREY;
            int hintTone = FOOTER_TEXT;
            switch (v.state()) {
                case 1 -> {
                    if (v.warning()) {
                        head = String.format(Locale.ROOT, "STARTING IN %d", (int) Math.ceil(v.warn()));
                        sub = v.recipe();
                        hint = "CLEAR THE INNER CHAMBER";
                        tone = YELLOW;
                        hintTone = YELLOW;
                    } else {
                        head = "MOUNTS LOCKED";
                        sub = v.recipe();
                        hint = "PRESS START";
                        tone = GREEN;
                        hintTone = GREEN;
                    }
                }
                case 5 -> {
                    head = "RF DRIVE FAULT";
                    sub = "QUENCH UNRESPONSIVE";
                    hint = String.format(Locale.ROOT, "EVACUATE  T-%d", Math.max(0, (int) Math.ceil(CyclotronParts.BLAST_AT - Math.max(0, v.fault()))));
                    tone = RED;
                    hintTone = RED;
                }
                case 6 -> {
                    head = "CYCLOTRON OFFLINE";
                    sub = CyclotronParts.remaining(v.damaged()) + " PARTS DAMAGED";
                    hint = "REPAIR EVERYTHING. RF DRIVE LAST";
                    tone = RED;
                    hintTone = RED;
                }
                case 3 -> {
                    head = "BATCH COMPLETE";
                    sub = v.cells() + " CELLS READY";
                    hint = "RELEASE, THEN UNFOLD AND TAKE";
                    tone = GREEN;
                    hintTone = GREEN;
                }
                case 4 -> {
                    head = "BATCH FAILED";
                    sub = v.failure();
                    hint = "RELEASE THE MOUNTS";
                    tone = RED;
                    hintTone = RED;
                }
                default -> {
                    head = "STANDBY";
                    sub = v.mix() && v.loaded() < 3 ? "FUSION BLEND SELECTED"
                            : v.recipe().isEmpty() ? "NO BATCH LOADED" : v.recipe() + " SELECTED";
                    hint = v.readyCells() > 0 ? "UNFOLD AND TAKE THE FINISHED CELLS"
                            : v.loaded() < 3 ? (v.mix() ? "LOAD CELLS TO BLEND  " : "LOAD EMPTY CELLS  ") + v.loaded() + "/3"
                            : v.lockedCount() < 3 ? "LOCK THE CELLS  " + v.lockedCount() + "/3" : "LOCK THE MOUNTS TO BEGIN";
                }
            }
            if (v.lockout() > 0) {
                hint = String.format(Locale.ROOT, "COOLING DOWN  %d:%02d", (int) v.lockout() / 60, (int) Math.ceil(v.lockout()) % 60);
                hintTone = YELLOW;
            }
            return new Display("", "", 0, 0, 0, beam, coolant, false, 0, head, sub, hint, tone, hintTone, "", true);
        }
    }

    static final double CRITICAL_MARGIN = 0.75;
    static final double CRITICAL_STRAY = 0.5;
    private static final float MARGIN = 12;
    private static final float FOOTER_HEIGHT = 18;
    private static final float ICON_OFFSET = 104;
    private static final float ICON_R = 19;
    private static final float BAR_W = 34;
    private static final float BAR_TOP = 46;
    private static final float BAR_H = 146;

    private CyclotronScreen() {
    }

    public static void draw(Canvas c, int w, int h, Snapshot s, float time, double bsodAge) {
        draw(c, w, h, s, time, Display.of(dev.mirny.zarya.client.CyclotronState.get()));
    }

    public static void draw(Canvas c, int w, int h, Snapshot s, float time, Display d) {
        c.layer(0);
        c.rect(0, 0, w, h, s.powerOn() ? BG : MonitorScreens.OFF);
        if (!s.powerOn()) return;
        Status status = d.status();
        int tone = status == Status.ON_TARGET ? GREEN : status == Status.OFF_TARGET ? YELLOW : status == Status.CRITICAL ? RED : GREY;

        c.layer(1);
        String title = "CYCLOTRON";
        c.text(title, MARGIN, 8, 1.6F, CYAN);
        c.rect(MARGIN, 24, c.textWidth(title, 1.6F) + 8, 2, CYAN);

        column(c, MARGIN, "BEAM", d.beam(), AMBER);
        column(c, w - MARGIN - BAR_W, "COOLANT", d.coolant(), CYAN);

        float cx = w / 2F;
        float left = MARGIN + BAR_W + 14;
        float right = w - MARGIN - BAR_W - 14;
        float room = right - left;
        c.layer(2);
        if (status == Status.IDLE) {
            c.textCentered(d.headline(), cx, 78, scale(c, d.headline(), 2.2F, room), d.tone());
            c.textCentered(d.sub(), cx, 112, scale(c, d.sub(), 1.3F, room), WHITE);
            c.textCentered(d.hint(), cx, 134, scale(c, d.hint(), 1.1F, room), d.hintTone());
        } else {
            c.textCentered(d.recipe(), cx, 44, scale(c, d.recipe(), 1.5F, room), WHITE);
            String value = format(d.value());
            float vs = scale(c, value, 3.4F, 2 * (ICON_OFFSET - ICON_R - 8));
            c.textCentered(value, cx, 78, vs, tone);
            c.rect(cx - c.textWidth(value, vs) / 2F, 78 + 9 * vs + 3, c.textWidth(value, vs), 2, tone);
            c.textCentered("TARGET", cx, 126, 1F, GREY);
            String target = format(d.low()) + " - " + format(d.high());
            c.textCentered(target, cx, 138, scale(c, target, 1.9F, room - 20), WHITE);
            icon(c, status, cx - ICON_OFFSET, 92, ICON_R);
            icon(c, status, cx + ICON_OFFSET, 92, ICON_R);
            c.textCentered(d.phase(), cx, 168, scale(c, d.phase(), 1.4F, room), tone);
            if (!d.requirement().isEmpty()) c.textCentered(d.requirement(), cx, 190, scale(c, d.requirement(), 1F, room), d.requirementMet() ? GREEN : RED);
        }
        footer(c, w, h, s);
    }

    private static void column(Canvas c, float x, String label, double fraction, int color) {
        c.layer(2);
        c.textCentered(label, x + BAR_W / 2F, 33, 1.1F, WHITE);
        verticalBar(c, x, BAR_TOP, BAR_W, BAR_H, fraction, color);
        c.textCentered(String.format(Locale.ROOT, "%.0f %%", fraction * 100), x + BAR_W / 2F, BAR_TOP + BAR_H + 8, 1.1F, WHITE);
    }

    private static void icon(Canvas c, Status status, float cx, float cy, float r) {
        c.layer(3);
        switch (status) {
            case ON_TARGET -> {
                ring(c, cx, cy, r, GREEN);
                stroke(c, cx - r * 0.45F, cy + r * 0.02F, cx - r * 0.12F, cy + r * 0.38F, r * 0.16F, GREEN);
                stroke(c, cx - r * 0.12F, cy + r * 0.38F, cx + r * 0.5F, cy - r * 0.3F, r * 0.16F, GREEN);
            }
            case OFF_TARGET -> {
                ring(c, cx, cy, r, YELLOW);
                stroke(c, cx - r * 0.38F, cy - r * 0.38F, cx + r * 0.38F, cy + r * 0.38F, r * 0.16F, YELLOW);
                stroke(c, cx + r * 0.38F, cy - r * 0.38F, cx - r * 0.38F, cy + r * 0.38F, r * 0.16F, YELLOW);
            }
            case CRITICAL -> {
                float k = r * 1.15F;
                float ax = cx, ay = cy - k, bx = cx - k, by = cy + k * 0.8F, dx = cx + k, dy = cy + k * 0.8F;
                float t = r * 0.16F;
                stroke(c, ax, ay, bx, by, t, RED);
                stroke(c, bx, by, dx, dy, t, RED);
                stroke(c, dx, dy, ax, ay, t, RED);
                stroke(c, cx, cy - k * 0.35F, cx, cy + k * 0.2F, t * 1.3F, RED);
                c.disc(cx, cy + k * 0.5F, t * 0.8F, RED);
            }
            default -> {
            }
        }
    }

    private static void ring(Canvas c, float cx, float cy, float r, int color) {
        c.arc(cx, cy, r * 0.82F, r, 0, 360, color);
    }

    private static void stroke(Canvas c, float x0, float y0, float x1, float y1, float t, int color) {
        float dx = x1 - x0, dy = y1 - y0;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        float nx = -dy / len * t / 2F, ny = dx / len * t / 2F;
        c.quad(x0 + nx, y0 + ny, x1 + nx, y1 + ny, x1 - nx, y1 - ny, x0 - nx, y0 - ny, color);
        c.disc(x0, y0, t / 2F, color);
        c.disc(x1, y1, t / 2F, color);
    }

    private static String format(double kelvin) {
        return String.format(Locale.ROOT, "%,.0f K", kelvin);
    }

    private static float scale(Canvas c, String text, float wanted, float room) {
        return Math.min(wanted, room / Math.max(1F, c.textWidth(text, 1F)));
    }

    private static void footer(Canvas c, int w, int h, Snapshot s) {
        c.layer(1);
        c.rect(0, h - FOOTER_HEIGHT, w, FOOTER_HEIGHT, FOOTER);
        c.layer(2);
        c.text("ZARYA - CYCLOTRON", 10, h - 14, 1.2F, FOOTER_TEXT);
        for (int i = 0; i < 3; i++) {
            c.rect(w - 50 + i * 14, h - 13, 10, 8, s.powerOn() ? LED_ON : LED_OFF);
        }
    }
}
