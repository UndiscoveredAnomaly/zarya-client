package dev.mirny.zarya.common;

public enum ModelKind {
    NONE(0),
    FIGURA(1),
    CPM(2);

    private final byte id;

    ModelKind(int id) {
        this.id = (byte) id;
    }

    public byte id() {
        return id;
    }

    public static ModelKind fromId(byte id) {
        for (ModelKind kind : values()) {
            if (kind.id == id) return kind;
        }
        return NONE;
    }
}
