package dev.mirny.zarya.common;

import java.util.Locale;

public enum Upgrade {
    MRSA_MARGIN("MRSA STRESS MARGIN", 8_000, null, true,
            "MRSA INTEGRITY TAKES NO DAMAGE UNTIL STRESS REACHES 85 % INSTEAD OF 75 %."),
    RAIL_RELIEF("M.A.S.S. RAIL STRESS RELIEF", 6_000, null, true,
            "M.A.S.S. RAILS BUILD STRESS 25 % MORE SLOWLY."),
    CBL_DAMPING("CBL PRESSURE DAMPING", 7_000, null, true,
            "CBL PRESSURE BUILDS 20 % MORE SLOWLY."),
    GENERATOR_TANKS("GENERATOR TANK EXTENSION", 5_000, null, true,
            "EACH GENERATOR HOLDS 45 MINUTES OF FUEL INSTEAD OF 30."),
    EXTERNAL_CAP("EXTERNAL GRID CAP LEVEL 4", 9_000, null, true,
            "THE EXTERNAL GRID ALLOWS CBL POWER UP TO LEVEL 4 INSTEAD OF LEVEL 3."),
    DEMAND_FORECAST("DEMAND FORECAST", 4_000, null, true,
            "DATUM ANNOUNCES THE NEXT GRID DEMAND ONE MINUTE BEFORE IT TAKES EFFECT."),
    PRIMARY_GRACE("PRIMARY GRID GRACE", 6_000, null, true,
            "THE PRIMARY GRID TOLERATES 35 SECONDS BELOW 200 MW INSTEAD OF 20."),
    NORMAL_TARGET("NORMAL TARGET ASSEMBLY", 6_000, null, true,
            "THE CYCLOTRON CAN MAKE NORMAL FUEL CELLS. NEEDS 1,000 MW OF OUTPUT ON THE PRIMARY GRID."),
    REACTIVE_TARGET("REACTIVE TARGET ASSEMBLY", 12_000, NORMAL_TARGET, true,
            "THE CYCLOTRON CAN MAKE REACTIVE FUEL CELLS. NEEDS 2,500 MW OF OUTPUT ON THE PRIMARY GRID."),
    AUTO_CONTROL("DATUM AUTO-CONTROL", 45_000, null, true,
            "DATUM CONTROLS THE LASERS, PUMPS, VENTS AND RAILS IN THE LOW POWER BAND ONLY."),
    FUSION_ARRAY("CYCLOTRON FUSION ARRAY", 20_000, REACTIVE_TARGET, true,
            "THE CYCLOTRON CAN BLEND THREE CELLS INTO BUFFERED, SPLIT, OVERDRIVE, CRITICAL AND REPROCESSED CELLS. A CRITICAL FAULT DESTROYS IT.");

    public enum Status {
        INSTALLED, AVAILABLE, LOCKED, NEED, UNAVAILABLE
    }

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
        return 1 << ordinal();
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
