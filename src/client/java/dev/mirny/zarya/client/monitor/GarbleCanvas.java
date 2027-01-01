package dev.mirny.zarya.client.monitor;

public final class GarbleCanvas implements Canvas {
    private static final String GLYPHS = "#$%&@?!*+=<>/\\|~^0123456789ABCDEFXZ";

    static final long SHIFT_MILLIS = 500;
    private static final int MIN_LEN = 4;
    private static final int MAX_LEN = 5;

    private final Canvas inner;
    private final int seed;
    private final java.util.function.LongSupplier clock;

    GarbleCanvas(Canvas inner, int seed) {
        this(inner, seed, System::currentTimeMillis);
    }

    GarbleCanvas(Canvas inner, int seed, java.util.function.LongSupplier clock) {
        this.inner = inner;
        this.seed = seed;
        this.clock = clock;
    }

    private static boolean bad(float... v) {
        for (float f : v) if (Float.isNaN(f) || Float.isInfinite(f)) return true;
        return false;
    }

    String scrub(String text) {
        return text.contains("NaN") ? glyphs(text, seed, bucket()) : text;
    }

    public static String glitch(String text) {
        return text.isBlank() ? text : glyphs(text, 0, System.currentTimeMillis() / SHIFT_MILLIS);
    }

    private static String glyphs(String text, int seed, long bucket) {
        java.util.Random r = new java.util.Random(seed * 31L + text.hashCode() * 17L + bucket * 0x9E3779B97F4A7C15L);
        int len = MIN_LEN + r.nextInt(MAX_LEN - MIN_LEN + 1);
        StringBuilder out = new StringBuilder();
        for (int k = 0; k < len; k++) out.append(GLYPHS.charAt(r.nextInt(GLYPHS.length())));
        return out.toString();
    }

    private long bucket() {
        return clock.getAsLong() / SHIFT_MILLIS;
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
