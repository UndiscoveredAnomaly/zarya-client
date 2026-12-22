package dev.mirny.zarya.block;

import java.util.Locale;
import net.minecraft.util.StringRepresentable;

public enum ButtonColour implements StringRepresentable {
    RED, YELLOW, GREY;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public ButtonColour next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
