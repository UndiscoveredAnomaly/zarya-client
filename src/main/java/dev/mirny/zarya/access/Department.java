package dev.mirny.zarya.access;

import java.util.Locale;
import java.util.Optional;
import net.minecraft.util.StringRepresentable;

public enum Department implements StringRepresentable {
    NONE("None", 0x64666C),
    COMMAND("Command", 0x1B67A5),
    ENGINEERING("Engineering", 0xFFA62B),
    SECURITY("Security", 0xCB0000),
    RESEARCH("Research", 0xC96DBF),
    MEDICAL("Medical", 0x5B97BC),
    REQUISITIONS("Requisitions", 0xB18644),
    SERVICE("Service", 0x58C800);

    private final String displayName;
    private final int rgb;

    Department(String displayName, int rgb) {
        this.displayName = displayName;
        this.rgb = rgb;
    }

    public String displayName() {
        return displayName;
    }

    public int rgb() {
        return rgb;
    }

    public Department next() {
        Department[] all = values();
        return all[(ordinal() + 1) % all.length];
    }

    public static Optional<Department> bySavedName(String name) {
        String key = name.toUpperCase(Locale.ROOT);
        if (key.equals("REACTOR_OPERATIONS")) return Optional.of(ENGINEERING);
        for (Department department : values()) if (department.name().equals(key)) return Optional.of(department);
        return Optional.empty();
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
