package dev.mirny.zarya.common;

public enum AlarmSound {
    NONE(""), LOW("annun_low"), MODERATE("annun_moderate"), HIGH("annun_high"), CRITICAL("annun_critical"), ELECTRICAL("annun_electrical"),
    PUMP("annun_pump"), TRANSFORMER("annun_transformer"), MRSA_HI("annun_mrsa"), MASS_TRIP("annun_mass_trip"), REACTOR_TRIP("annun_reactor_trip");

    public final String id;

    AlarmSound(String id) {
        this.id = id;
    }
}
