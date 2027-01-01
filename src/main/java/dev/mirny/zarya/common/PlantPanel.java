package dev.mirny.zarya.common;

public enum PlantPanel {
    CENTRAL("central"), STARTUP("startup"), REACTOR("reactor"), CHAMBER("chamber"), COMPRESSORS("compressors"), MAIN_PUMPS("main_pumps"),
    SURFACE_PUMPS("surface_pumps"), EMERGENCY("emergency"), ELECTRICAL("electrical"), RAILS("rails"), SYNC("sync");

    public final String id;

    PlantPanel(String id) {
        this.id = id;
    }

    public boolean mastered() {
        return this != ELECTRICAL && this != RAILS && this != SYNC;
    }

    public static PlantPanel byId(String id) {
        for (PlantPanel p : values()) if (p.id.equals(id)) return p;
        return null;
    }
}
