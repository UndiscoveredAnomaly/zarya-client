package dev.mirny.zarya.access;

import java.util.Locale;
import java.util.Optional;

public enum AccessFlag {
    MAINTENANCE("Maintenance"),
    SERVICE("Service"),
    ENGINEERING("Engineering"),
    REACTOR_CONTROL("Reactor Control"),
    REACTOR_CHAMBER("Reactor Chamber"),
    CYCLOTRON("Cyclotron"),
    RESEARCH("Research"),
    SERVER_ROOM("Server Room"),
    REQUISITIONS("Requisitions"),
    MEDICAL("Medical"),
    SECURITY("Security"),
    ARMOURY("Armoury"),
    SURFACE("Surface"),
    COMMAND("Command"),
    ADMIN("Admin"),
    XO("XO"),
    DIRECTOR("Site Director"),
    VAULT("Vault"),
    TELECOM("Telecom"),
    ENGINEERING_HEAD("Chief Engineer"),
    SECURITY_HEAD("Security Head"),
    RESEARCH_HEAD("Research Director"),
    MEDICAL_HEAD("Chief Medical"),
    REQUISITIONS_HEAD("Requisitions Lead"),
    COMMUNICATIONS("Communications"),
    SUPPLY_CONSOLE("Supply Console"),
    CENTRAL_COMMAND("Central Command"),
    ELECTRICAL("Electrical"),
    COOLANT_HALL("Coolant Hall"),
    CHEMISTRY("Chemistry");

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
        if (key.equals("personnel")) return Optional.of(XO);
        if (key.equals("reactor_hall")) return Optional.of(REACTOR_CHAMBER);
        if (key.equals("codes")) return Optional.of(ADMIN);
        if (key.equals("reactor_head")) return Optional.of(ENGINEERING_HEAD);
        for (AccessFlag flag : values()) if (flag.key().equals(key)) return Optional.of(flag);
        return Optional.empty();
    }
}
