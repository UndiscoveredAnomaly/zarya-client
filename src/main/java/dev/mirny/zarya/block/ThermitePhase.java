package dev.mirny.zarya.block;

import net.minecraft.util.StringRepresentable;

public enum ThermitePhase implements StringRepresentable {
    INTACT("intact"),
    LOADED("loaded"),
    BURNING("burning"),
    OPEN("open");

    private final String key;

    ThermitePhase(String key) {
        this.key = key;
    }

    @Override
    public String getSerializedName() {
        return key;
    }

    public boolean drawn() {
        return this == BURNING || this == OPEN;
    }
}
