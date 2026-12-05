package dev.mirny.zarya.client.monitor;

final class GarbleCanvas implements Canvas {
    private static final String GLYPHS = "#$%&@?!*+=<>/\\|~^0123456789ABCDEFXZ";

    private final Canvas inner;
    private final int seed;

    GarbleCanvas(Canvas inner, int seed) {
        this.inner = inner;
        this.seed = seed;
    }

    private static boolean bad(float... v) {
        for (float f : v) if (Float.isNaN(f) || Float.isInfinite(f)) return true;
        return false;
    }

    String scrub(String text) {
        if (!text.contains("NaN")) return text;
        StringBuilder out = new StringBuilder();
        int at = 0;
        int n = 0;
        for (int i = text.indexOf("NaN"); i >= 0; i = text.indexOf("NaN", at)) {
            out.append(text, at, i);
            java.util.Random r = new java.util.Random(seed * 31L + text.hashCode() * 17L + n++);
            int len = 3 + r.nextInt(3);
            for (int k = 0; k < len; k++) out.append(GLYPHS.charAt(r.nextInt(GLYPHS.length())));
            at = i + 3;
        }
        return out.append(text, at, text.length()).toString();
    }

    @Override
    public void layer(int layer) {
        inner.layer(layer);
    }

    @Override
    public void rect(float x, float y, float w, float h, int argb) {
        if (!bad(x, y, w, h)) inner.rect(x, y, w, h, argb);
    }

    @Override
    public void tri(float x0, float y0, float x1, float y1, float x2, float y2, int argb) {
        if (!bad(x0, y0, x1, y1, x2, y2)) inner.tri(x0, y0, x1, y1, x2, y2, argb);
    }

    @Override
    public void text(String text, float x, float y, float scale, int argb) {
        if (!bad(x, y, scale)) inner.text(scrub(text), x, y, scale, argb);
    }

    @Override
    public float textWidth(String text, float scale) {
        return inner.textWidth(scrub(text), scale);
    }
}
