package dev.mirny.zarya.common;

import java.util.List;

public enum HypoKind {
    MARK_ONE("hypospray", false, 1.5, 2, List.of(1.0, 3.0, 5.0, 10.0, 15.0)),
    MARK_TWO("hypospray_cmo", true, 0.5, 1, List.of(0.1, 1.0, 3.0, 5.0, 10.0, 15.0, 20.0, 30.0));

    public final String id;
    public final boolean large;
    public final double otherSeconds;
    public final double selfSeconds;
    public final List<Double> doses;

    HypoKind(String id, boolean large, double otherSeconds, double selfSeconds, List<Double> doses) {
        this.id = id;
        this.large = large;
        this.otherSeconds = otherSeconds;
        this.selfSeconds = selfSeconds;
        this.doses = doses;
    }

    public boolean takes(ChemVessel vessel) {
        return vessel == ChemVessel.VIAL || large && vessel == ChemVessel.VIAL_LARGE;
    }

    public int usual() {
        return doses.indexOf(1.0);
    }
}
