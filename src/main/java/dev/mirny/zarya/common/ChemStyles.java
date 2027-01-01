package dev.mirny.zarya.common;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ChemStyles {
    public static final List<String> PILLS = Stream.concat(IntStream.rangeClosed(0, 22).mapToObj(i -> "pill_" + i), Stream.of("pill_happy")).toList();
    public static final List<String> PATCHES = Stream.of("blank", "brute_2", "burn_2", "both", "toxin_2", "suffocation_2", "mix", "brute", "burn", "toxin",
            "suffocation", "monke", "clown", "1", "2", "3", "4", "exclaimationpoint", "questionmark", "colonthree").map(s -> "patch_" + s).toList();
    public static final List<String> PENS = Stream.of("default", "brute", "burn", "tox", "oxy", "red", "medicinedrug").map(s -> "pen_" + s).toList();
    public static final List<String> VIAL_NAMES = List.of("sterile", "generic", "brute", "burn", "toxin", "oxyloss", "crit", "buff");

    private ChemStyles() {
    }

    public static List<String> of(ChemVessel vessel) {
        return switch (vessel) {
            case PILL -> PILLS;
            case PATCH -> PATCHES;
            case AUTOINJECTOR -> PENS;
            case VIAL -> VIAL_NAMES.stream().map(s -> "vial_" + s).toList();
            case VIAL_LARGE -> VIAL_NAMES.stream().map(s -> "vial_large_" + s).toList();
            default -> List.of();
        };
    }

    public static int model(ChemVessel vessel, int style) {
        int held = Math.max(0, Math.min(style, of(vessel).size() - 1));
        return vessel == ChemVessel.PILL || vessel == ChemVessel.PATCH ? held + 1 : held;
    }
}
