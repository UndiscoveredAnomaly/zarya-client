package dev.mirny.zarya.common;

public enum RepairPart {
    AIR_FILTER("air_filter"),
    OIL_FILTER("oil_filter"),
    STARTER_MOTOR("starter_motor"),
    TURBOCHARGER("turbocharger"),
    CONTACT_MODULE("transformer_part"),
    FUSE("fuse");

    public final String item;

    RepairPart(String item) {
        this.item = item;
    }
}
