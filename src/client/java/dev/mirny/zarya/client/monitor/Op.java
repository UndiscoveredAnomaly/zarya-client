package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.common.AlertCode;
import dev.mirny.zarya.common.ReactorTemps;
import java.util.Locale;

final class Op {
    static final int BG = 0xFF0A0805;
    static final int PAN = 0xFF16110A;
    static final int PAN2 = 0xFF110D08;
    static final int HDR = 0xFF241A0C;
    static final int LINE = 0xFFC99A3A;
    static final int DIM = 0xFF5E4718;
    static final int DIM2 = 0xFFA2833F;
    static final int TX = 0xFFF0E2BF;
    static final int FBG = 0xFF050301;
    static final int FV = 0xFFFFD27A;
    static final int OK = 0xFF7BD36A;
    static final int WARN = 0xFFFFB000;
    static final int AL = 0xFFFF4A2E;
    static final int WATER = 0xFFD9A34A;
    static final int CORE = 0xFFA8742A;
    static final int CORE_OFF = 0xFF3A2C14;
    static final int BTN = 0xFF2A1F0E;
    static final int BTN_ON = 0xFF8A6420;
    static final int INK = 0xFF120D04;
    static final int BADGE_INK = 0xFF04140A;
    static final int WHITE = 0xFFFFFFFF;
    static final int AUX_YELLOW = 0xFFFFD400;
    static final int REACTIVE = 0xFFB36BFF;
    static final int OK_FILL = 0xFF17331C;

    static final float MIN_TEXT = 0.35F;
    static final int MONITOR_SCALE = 2;
    static final int MINI_SCALE = 3;

    enum A { START, MIDDLE, END }

    private Op() {
    }

    static Canvas hi(Canvas c, float k) {
        return new Scaled(c, k);
    }

    static float sc(float px) {
        return px / 10F;
    }

    static float t(Canvas c, String s, float x, float base, float px, int col, A a) {
        float k = sc(px);
        float w = c.textWidth(s, k);
        float x0 = a == A.START ? x : a == A.MIDDLE ? x - w / 2 : x - w;
        c.text(s, x0, base - 7 * k, k, col);
        return w;
    }

    static float t(Canvas c, String s, float x, float base, float px, int col) {
        return t(c, s, x, base, px, col, A.START);
    }

    static float tr(Canvas c, String s, float x, float base, float px, int col) {
        return t(c, s, x, base, px, col, A.END);
    }

    static float tc(Canvas c, String s, float x, float base, float px, int col) {
        return t(c, s, x, base, px, col, A.MIDDLE);
    }

    static float fit(Canvas c, String s, float px, float maxW) {
        float w = c.textWidth(s, sc(px));
        return w <= maxW || w <= 0 ? px : px * maxW / w;
    }

    static float width(Canvas c, String s, float px) {
        return c.textWidth(s, sc(px));
    }

    static void fill(Canvas c, float x, float y, float w, float h, int col) {
        c.rect(x, y, w, h, col);
    }

    static void frame(Canvas c, float x, float y, float w, float h, int col, float sw) {
        float k = sw / 2;
        c.rect(x - k, y - k, w + sw, sw, col);
        c.rect(x - k, y + h - k, w + sw, sw, col);
        c.rect(x - k, y + k, sw, h - sw, col);
        c.rect(x + w - k, y + k, sw, h - sw, col);
    }

    static void box(Canvas c, float x, float y, float w, float h, int fill, int stroke, float sw) {
        c.rect(x, y, w, h, fill);
        if (sw > 0) frame(c, x, y, w, h, stroke, sw);
    }

