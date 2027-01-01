package dev.mirny.zarya.panel;

public final class LitShape {
    public static final float SKIN = 0.014F;
    public static final float CAP_DOWN = -0.14F;
    private static final float TOP = 1, EDGE = 0.9F, SIDE = 0.74F;
    private static final int CAP_SIDES = 24;
    private static final float[][] CAP = {{0.44F, 0.27F}, {0.44F, 0.34F}, {0.39F, 0.39F}, {0.32F, 0.39F}, {0.22F, 0.375F}, {0, 0.37F}};
    private static final float[] CAP_SHADE = {SIDE, EDGE, TOP, 0.96F, TOP};

    public interface Sink {
        void point(float a, float b, float h, float shade);
    }

    private LitShape() {
    }

    public static void lamp(Sink to, float a0, float a1, float b0, float b1, float h) {
        float tall = b1 - b0;
        block(to, a0, a1, b0, b1, h - 0.286F * tall, h + SKIN, 0.125F * tall);
    }

    public static void block(Sink to, float a0, float a1, float b0, float b1, float low, float high, float bevel) {
        float l = a0 - SKIN, r = a1 + SKIN, d = b0 - SKIN, u = b1 + SKIN;
        float shoulder = high - bevel;
        ring(to, l, r, d, u, low, l, r, d, u, shoulder, SIDE);
        if (bevel > 0) ring(to, l, r, d, u, shoulder, l + bevel, r - bevel, d + bevel, u - bevel, high, EDGE);
        quad(to, l + bevel, d + bevel, high, r - bevel, d + bevel, high, r - bevel, u - bevel, high, l + bevel, u - bevel, high, TOP);
    }

    private static void ring(Sink to, float l, float r, float d, float u, float h, float l2, float r2, float d2, float u2, float h2, float shade) {
        quad(to, l, d, h, r, d, h, r2, d2, h2, l2, d2, h2, shade);
        quad(to, r, d, h, r, u, h, r2, u2, h2, r2, d2, h2, shade);
        quad(to, r, u, h, l, u, h, l2, u2, h2, r2, u2, h2, shade);
        quad(to, l, u, h, l, d, h, l2, d2, h2, l2, u2, h2, shade);
    }

    public static void cap(Sink to, float a, float b, float pushed) {
        for (int k = 0; k + 1 < CAP.length; k++) {
            float r0 = CAP[k][0] + (CAP[k][0] > 0 ? SKIN : 0), r1 = CAP[k + 1][0] + (CAP[k + 1][0] > 0 ? SKIN : 0);
            float h0 = CAP[k][1] + SKIN + pushed, h1 = CAP[k + 1][1] + SKIN + pushed;
            for (int i = 0; i < CAP_SIDES; i++) {
                double t0 = Math.PI * 2 * i / CAP_SIDES, t1 = Math.PI * 2 * (i + 1) / CAP_SIDES;
                float c0 = (float) Math.cos(t0), s0 = (float) Math.sin(t0), c1 = (float) Math.cos(t1), s1 = (float) Math.sin(t1);
                float y = b + CAP_DOWN;
                quad(to, a + r0 * c0, y + r0 * s0, h0, a + r0 * c1, y + r0 * s1, h0, a + r1 * c1, y + r1 * s1, h1, a + r1 * c0, y + r1 * s0, h1, CAP_SHADE[k]);
            }
        }
    }

    private static void quad(Sink to, float a, float b, float h, float a2, float b2, float h2, float a3, float b3, float h3, float a4, float b4, float h4, float shade) {
        to.point(a, b, h, shade);
        to.point(a2, b2, h2, shade);
        to.point(a3, b3, h3, shade);
        to.point(a4, b4, h4, shade);
    }
}
