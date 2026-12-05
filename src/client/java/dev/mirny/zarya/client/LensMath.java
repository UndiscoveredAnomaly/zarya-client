package dev.mirny.zarya.client;

final class LensMath {
    static final float FRONT_MARGIN = 1.2F;

    static final float FADE_SHARE = 0.3F;

    static double window(double ndcX, double ndcY, double x0, double y0, double x1, double y1, double fade) {
        double dxLo = x0 <= -0.999 ? 1e3 : ndcX - x0;
        double dyLo = y0 <= -0.999 ? 1e3 : ndcY - y0;
        double dxHi = x1 >= 0.999 ? 1e3 : x1 - ndcX;
        double dyHi = y1 >= 0.999 ? 1e3 : y1 - ndcY;
        double t = Math.max(0, Math.min(1, Math.min(Math.min(dxLo, dxHi), Math.min(dyLo, dyHi)) / fade));
        return t * t * (3 - 2 * t);
    }
    static final float FADE_BAND = 8F;
    static float diskInner(double chi) {
        return (float) (Kerr.isco(chi) / 2);
    }
    static final float REACH_MIN = 14F;
    static final float REACH_MIN_SPINNING = 24F;
    static final float BOX_MARGIN = 1.3F;
    static final float DISK_GAIN = 0.8F;

    static final class Params {
        float camX, camY, camZ;
        float rightX, rightY, rightZ, upX, upY, upZ, fwdX, fwdY, fwdZ;
        float tanX, tanY;
        float frontZ, band, projM22, projM32, horizonBlocks;
        float inner, outer, level;
        float spin;
        float boxX0, boxY0, boxX1, boxY1;
        float strength;
        float fade;
    }

    private LensMath() {
    }

    static double linearDepth(double depth, double m22, double m32) {
        return m32 / Math.min(depth * 2 - 1 + m22, -1e-6);
    }

    static double behindWeight(double z, double frontZ, double band) {
        double t = Math.max(0, Math.min(1, (z - (frontZ - band)) / band));
        return t * t * (3 - 2 * t);
    }

    static Params params(double hx, double hy, double hz, float horizon, float strength, double chi, float diskOuter, float diskLevel,
                         double[] right, double[] up, double[] back, float m00, float m11, float m22, float m32) {
        double dBlocks = Math.sqrt(hx * hx + hy * hy + hz * hz);
        double viewZ = hx * -back[0] + hy * -back[1] + hz * -back[2];
        if (dBlocks <= horizon * 1.2 || viewZ <= horizon * FRONT_MARGIN) return null;
        Params p = new Params();
        p.camX = (float) (-hx / horizon);
        p.camY = (float) (-hy / horizon);
        p.camZ = (float) (-hz / horizon);
        p.rightX = (float) right[0];
        p.rightY = (float) right[1];
        p.rightZ = (float) right[2];
        p.upX = (float) up[0];
        p.upY = (float) up[1];
        p.upZ = (float) up[2];
        p.fwdX = (float) -back[0];
        p.fwdY = (float) -back[1];
        p.fwdZ = (float) -back[2];
        p.tanX = 1F / m00;
        p.tanY = 1F / m11;
        p.frontZ = (float) (viewZ - FRONT_MARGIN * horizon);
        p.band = FADE_BAND * horizon;
        p.projM22 = m22;
        p.projM32 = m32;
        p.horizonBlocks = horizon;
        p.inner = diskInner(chi);
        p.spin = (float) chi;
        p.outer = diskOuter > 0 && diskLevel > 0 ? diskOuter / horizon : 0F;
        p.level = diskLevel;
        p.strength = strength;

        double ndcX = m00 * (hx * right[0] + hy * right[1] + hz * right[2]) / viewZ;
        double ndcY = m11 * (hx * up[0] + hy * up[1] + hz * up[2]) / viewZ;
        double reach = Math.max(chi > 0 ? REACH_MIN_SPINNING : REACH_MIN, 1.15 * p.outer) * horizon;
        if (dBlocks <= reach * 1.05) {
            p.boxX0 = -1F;
            p.boxY0 = -1F;
            p.boxX1 = 1F;
            p.boxY1 = 1F;
            p.fade = 0.5F;
            return p;
        }
        double angle = Math.asin(reach / dBlocks);
        double hxHalf = m00 * Math.tan(angle) * BOX_MARGIN;
        double hyHalf = m11 * Math.tan(angle) * BOX_MARGIN;
        p.boxX0 = (float) Math.max(-1, ndcX - hxHalf);
        p.boxX1 = (float) Math.min(1, ndcX + hxHalf);
        p.boxY0 = (float) Math.max(-1, ndcY - hyHalf);
        p.boxY1 = (float) Math.min(1, ndcY + hyHalf);
        if (p.boxX0 >= p.boxX1 || p.boxY0 >= p.boxY1) return null;
        p.fade = (float) Math.max(0.05, Math.min(0.5, FADE_SHARE * Math.min(p.boxX1 - p.boxX0, p.boxY1 - p.boxY0)));
        return p;
    }
}