    static void line(Canvas c, float x1, float y1, float x2, float y2, float w, int col) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len = (float) Math.hypot(dx, dy);
        if (len < 0.01F) return;
        float nx = -dy / len * w / 2;
        float ny = dx / len * w / 2;
        c.quad(x1 + nx, y1 + ny, x2 + nx, y2 + ny, x2 - nx, y2 - ny, x1 - nx, y1 - ny, col);
    }

    static void hline(Canvas c, float x1, float x2, float y, float w, int col) {
        c.rect(Math.min(x1, x2), y - w / 2, Math.abs(x2 - x1), w, col);
    }

    static void dashed(Canvas c, float x1, float x2, float y, float w, int col) {
        for (float x = Math.min(x1, x2); x < Math.max(x1, x2); x += 10) {
            c.rect(x, y - w / 2, Math.min(6, Math.max(x1, x2) - x), w, col);
        }
    }

    static void sq(Canvas c, float cx, float cy, float r, int col) {
        c.rect(cx - r, cy - r, 2 * r, 2 * r, col);
    }

    static void blk(Canvas c, float x, float y, float w, float h, String title) {
        box(c, x, y, w, h, PAN, DIM, 1.5F);
        box(c, x, y, w, 26, HDR, DIM, 1.5F);
        t(c, title, x + 10, y + 18, 13, LINE);
    }

    static void blk24(Canvas c, float x, float y, float w, float h, String title) {
        box(c, x, y, w, h, PAN, DIM, 1.5F);
        box(c, x, y, w, 24, HDR, DIM, 1.5F);
        t(c, title, x + 10, y + 17, 13, LINE);
    }

    static void blk(Canvas c, float x, float y, float w, float h, String title, float px) {
        float hh = px * 2;
        box(c, x, y, w, h, PAN, DIM, 1.5F);
        box(c, x, y, w, hh, HDR, DIM, 1.5F);
        t(c, title, x + px * 0.75F, y + hh / 2 + px * 0.35F, px, LINE);
    }

    static void bar(Canvas c, float w, float hh, String title, float px, String status, int statusCol) {
        c.rect(0, 0, w, hh, HDR);
        hline(c, 0, w, hh, 1.5F, LINE);
        float tw = t(c, title, px * 0.6F, hh / 2 + px * 0.35F, px, TX);
        if (status != null) {
            float sp = fit(c, status, px * 0.8F, w - tw - px * 2);
            tr(c, status, w - px * 0.6F, hh / 2 + sp * 0.35F, sp, statusCol);
        }
    }

    static void fpl(Canvas c, float x, float y, float w, float h, String title, String badge, int badgeCol) {
        box(c, x, y, w, h, PAN, DIM, 1.5F);
        box(c, x, y, w, 32, HDR, DIM, 1.5F);
        float bw = badge == null || badge.isEmpty() ? 0 : Math.max(width(c, badge, 13) + 20, 40);
        t(c, title, x + 12, y + 22, fit(c, title, 17, w - 30 - bw), TX);
        if (bw > 0) badge(c, x + w - bw - 8, y + 5, bw, 22, badge, badgeCol);
    }

    static void badge(Canvas c, float x, float y, float w, float h, String text, int col) {
        c.rect(x, y, w, h, col);
        tc(c, text, x + w / 2, y + h / 2 + 4.5F, fit(c, text, 13, w - 8), col == DIM || col == AL ? TX : BADGE_INK);
    }

    static int state(int st) {
        return st == 2 ? AL : st == 1 ? WARN : OK;
    }

    static void field(Canvas c, float x, float y, float w, String label, String val, String unit, int st) {
        t(c, label, x, y - 6, fit(c, label, 12, w), DIM2);
        int bc = st != 0 ? state(st) : DIM;
        box(c, x, y, w, 30, st == 2 ? AL : FBG, bc, st != 0 ? 2 : 1.5F);
        int fc = st == 2 ? WHITE : st == 1 ? WARN : FV;
        float uw = unit.isEmpty() ? 0 : width(c, unit, 12) + 6;
        if (!unit.isEmpty()) tr(c, unit, x + w - 8, y + 22, 12, st == 2 ? WHITE : DIM2);
        tr(c, val, x + w - 8 - uw, y + 23, fit(c, val, 21, w - 16 - uw), fc);
    }

    static void field(Canvas c, float x, float y, float w, String label, String val, String unit, int st, int col) {
        t(c, label, x, y - 6, fit(c, label, 12, w), DIM2);
        box(c, x, y, w, 30, FBG, st != 0 ? state(st) : DIM, st != 0 ? 2 : 1.5F);
        float uw = unit.isEmpty() ? 0 : width(c, unit, 12) + 6;
        if (!unit.isEmpty()) tr(c, unit, x + w - 8, y + 22, 12, DIM2);
        tr(c, val, x + w - 8 - uw, y + 23, fit(c, val, 21, w - 16 - uw), col);
    }

    static void fieldTemp(Canvas c, float x, float y, float w, String label, double kelvin, int st) {
        t(c, label, x, y - 6, fit(c, label, 12, w), DIM2);
        box(c, x, y, w, 30, st == 2 ? AL : FBG, st != 0 ? state(st) : DIM, st != 0 ? 2 : 1.5F);
        int fc = st == 2 ? WHITE : st == 1 ? WARN : FV;
        ReactorTemps.Text tf = ReactorTemps.format(kelvin, (v, u) -> width(c, v, 21)
                + (u.isEmpty() ? 0 : width(c, u, 12) + 6) <= w - 16);
        float uw = tf.unit().isEmpty() ? 0 : width(c, tf.unit(), 12) + 6;
        if (!tf.unit().isEmpty()) tr(c, tf.unit(), x + w - 8, y + 22, 12, st == 2 ? WHITE : DIM2);
        tr(c, tf.value(), x + w - 8 - uw, y + 23, fit(c, tf.value(), 21, w - 16 - uw), fc);
    }

    static ReactorTemps.Text temp(Canvas c, double kelvin, float px, float maxW) {
        return ReactorTemps.format(kelvin, (v, u) -> width(c, u.isEmpty() ? v : v + " " + u, px) <= maxW);
    }

    static ReactorTemps.Text rate(Canvas c, double rate, float px, float maxW) {
        return ReactorTemps.formatRate(rate, (v, u) -> width(c, u.isEmpty() ? v : v + " " + u, px) <= maxW);
    }

    static void bf(Canvas c, float x, float y, float w, float h, String label, String val, String unit, int st) {
        bf(c, x, y, w, h, label, val, unit, st, 0, 0);
    }

    static void bf(Canvas c, float x, float y, float w, float h, String label, String val, String unit, int st, int col,
                   float fs) {
        boolean tag = label != null && !label.isEmpty();
        float by = y + (tag ? 20 : 0);
        float bh = h - (tag ? 20 : 0);
        if (tag) t(c, label, x, y + 13, fit(c, label, 13, w), DIM2);
        box(c, x, by, w, bh, st == 2 ? AL : FBG, st != 0 ? state(st) : DIM, st != 0 ? 2.5F : 1.5F);
        int fc = col != 0 ? col : st == 2 ? WHITE : st == 1 ? WARN : FV;
        float px = fs > 0 ? fs : Math.min(bh * 0.58F, 76);
        float upx = Math.max(13, Math.min(px, 40) * 0.32F);
        float uw = unit.isEmpty() ? 12 : width(c, unit, upx) + 22;
        px = fit(c, val, px, w - uw - 16);
        float base = by + bh / 2 + px * 0.35F;
        tr(c, val, x + w - uw, base, px, fc);
        if (!unit.isEmpty()) tr(c, unit, x + w - 12, base, upx, DIM2);
    }

    static void lbar(Canvas c, float x, float y, float w, float h, double f, int col, double lim, int n) {
        if (Double.isNaN(f)) {
            f = 1;
            col = AL;
        }
        float cw = w / n;
        for (int i = 0; i < n; i++) {
            boolean on = (i + 0.5) / n <= f;
            if (on) c.rect(x + i * cw + 1, y, cw - 2.5F, h, col);
            else box(c, x + i * cw + 1, y, cw - 2.5F, h, PAN2, DIM, 1);
        }
        if (lim >= 0) c.rect(x + (float) lim * w - 1.25F, y - 4, 2.5F, h + 8, WARN);
    }

    static void segs(Canvas c, float x, float y, float w, String[] labels, int sel, float h) {
        float cw = w / labels.length;
        for (int i = 0; i < labels.length; i++) {
            boolean on = i == sel;
            box(c, x + i * cw, y, cw - 3, h, on ? BTN_ON : FBG, on ? LINE : DIM, 1.5F);
            tc(c, labels[i], x + i * cw + cw / 2 - 1.5F, y + h - 7, fit(c, labels[i], 12, cw - 8), on ? TX : DIM2);
        }
    }

    static void rowF(Canvas c, float x, float y, float w, String label, String val, int col, float sz) {
        t(c, label, x, y, Math.round(sz * 0.72F), DIM2);
        tr(c, val, x + w, y, fit(c, val, sz, w * 0.6F), col);
        hline(c, x, x + w, y + 9, 1, DIM);
    }

    static void rowL(Canvas c, float x, float y, float w, String label, String val, int col, float sz) {
        sq(c, x + 9, y - 7, 8, col == DIM2 || col == TX ? DIM : col);
        float lw = t(c, label, x + 28, y, Math.round(sz * 0.72F), DIM2);
        tr(c, val, x + w, y, fit(c, val, sz, w - 40 - lw), col);
        hline(c, x, x + w, y + 10, 1, DIM);
    }

    static void stripes(Canvas c, float x, float y, float w, float h) {
        c.rect(x, y, w, h, INK);
        float p = h * 1.2F;
        for (float i = -p; i < w + p; i += p) {
            float a = Math.max(x, x + i);
            float b = Math.min(x + w, x + i + h * 0.6F);
            float a2 = Math.max(x, x + i + h * 0.6F);
            float b2 = Math.min(x + w, x + i + h * 1.2F);
            if (b > a || b2 > a2) {
                float x0 = x + i;
                c.quad(clamp(x0, x, x + w), y + h, clamp(x0 + h * 0.6F, x, x + w), y + h,
                        clamp(x0 + h * 1.2F, x, x + w), y, clamp(x0 + h * 0.6F, x, x + w), y, WARN);
            }
        }
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    static int codeInk(AlertCode code) {
        return code == AlertCode.EPSILON ? WHITE : 0xFF111111;
    }

    static void codeChip(Canvas c, float x, float y, float w, float h, AlertCode code, boolean full, float px) {
        c.rect(x, y, w, h, 0xFF000000 | code.rgb());
        if (code == AlertCode.EPSILON) frame(c, x, y, w, h, 0xFF555555, 1.5F);
        String txt = full ? "CODE " + code.word() + "   " + code.strip() : "CODE " + code.word();
        float size = fit(c, txt, px, w - 16);
        tc(c, txt, x + w / 2, y + h / 2 + size * 0.35F, size, codeInk(code));
    }

    static float chrome(Canvas c, float w, float h, String title, AlertCode code, String status, int statusCol,
                        String foot, boolean footer) {
        boolean tight = w < 500;
        float hh = tight ? 104 : h >= 700 && w >= 700 ? 44 : 34;
        c.rect(0, 0, w, hh, HDR);
        hline(c, 0, w, hh, 1.5F, LINE);
        if (tight) {
            String[] words = title.split(" ");
            int half = (words.length + 1) / 2;
            String a = String.join(" ", java.util.Arrays.copyOfRange(words, 0, half));
            String b = String.join(" ", java.util.Arrays.copyOfRange(words, half, words.length));
            t(c, a, 12, 32, fit(c, a, 24, w - 24 - (status == null ? 0 : 90)), TX);
            t(c, b, 12, 60, fit(c, b, 24, w - 24), TX);
            if (status != null) tr(c, status, w - 12, 30, fit(c, status, 15, 86), statusCol);
            if (code != null) codeChip(c, 12, 70, w - 24, 26, code, false, 16);
        } else {
            float tw = t(c, title, 14, hh * 0.7F, fit(c, title, hh * 0.5F, w * 0.48F), TX);
            float right = w - 10;
            if (code != null) {
                String txt = w < 800 ? "CODE " + code.word() : "CODE " + code.word() + "   " + code.strip();
                float sz = hh * 0.36F;
                float cw = width(c, txt, sz) + 26;
                codeChip(c, w - cw - 10, hh * 0.16F, cw, hh * 0.68F, code, w >= 800, sz);
                right = w - cw - 24;
            }
            if (status != null) {
                float room = right - (14 + tw + 20);
                if (room > 30) tr(c, status, right, hh * 0.66F, fit(c, status, hh * 0.4F, room), statusCol);
            }
        }
        if (footer && h >= 500) {
            c.rect(0, h - 34, w, 34, HDR);
            hline(c, 0, w, h - 34, 1.5F, LINE);
            String f = tight ? foot.split(" - ")[0] : foot;
            float lampX = tight ? w - 14 : w - 128;
            t(c, f, 14, h - 12, fit(c, f, tight ? 11 : 14, lampX - 30), DIM2);
            sq(c, lampX, h - 17, 5, OK);
            if (!tight) tr(c, "DATUM LINK", w - 14, h - 12, 13, DIM2);
        }
        return hh + 14;
    }

    static float bottom(float h, boolean footer) {
        return footer && h >= 500 ? h - 34 - 12 : h - 8;
    }

    static String n0(double v) {
        return String.format(Locale.ROOT, "%,.0f", v);
    }

    static String pct(double v) {
        return Double.isNaN(v) ? "ERR" : String.format(Locale.ROOT, "%.0f", v);
    }

    record F(String label, String val, String unit, int st, int col, Double kelvin, Double rate) {
        F(String label, String val, String unit, int st) {
            this(label, val, unit, st, 0, null, null);
        }

        F(String label, String val, String unit, int st, int col) {
            this(label, val, unit, st, col, null, null);
        }

        static F temp(String label, double kelvin, int st) {
            return new F(label, null, "K", st, 0, kelvin, null);
        }

        static F rate(String label, double rate, int col) {
            return new F(label, null, "K/S", 0, col, null, rate);
        }
    }

    private static void bfTemp(Canvas c, float x, float y, float w, float h, String label, Double kelvin, Double rate,
                               int st, int col, float fs) {
        boolean tag = label != null && !label.isEmpty();
        float by = y + (tag ? 20 : 0);
        float bh = h - (tag ? 20 : 0);
        if (tag) t(c, label, x, y + 13, fit(c, label, 13, w), DIM2);
        box(c, x, by, w, bh, st == 2 ? AL : FBG, st != 0 ? state(st) : DIM, st != 0 ? 2.5F : 1.5F);
        int fc = col != 0 ? col : st == 2 ? WHITE : st == 1 ? WARN : FV;
        float px = fs > 0 ? fs : Math.min(bh * 0.58F, 76);
        float upx = Math.max(13, Math.min(px, 40) * 0.32F);
        float valuePx = px;
        float unitPx = upx;
        ReactorTemps.Fit fit = (v, u) -> width(c, v, valuePx)
                <= w - (u.isEmpty() ? 12 : width(c, u, unitPx) + 22) - 16;
        ReactorTemps.Text t = rate != null
                ? ReactorTemps.formatRate(rate, fit)
                : ReactorTemps.format(kelvin, fit);
        float uw = t.unit().isEmpty() ? 12 : width(c, t.unit(), upx) + 22;
        px = fit(c, t.value(), px, w - uw - 16);
        float base = by + bh / 2 + px * 0.35F;
        tr(c, t.value(), x + w - uw, base, px, fc);
        if (!t.unit().isEmpty()) tr(c, t.unit(), x + w - 12, base, upx, DIM2);
    }

    static void bf(Canvas c, float x, float y, float w, float h, F f, float fs) {
        if (f.kelvin != null || f.rate != null) {
            bfTemp(c, x, y, w, h, f.label, f.kelvin, f.rate, f.st, f.col, fs);
        } else {
            bf(c, x, y, w, h, f.label, f.val, f.unit, f.st, f.col, fs);
        }
    }

    static void grid(Canvas c, float x, float y, float w, float h, F[] items, int cols, float gap) {
        int rows = (items.length + cols - 1) / cols;
        float rh = (h - (rows - 1) * gap) / rows;
        float cw = (w - (cols - 1) * gap) / cols;
        for (int i = 0; i < items.length; i++) {
            F f = items[i];
            float fx = x + (i % cols) * (cw + gap);
            float fy = y + (i / cols) * (rh + gap);
            bf(c, fx, fy, cw, rh, f, Math.min(rh * 0.5F, 64));
        }
    }

    static int stateOf(int colour) {
        return colour == MonitorScreens.RED ? 2 : colour == MonitorScreens.AMBER ? 1 : 0;
    }

    private record Scaled(Canvas inner, float k) implements Canvas {
        @Override
        public void layer(int layer) {
            inner.layer(layer);
        }

        @Override
        public void rect(float x, float y, float w, float h, int argb) {
            inner.rect(x / k, y / k, w / k, h / k, argb);
        }

        @Override
        public void tri(float x0, float y0, float x1, float y1, float x2, float y2, int argb) {
            inner.tri(x0 / k, y0 / k, x1 / k, y1 / k, x2 / k, y2 / k, argb);
        }

        @Override
        public void text(String text, float x, float y, float scale, int argb) {
            inner.text(text, x / k, y / k, scale / k, argb);
        }

        @Override
        public float textWidth(String text, float scale) {
            return inner.textWidth(text, scale / k) * k;
        }
    }
}
