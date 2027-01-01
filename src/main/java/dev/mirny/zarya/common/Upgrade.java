package dev.mirny.zarya.common;

import java.util.Locale;

public enum Upgrade {
    MRSA_MARGIN("MRSA STRESS MARGIN", 8_000, null, true,
            "MRSA INTEGRITY TAKES NO DAMAGE UNTIL STRESS REACHES 90 % INSTEAD OF 85 %."),
    RAIL_RELIEF("MASS LINING REINFORCEMENT", 6_000, null, true,
            "THE M.A.S.S. LINING CAN WARM UP 25 % FASTER BEFORE IT TRIPS."),
    CBL_DAMPING("CBL PRESSURE DAMPING", 7_000, null, true,
            "CBL PRESSURE BUILDS 20 % MORE SLOWLY."),
    GENERATOR_TANKS("GENERATOR TANK EXTENSION", 5_000, null, true,
            "EACH GENERATOR HOLDS 45 MINUTES OF FUEL INSTEAD OF 30."),
    EXTERNAL_CAP("STARTUP TRANSFORMER COOLING", 9_000, null, true,
            "THE STARTUP TRANSFORMER CARRIES 2,400 MW INSTEAD OF 2,000."),
    DEMAND_FORECAST("DEMAND FORECAST", 4_000, null, true,
            "DATUM ANNOUNCES A RISE IN GRID DEMAND THIRTY MINUTES BEFORE IT STARTS."),
    PRIMARY_GRACE("BATTERY BANK EXTENSION", 6_000, null, true,
            "THE BATTERY FEEDS THE ESSENTIAL BUS FOR 45 MINUTES INSTEAD OF 30."),
    NORMAL_TARGET("NORMAL TARGET ASSEMBLY", 6_000, null, true,
            "THE CYCLOTRON CAN MAKE NORMAL FUEL CELLS. NEEDS 1,000 MW OF OUTPUT TO THE GRID."),
    REACTIVE_TARGET("REACTIVE TARGET ASSEMBLY", 12_000, NORMAL_TARGET, true,
            "THE CYCLOTRON CAN MAKE REACTIVE FUEL CELLS. NEEDS 1,500 MW OF OUTPUT TO THE GRID."),
    FUSION_ARRAY("CYCLOTRON FUSION ARRAY", 20_000, REACTIVE_TARGET, true,
            "THE CYCLOTRON CAN BLEND THREE CELLS INTO BUFFERED, SPLIT, OVERDRIVE, CRITICAL AND REPROCESSED CELLS. A CRITICAL FAULT DESTROYS IT.");

    public enum Status {
        INSTALLED, AVAILABLE, LOCKED, NEED, UNAVAILABLE
    }

    private static final int RETIRED_BIT = 9;

    public final String label;
    public final long price;
    public final Upgrade requires;
    public final boolean built;
    public final String description;

    Upgrade(String label, long price, Upgrade requires, boolean built, String description) {
        this.label = label;
        this.price = price;
        this.requires = requires;
        this.built = built;
        this.description = description;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Upgrade byId(String id) {
        for (Upgrade u : values()) {
            if (u.id().equals(id.toLowerCase(Locale.ROOT))) return u;
        }
        return null;
    }

    public int bit() {
        return 1 << (ordinal() >= RETIRED_BIT ? ordinal() + 1 : ordinal());
    }

    public static Status status(Upgrade u, int owned, long budget) {
        if ((owned & u.bit()) != 0) return Status.INSTALLED;
        if (!u.built) return Status.UNAVAILABLE;
        if (u.requires != null && (owned & u.requires.bit()) == 0) return Status.LOCKED;
        if (budget < u.price) return Status.NEED;
        return Status.AVAILABLE;
    }

    public static Upgrade at(int index) {
        Upgrade[] all = values();
        return all[Math.floorMod(index, all.length)];
    }

    public static String money(long dollars) {
        return "$" + String.format(Locale.ROOT, "%,d", dollars);
    }
}
