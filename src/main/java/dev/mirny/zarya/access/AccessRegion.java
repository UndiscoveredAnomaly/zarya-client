package dev.mirny.zarya.access;

import java.util.List;

public enum AccessRegion {
    COMMAND("Command", List.of(AccessFlag.COMMAND, AccessFlag.ADMIN, AccessFlag.XO, AccessFlag.DIRECTOR, AccessFlag.VAULT, AccessFlag.COMMUNICATIONS)),
    REACTOR("Reactor", List.of(AccessFlag.REACTOR_CONTROL, AccessFlag.REACTOR_CHAMBER, AccessFlag.REACTOR_HEAD)),
    ENGINEERING("Engineering", List.of(AccessFlag.ENGINEERING, AccessFlag.TELECOM, AccessFlag.ENGINEERING_HEAD, AccessFlag.ELECTRICAL, AccessFlag.COOLANT_HALL)),
    RESEARCH("Research", List.of(AccessFlag.RESEARCH, AccessFlag.CYCLOTRON, AccessFlag.SERVER_ROOM, AccessFlag.RESEARCH_HEAD)),
    SECURITY("Security", List.of(AccessFlag.SECURITY, AccessFlag.ARMOURY, AccessFlag.SECURITY_HEAD)),
    MEDICAL("Medical", List.of(AccessFlag.MEDICAL, AccessFlag.MEDICAL_HEAD)),
    REQUISITIONS("Requisitions", List.of(AccessFlag.REQUISITIONS, AccessFlag.REQUISITIONS_HEAD, AccessFlag.SUPPLY_CONSOLE)),
    SERVICE("Service", List.of(AccessFlag.SERVICE, AccessFlag.MAINTENANCE, AccessFlag.SURFACE));

    private final String label;
    private final List<AccessFlag> flags;

    AccessRegion(String label, List<AccessFlag> flags) {
        this.label = label;
        this.flags = flags;
    }

    public String label() {
        return label;
    }

    public List<AccessFlag> flags() {
        return flags;
    }
}
