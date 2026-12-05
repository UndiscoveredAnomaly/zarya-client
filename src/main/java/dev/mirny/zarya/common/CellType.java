package dev.mirny.zarya.common;

public enum CellType {
    STABLE("Stable"), NORMAL("Normal"), REACTIVE("Reactive");

    public final String display;

    CellType(String display) {
        this.display = display;
    }
}
