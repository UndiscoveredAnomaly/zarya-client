package dev.mirny.zarya.common;

import java.util.Locale;

public final class ReactorTemps {
    public static final double SCALE = 10_000;
    public static final double AMBIENT = ReactorConstants.AMBIENT;
    public static final double AMBIENT_K = AMBIENT;
    public static final double STALL_K = toKelvin(3000);
    public static final double LOW_K = toKelvin(4500);
    public static final double STABLE_K = toKelvin(6500);
    public static final double HIGH_K = toKelvin(8000);
    public static final double CRITICAL_K = toKelvin(9500);
    public static final double MAX_K = toKelvin(12000);
    public static final double STARTUP_LOW_K = toKelvin(5000);
    public static final double STARTUP_SPAN_K = 3600 * SCALE;
    public static final double RATE_WARN_K = SCALE;

    private static final String[] PREFIX = {"", "k", "M", "G", "T", "P", "E", "Z", "Y"};

    public record Text(String value, String unit) {
        public String label() {
            return value + " " + unit;
        }
    }

    private ReactorTemps() {
    }

    public static double toKelvin(double internal) {
        if (Double.isNaN(internal)) return Double.NaN;
        return AMBIENT_K + (internal - AMBIENT) * SCALE;
    }

    public static double fromKelvin(double kelvin) {
        if (Double.isNaN(kelvin)) return Double.NaN;
        return AMBIENT + (kelvin - AMBIENT_K) / SCALE;
    }

    public static double rateToKelvin(double internalRate) {
        return internalRate * SCALE;
    }

    @FunctionalInterface
    public interface Fit {
        boolean fits(String value, String unit);
    }

    public static Text format(double kelvin, Fit fit) {
        return format(kelvin, "K", fit);
    }

    public static Text formatRate(double kelvinPerSecond, Fit fit) {
        if (Double.isNaN(kelvinPerSecond)) return new Text("ERR", "K/S");
        String sign = kelvinPerSecond < 0 ? "-" : "+";
        Text t = format(Math.abs(kelvinPerSecond), "K/S", (v, u) -> fit.fits(sign + v, u));
        return new Text(sign + t.value(), t.unit());
    }

    public static Text format(double value, String unit, Fit fit) {
        if (Double.isNaN(value)) return new Text("ERR", unit);
        boolean negative = value < 0;
        double scaled = Math.abs(value);
        for (int i = 0; i < PREFIX.length; i++) {
            int maxDecimals = Math.min(i * 3, 18);
            for (int d = maxDecimals; d >= 0; d--) {
                String candidate = trim(formatFixed(scaled, d, negative));
                if (fit.fits(candidate, PREFIX[i] + unit)) {
                    return new Text(candidate, PREFIX[i] + unit);
                }
            }
            if (i < PREFIX.length - 1) scaled /= 1000;
        }
        return new Text(formatFixed(scaled, 0, negative), PREFIX[PREFIX.length - 1] + unit);
    }

    private static String formatFixed(double value, int decimals, boolean negative) {
        String pattern = decimals == 0 ? "%s%,.0f" : "%s%,." + decimals + "f";
        return String.format(Locale.ROOT, pattern, negative ? "-" : "", value);
    }

    private static String trim(String s) {
        if (s.indexOf('.') < 0) return s;
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == '0') end--;
        if (end > 0 && s.charAt(end - 1) == '.') end--;
        return s.substring(0, end);
    }
}
