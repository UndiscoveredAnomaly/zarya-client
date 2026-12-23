package dev.mirny.zarya.client.monitor;

import dev.mirny.zarya.common.AlertCode;
import dev.mirny.zarya.common.NukeView;
import java.util.Locale;

public final class AlphaTakeover {
    static final String ARMED = "SELF-DESTRUCT ARMED";
    static final String INEVITABLE = "DETONATION INEVITABLE";

    private static final int BACK = 0xFF000000 | AlertCode.ALPHA.rgb();
    private static final int INK = 0xFF0D0A05;
    private static final float CAP = 0.7F;

    private AlphaTakeover() {
    }

    public static void draw(Canvas c, float w, float h, double left) {
        c.layer(0);
        c.rect(0, 0, w, h, BACK);
        String time = left < 0 ? null : clock(left);
        String line = left >= 0 && left <= NukeView.LOCK_AT ? INEVITABLE : ARMED;
        float ratio = w / h;
        if (ratio < 0.7F) tall(c, w, h, time, line);
        else if (ratio >= 2 || h < 160) flat(c, w, h, time, line);
        else full(c, w, h, time, line);
    }

    static String clock(double left) {
        long hundredths = (long) Math.ceil(left * 100 - 1e-6);
        return String.format(Locale.ROOT, "T-%d:%02d:%02d", hundredths / 6000, hundredths / 100 % 60, hundredths % 100);
    }

    private static void full(Canvas c, float w, float h, String time, String line) {
        float icon = Math.min(h * 0.5F, w * 0.34F);
        float pad = w * 0.055F;
        float x0 = pad + icon + pad;
        float room = w - x0 - pad;
        float cx = x0 + room / 2;
        float code = size(c, "CODE", h * 0.07F, room);
        float alpha = size(c, "ALPHA", h * 0.18F, room);
        float strip = size(c, line, h * 0.055F, room);
        float gap = h * 0.045F;
        float block = CAP * code + gap * 0.6F + CAP * alpha + gap + CAP * strip;
        float top = Math.max(block, icon * 0.93F);
        float big = time == null ? 0 : size(c, time, h * 0.2F, w * 0.9F);
        float start = (h - top - (time == null ? 0 : h * 0.09F + CAP * big)) / 2;
        trefoil(c, pad + icon / 2, start + top / 2, icon);
        float y = start + (top - block) / 2;
        y = middle(c, "CODE", cx, y, code) + gap * 0.6F;
        y = middle(c, "ALPHA", cx, y, alpha) + gap;
        middle(c, line, cx, y, strip);
        if (time != null) middle(c, time, w / 2, start + top + h * 0.09F, big);
    }

    private static void flat(Canvas c, float w, float h, String time, String line) {
        float icon = Math.min(h * (w / h >= 3 ? 0.72F : 0.6F), w * 0.27F);
        float pad = w * 0.04F;
        float x0 = pad + icon + pad * 0.8F;
        float room = w - x0 - pad;
        float cx = x0 + room / 2;
        float code = size(c, "CODE ALPHA", h * 0.17F, room);
        float big = time == null ? 0 : size(c, time, h * 0.36F, room);
        float strip = size(c, line, h * 0.12F, room);
        float gap = h * 0.085F;
        float y = (h - CAP * code - (time == null ? 0 : gap + CAP * big) - gap - CAP * strip) / 2;
        trefoil(c, pad + icon / 2, h / 2, icon);
        y = middle(c, "CODE ALPHA", cx, y, code) + gap;
        if (time != null) y = middle(c, time, cx, y, big) + gap;
        middle(c, line, cx, y, strip);
    }

    private static void tall(Canvas c, float w, float h, String time, String line) {
        String[] words = line.split(" ");
        float strip = Float.MAX_VALUE;
        for (String word : words) strip = Math.min(strip, size(c, word, h * 0.042F, w * 0.9F));
        float code = size(c, "CODE", h * 0.045F, w * 0.8F);
        float alpha = size(c, "ALPHA", h * 0.11F, w * 0.9F);
        float big = time == null ? 0 : size(c, time, h * 0.08F, w * 0.94F);
        float icon = w * 0.72F;
        float gap = h * 0.028F;
        float total = icon * 0.93F + gap + CAP * code + gap * 0.5F + CAP * alpha + gap + words.length * CAP * strip
                + (words.length - 1) * gap * 0.5F + (time == null ? 0 : gap * 1.6F + CAP * big);
        float y = (h - total) / 2;
        trefoil(c, w / 2, y + icon * 0.465F, icon);
        y += icon * 0.93F + gap;
        y = middle(c, "CODE", w / 2, y, code) + gap * 0.5F;
        y = middle(c, "ALPHA", w / 2, y, alpha) + gap;
        for (int i = 0; i < words.length; i++) y = middle(c, words[i], w / 2, y, strip) + (i < words.length - 1 ? gap * 0.5F : 0);
        if (time != null) middle(c, time, w / 2, y + gap * 1.6F, big);
    }

    private static void trefoil(Canvas c, float cx, float cy, float width) {
        AlertEmblem.draw(c, AlertCode.ALPHA, cx, cy, width * 100 / 96, INK, BACK);
    }

    private static float size(Canvas c, String text, float cap, float room) {
        return Math.min(cap / CAP, room * 10 / (c.textWidth(text, 1) - 1));
    }

    private static float middle(Canvas c, String text, float cx, float top, float px) {
        float scale = px / 10;
        c.text(text, cx - (c.textWidth(text, scale) - scale) / 2, top, scale, INK);
        return top + CAP * px;
    }
}
