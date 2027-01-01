package dev.mirny.zarya.common;

public enum TripCause {
    NONE("NONE", "NONE"),
    APRM_HIGH("APRM HI-HI", "APRM HI-HI"),
    APRM_FLOW("APRM FLOW", "APRM HI-HI, LOW GAS FLOW"),
    RETURN_GAS("RETURN GAS", "RETURN GAS TEMPERATURE HI-HI"),
    STRESS("MRSA STRESS", "MRSA STRESS HI-HI"),
    CORE_TEMP("CORE TEMP", "CORE TEMPERATURE HI-HI"),
    PERIOD("PERIOD", "REACTOR PERIOD LO-LO"),
    COLUMN("COLUMN", "COLUMN CONTACT"),
    MANUAL("MANUAL", "MANUAL");

    public final String label;
    public final String said;

    TripCause(String label, String said) {
        this.label = label;
        this.said = said;
    }
}
