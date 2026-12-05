package dev.mirny.zarya.block;

import net.minecraft.util.StringRepresentable;

public enum ConsolePos implements StringRepresentable {
    SINGLE("single"),
    LEFT("left"),
    MIDDLE("middle"),
    RIGHT("right");

    private final String name;

    ConsolePos(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public static ConsolePos of(int col, int width) {
        if (width == 1) return SINGLE;
        if (col == 0) return LEFT;
        return col == width - 1 ? RIGHT : MIDDLE;
    }
}
