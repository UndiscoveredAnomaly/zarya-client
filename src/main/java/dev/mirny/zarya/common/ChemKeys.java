package dev.mirny.zarya.common;

import java.util.List;

public final class ChemKeys {
    public static final List<String> ELEMENTS = List.of("al", "br", "c", "cl", "cu", "eth", "f", "h", "i", "fe", "li", "mn", "hg", "n", "o", "p", "k", "ra", "si", "ag", "na", "ph", "sug", "s", "h2so4");
    public static final List<Integer> AMOUNTS = List.of(1, 5, 10, 15, 20, 25, 30, 50, 100);
    public static final List<String> OUTPUTS = List.of("pill", "patch", "vial", "bottle", "inject");
    public static final List<Integer> UNITS = List.of(1, 5, 10, 15, 20, 25, 30, 40, 50);
    public static final List<String> COUNTS = List.of("1", "2", "3", "5", "10", "18", "all");
    public static final String LIGHT = "light_";

    private ChemKeys() {
    }

    public static int slot(String key) {
        return ELEMENTS.indexOf(key) + 1;
    }
}
