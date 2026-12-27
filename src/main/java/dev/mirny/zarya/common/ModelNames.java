package dev.mirny.zarya.common;

public final class ModelNames {
    private ModelNames() {
    }

    public static String fit(String name, int max) {
        if (name.length() <= max) return name;
        int start = name.length() - max;
        if (Character.isLowSurrogate(name.charAt(start))) start++;
        return name.substring(start);
    }
}
