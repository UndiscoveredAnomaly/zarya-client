package dev.mirny.zarya.block;

public enum ValveKind {
    AUX_VALVE_1("aux_valve_1", false, 0),
    AUX_VALVE_2("aux_valve_2", false, 1),
    AUX_VALVE_3("aux_valve_3", true, 2),
    PIPE_HORIZONTAL("pipe_horizontal", false, -1),
    PIPE_VERTICAL("pipe_vertical", true, -1);

    private final String id;
    private final boolean vertical;
    private final int valveIndex;

    ValveKind(String id, boolean vertical, int valveIndex) {
        this.id = id;
        this.vertical = vertical;
        this.valveIndex = valveIndex;
    }

    public String blockId() {
        return id;
    }

    public String model() {
        return id;
    }

    public boolean vertical() {
        return vertical;
    }

    public int valveIndex() {
        return valveIndex;
    }

    public boolean functional() {
        return valveIndex >= 0;
    }

    public int placedPart() {
        return vertical ? 0 : 1;
    }

    public float[] wheelPivot() {
        return vertical ? new float[]{8F, 24F, 1.5F} : new float[]{24F, 8F, 1.5F};
    }

    public float[] middle() {
        return vertical ? new float[]{8F, 24F, 8F} : new float[]{24F, 8F, 8F};
    }
}
