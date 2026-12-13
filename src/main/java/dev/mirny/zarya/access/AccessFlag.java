package dev.mirny.zarya.access;

import java.util.Locale;
import java.util.Optional;

public enum AccessFlag {
    MAINTENANCE("Maintenance"),
    SERVICE("Service"),
    ENGINEERING("Engineering"),
    REACTOR_CONTROL("Reactor Control"),
    REACTOR_HALL("Reactor Hall"),
    CYCLOTRON("Cyclotron"),
    RESEARCH("Research"),
    SERVER_ROOM("Server Room"),
    REQUISITIONS("Requisitions"),
    MEDICAL("Medical"),
    SECURITY("Security"),
    ARMOURY("Armoury"),
    SURFACE("Surface"),
    COMMAND("Command"),
    CODES("Codes"),
    PERSONNEL("Personnel"),
    REACTOR_HEAD("Reactor Ops Head"),
    ENGINEERING_HEAD("Chief Engineer"),
    SECURITY_HEAD("Security Head"),
    RESEARCH_HEAD("Research Director"),
    MEDICAL_HEAD("Chief Medical"),
    REQUISITIONS_HEAD("Requisitions Lead");

    private final String displayName;

    AccessFlag(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Optional<AccessFlag> byKey(String key) {
        for (AccessFlag flag : values()) if (flag.key().equals(key)) return Optional.of(flag);
        return Optional.empty();
    }
}
