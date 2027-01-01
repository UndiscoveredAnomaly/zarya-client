package dev.mirny.zarya.common;

public final class CoreNeeds {
    private CoreNeeds() {
    }

    public static double constriction(double gas) {
        return 0.18 + 0.50 * Math.pow(Math.max(0, gas), 0.6);
    }

    public static double feed(double gas) {
        return 0.22 + 0.95 * Math.pow(Math.max(0, gas), 0.45);
    }
}
