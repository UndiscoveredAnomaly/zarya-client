package dev.mirny.zarya.common;

import java.util.Locale;

public enum MedicalSupply {
    GAUZE(12, 1), SUTURE(1, 10), MESH(1, 15), OINTMENT(1, 8),
    SCALPEL(1, 1), HEMOSTAT(1, 1), RETRACTOR(1, 1), BONE_SAW(1, 1), CAUTERY(1, 1), BONE_SETTER(1, 1), BONE_GEL(1, 5), AUTOPSY_SCANNER(1, 1),
    SURGICAL_DRAPES(1, 1), SURGICAL_DRILL(1, 1), BLOOD_FILTER(1, 1), SURGICAL_TAPE(1, 5),
    LASER_SCALPEL(1, 1), MECHANICAL_PINCHES(1, 1), SEARING_TOOL(1, 1),
    BLOOD_BAG(1, 200), SALINE_BAG(1, 200),
    HEART(1, 100), LUNGS(1, 100), LIVER(1, 100), STOMACH(1, 100);

    public static final java.util.List<MedicalSupply> CRATE = java.util.List.of(
            GAUZE, GAUZE, SUTURE, MESH, OINTMENT, BONE_GEL, BLOOD_BAG, BLOOD_BAG, SALINE_BAG);

    public final int stack;
    public final int uses;

    MedicalSupply(int stack, int uses) {
        this.stack = stack;
        this.uses = uses;
    }

    public boolean switches() {
        return this == LASER_SCALPEL || this == MECHANICAL_PINCHES || this == SEARING_TOOL;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public boolean bag() {
        return this == BLOOD_BAG || this == SALINE_BAG;
    }

    public boolean organ() {
        return ordinal() >= HEART.ordinal();
    }
}
