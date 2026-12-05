package dev.mirny.zarya.client;

import dev.mirny.zarya.common.ReactorConstants;

public final class CoreCollapse {
    public static final double AT = ReactorConstants.P4_COLLAPSE_AT;
    public static final double EJECTA_FROM = 44;
    public static final double EJECTA_TO = 58;
    public static final double CONTRACT_FROM = 52;
    public static final double INFALL_FROM = 50;
    public static final float CONTRACTED = 0.6F;
    public static final float HORIZON = 0.2F;
    public static final double DISK_RISE = 4;
    public static final float DISK_START = 10F;
    public static final float DISK_PEAK = 24F;
    public static final double DISK_PEAK_AT = 165;

    private CoreCollapse() {
    }

    public static boolean collapsed(double t) {
        return t >= AT;
    }

    public static float radiusScale(double t) {
        if (!(t > CONTRACT_FROM)) return 1F;
        if (t >= AT) return HORIZON;
        double u = (t - CONTRACT_FROM) / (AT - CONTRACT_FROM);
        return (float) (1 - (1 - CONTRACTED) * u * u);
    }

    public static float ejecta(double t) {
        if (!(t > EJECTA_FROM)) return 1F;
        if (t >= EJECTA_TO) return 0F;
        return (float) (1 - (t - EJECTA_FROM) / (EJECTA_TO - EJECTA_FROM));
    }

    public static float infall(double t) {
        if (!(t > INFALL_FROM)) return 0F;
        if (t >= AT) return 1F;
        return (float) (0.5 * (t - INFALL_FROM) / (AT - INFALL_FROM));
    }

    public static float disk(double t) {
        if (!(t > AT)) return 0F;
        return (float) Math.min(1, (t - AT) / DISK_RISE);
    }

    public static final double LENS_RISE = 0.5;

    public static float horizon(double t) {
        if (!(t > AT)) return 0F;
        return (float) Math.min(1, (t - AT) / LENS_RISE);
    }

    public static float diskOuter(double t) {
        if (!(t > AT)) return 0F;
        double u = Math.min(1, (t - AT) / (DISK_PEAK_AT - AT));
        return (float) (DISK_START + (DISK_PEAK - DISK_START) * (1 - (1 - u) * (1 - u)));
    }
}
