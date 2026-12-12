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
                          boolean requirementMet, int step, int steps, String stepName, double stepLeft, double outputMw, double requiredMw) {
        public static final Display IDLE = new Display("", "", 0, 0, 0, 0, 0, false, 0, "STANDBY", "NO BATCH",
                "LOCK MOUNTS", GREY, FOOTER_TEXT, "", true);

        public Display(String recipe, String phase, double value, double low, double high, double beam, double coolant,
                       boolean running, double stray, String headline, String sub, String hint, int tone, int hintTone,
                       String requirement, boolean requirementMet) {
            this(recipe, phase, value, low, high, beam, coolant, running, stray, headline, sub, hint, tone, hintTone, requirement,
                    requirementMet, 0, 0, phase, 0, 0, 0);
        }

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
                        need, v.outputMw() >= v.requiredMw(), v.phase() + 1, v.phases(), v.phaseName(), v.phaseLeft(), v.outputMw(), v.requiredMw());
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
                        hint = "CLEAR INNER CHAMBER";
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
                    sub = "QUENCH FAULT";
                    hint = String.format(Locale.ROOT, "EVACUATE  T-%d", Math.max(0, (int) Math.ceil(CyclotronParts.BLAST_AT - Math.max(0, v.fault()))));
                    tone = RED;
                    hintTone = RED;
                }
                case 6 -> {
                    head = "CYCLOTRON OFFLINE";
                    sub = CyclotronParts.remaining(v.damaged()) + " PARTS FAULTED";
                    hint = "RF DRIVE: REPAIR LAST";
                    tone = RED;
                    hintTone = RED;
                }
                case 3 -> {
                    head = "BATCH COMPLETE";
                    sub = v.cells() + " CELLS";
                    hint = "RELEASE MOUNTS";
                    tone = GREEN;
                    hintTone = GREEN;
                }
                case 4 -> {
                    head = "BATCH FAILED";
                    sub = v.failure();
                    hint = "RELEASE MOUNTS";
                    tone = RED;
                    hintTone = RED;
                }
                default -> {
                    head = "STANDBY";
                    sub = v.mix() && v.loaded() < 3 ? "FUSION BLEND"
                            : v.recipe().isEmpty() ? "NO BATCH" : v.recipe();
                    hint = v.readyCells() > 0 ? "TAKE CELLS"
                            : v.loaded() < 3 ? (v.mix() ? "BLEND " : "LOAD ") + v.loaded() + "/3"
                            : v.lockedCount() < 3 ? "LOCK CELLS " + v.lockedCount() + "/3" : "LOCK MOUNTS";
                }
            }
            if (v.lockout() > 0) {
                hint = String.format(Locale.ROOT, "COOLDOWN %d:%02d", (int) v.lockout() / 60, (int) Math.ceil(v.lockout()) % 60);
                hintTone = YELLOW;
            }
            return new Display("", "", 0, 0, 0, beam, coolant, false, 0, head, sub, hint, tone, hintTone, "", true);
        }
    }

    static final double CRITICAL_MARGIN = 0.75;
    static final double CRITICAL_STRAY = 0.5;

    private CyclotronScreen() {
    }

    public static void draw(Canvas c, int w, int h, Snapshot s, float time, double bsodAge) {
        draw(c, w, h, s, time, Display.of(dev.mirny.zarya.client.CyclotronState.get()));
    }

    private static int op(int tone) {
        return tone == GREEN ? Op.OK : tone == YELLOW || tone == AMBER ? Op.WARN : tone == RED ? Op.AL : Op.DIM2;
    }

    public static void draw(Canvas raw, int fw, int fh, Snapshot s, float time, Display d) {
        raw.layer(0);
        raw.rect(0, 0, fw, fh, s.powerOn() ? Op.BG : MonitorScreens.OFF);
        if (!s.powerOn()) return;
        Canvas c = Op.hi(raw, Op.MINI_SCALE);
        float w = fw * Op.MINI_SCALE;
        float h = fh * Op.MINI_SCALE;
        Status status = d.status();
        boolean live = status != Status.IDLE;
        int tc = status == Status.ON_TARGET ? Op.OK : status == Status.OFF_TARGET ? Op.WARN : status == Status.CRITICAL ? Op.AL : Op.DIM;
        float y = Op.chrome(c, w, h, "CYCLOTRON", s.alertCode(), null, 0, "ZARYA - CYCLOTRON", true);
        float y1 = Op.bottom(h, true);

        String head = live ? status == Status.ON_TARGET ? "RUNNING" : status == Status.OFF_TARGET ? "OFF TARGET" : "CRITICAL" : d.headline();
        String sub = live ? d.recipe() : d.sub();
        String hint = live ? "" : d.hint();
        int hc = live ? tc : op(d.tone());
        int hintCol = live ? tc : op(d.hintTone());
        Op.box(c, 14, y, w - 28, 116, Op.PAN, hc, 3);
        c.rect(14, y, 14, 116, hc);
        Op.t(c, head, 46, y + 66, Op.fit(c, head, 60, w - 100), hc);
        float hw = hint.isEmpty() ? 0 : Op.width(c, hint, Op.fit(c, hint, 22, (w - 92) / 2));
        Op.t(c, sub, 46, y + 98, Op.fit(c, sub, 22, w - 110 - hw), Op.TX);
        if (!hint.isEmpty()) Op.tr(c, hint, w - 34, y + 98, Op.fit(c, hint, 22, (w - 92) / 2), hintCol);

        float y2 = y + 128;
        float mh = 232;
        float tw = 660;
        Op.blk(c, 14, y2, tw, mh, "CELL TEMPERATURE");
        Op.bf(c, 28, y2 + 36, 330, 100, "", live ? Op.n0(d.value()) : "--", live ? "K" : "", 0, live ? tc : Op.DIM, 0);
        double mid = (d.low() + d.high()) / 2;
        double dev = d.value() - mid;
        String devText = live ? String.format(Locale.ROOT, "DEV %+,.0f K", dev) : "--";
        Op.t(c, devText, 396, y2 + 80, Op.fit(c, devText, 34, tw - 400), live ? tc : Op.DIM);
        String target = live ? "TARGET " + Op.n0(d.low()) + " - " + Op.n0(d.high()) + " K" : "TARGET --";
        Op.t(c, target, 396, y2 + 112, Op.fit(c, target, 15, tw - 400), Op.DIM2);
        float bx = 30;
        float bw = tw - 32;
        float by = y2 + 158;
        Op.box(c, bx, by, bw, 34, Op.FBG, Op.DIM, 1.5F);
        if (live) {
            double span = Math.max(1, d.high() - d.low());
            double lo = d.low() - span * 1.25;
            double hi = d.high() + span * 1.25;
            c.rect(bx + (float) ((d.low() - lo) / (hi - lo)) * bw, by, (float) (span / (hi - lo)) * bw, 34, Op.OK_FILL);
            float mx = bx + (float) Math.max(0, Math.min(1, (d.value() - lo) / (hi - lo))) * bw;
            c.rect(mx - 4, by - 8, 8, 50, tc);
            Op.t(c, Op.n0(lo), bx, by + 60, 13, Op.DIM2);
            Op.tc(c, Op.n0(mid), bx + bw / 2, by + 60, 13, Op.DIM2);
            Op.tr(c, Op.n0(hi), bx + bw, by + 60, 13, Op.DIM2);
        }

        float rx = 14 + tw + 12;
        float rw = w - 14 - rx;
        double[] vals = {d.beam(), d.coolant()};
        String[] names = {"BEAM", "COOLANT"};
        int[] cols = {Op.WARN, Op.WATER};
        for (int i = 0; i < 2; i++) {
            float yy = y2 + i * (mh / 2 + 6);
            Op.blk(c, rx, yy, rw, mh / 2 - 6, names[i]);
            Op.bf(c, rx + 12, yy + 34, 150, mh / 2 - 50, "", Op.pct(vals[i] * 100), "%", 0, 0, 44);
            Op.lbar(c, rx + 176, yy + 44, rw - 190, mh / 2 - 72, vals[i], cols[i], -1, 14);
        }

        float y3 = y2 + mh + 12;
        float h3 = y1 - y3;
        float w3 = (w - 28 - 24) / 3;
        Op.fpl(c, 14, y3, w3, h3, "STEP", null, 0);
        int steps = Math.max(1, d.steps() > 0 ? d.steps() : 6);
        float sw = (w3 - 28) / steps;
        for (int i = 0; i < steps; i++) {
            boolean on = live && i < d.step();
            Op.box(c, 28 + i * sw, y3 + 46, sw - 5, 22, on ? tc : Op.FBG, Op.DIM, 1.5F);
        }
        String name = live && d.stepName() != null && !d.stepName().isEmpty() ? d.stepName().toUpperCase(Locale.ROOT) : "--";
        Op.tc(c, name, 14 + w3 / 2, y3 + h3 / 2 + 30, Op.fit(c, name, 60, w3 - 30), live ? tc : Op.DIM);
        if (live && d.steps() > 0) Op.t(c, "STEP " + d.step() + " OF " + d.steps(), 28, y3 + h3 - 18, 24, Op.FV);

        float tx = 14 + w3 + 12;
        Op.fpl(c, tx, y3, w3, h3, "TIME", null, 0);
        String left = live ? String.format(Locale.ROOT, "%d:%02d", (int) d.stepLeft() / 60, (int) Math.ceil(d.stepLeft()) % 60) : "--:--";
        Op.tc(c, left, tx + w3 / 2, y3 + h3 / 2 + 30, Op.fit(c, left, 64, w3 - 30), live ? tc : Op.DIM);

        float ox = 14 + 2 * (w3 + 12);
        Op.fpl(c, ox, y3, w3, h3, "REACTOR OUTPUT", null, 0);
        boolean need = live && d.requiredMw() > 0;
        int oc = !live ? Op.DIM : need ? (d.outputMw() >= d.requiredMw() ? Op.OK : Op.AL) : Op.FV;
        String out = live ? Op.n0(d.outputMw()) : "--";
        Op.tc(c, out, ox + w3 / 2, y3 + h3 / 2 + 22, Op.fit(c, out, 76, w3 - 30), oc);
        String of = need ? "OF " + Op.n0(d.requiredMw()) + " MW" : "MW";
        Op.tc(c, of, ox + w3 / 2, y3 + h3 / 2 + 60, Op.fit(c, of, 24, w3 - 30), Op.DIM2);
        double scaleMax = Math.max(1, Math.max(d.outputMw(), d.requiredMw() * 1.2));
        Op.lbar(c, ox + 12, y3 + h3 - 30, w3 - 24, 14, live ? d.outputMw() / scaleMax : 0, oc == Op.DIM ? Op.DIM2 : oc,
                need ? d.requiredMw() / scaleMax : -1, 30);
    }
}
