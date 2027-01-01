package dev.mirny.zarya.common;

import java.util.Locale;

public enum ChemVessel {
    BEAKER_SMALL(60, 1), BEAKER_LARGE(120, 1), CHEM_CANISTER(500, 1),
    PILL(50, 16), PATCH(40, 16), VIAL(60, 1), VIAL_LARGE(120, 1), BOTTLE(50, 1), AUTOINJECTOR(25, 1), EPIPEN(15, 1), SYRINGE(15, 1);

    public final int capacity;
    public final int stack;

    ChemVessel(int capacity, int stack) {
        this.capacity = capacity;
        this.stack = stack;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public boolean beaker() {
        return this == BEAKER_SMALL || this == BEAKER_LARGE;
    }

    public boolean vial() {
        return this == VIAL || this == VIAL_LARGE;
    }

    public boolean bay() {
        return beaker() || vial();
    }

    public boolean injector() {
        return this == AUTOINJECTOR || this == EPIPEN;
    }

    public boolean pours() {
        return beaker() || vial() || this == CHEM_CANISTER || this == BOTTLE || this == SYRINGE;
    }

    public boolean takes() {
        return beaker() || vial() || this == BOTTLE || this == SYRINGE;
    }

    public boolean cup() {
        return beaker() || vial() || this == BOTTLE;
    }
}
