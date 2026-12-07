package dev.mirny.zarya.common;

public record Cell(CellType type, double fuel) {
    public boolean fresh() {
        return fuel >= 99.999;
    }

    public boolean spent() {
        return fuel <= 0.0001;
    }
}
