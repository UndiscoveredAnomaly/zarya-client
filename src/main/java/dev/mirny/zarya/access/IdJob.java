package dev.mirny.zarya.access;

import static dev.mirny.zarya.access.AccessFlag.*;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public enum IdJob {
    SITE_DIRECTOR("Site Director", Department.COMMAND, EnumSet.complementOf(EnumSet.of(CENTRAL_COMMAND))),
    EXECUTIVE_OFFICER("Executive Officer", Department.SERVICE, EnumSet.of(MAINTENANCE, SERVICE, SECURITY, SURFACE, COMMAND, ADMIN, XO, VAULT, COMMUNICATIONS)),
    HEAD_REACTOR_OPERATIONS("Head of Reactor Operations", Department.REACTOR_OPERATIONS,
            EnumSet.of(MAINTENANCE, ENGINEERING, REACTOR_CONTROL, REACTOR_CHAMBER, CYCLOTRON, SERVER_ROOM, COMMAND, ADMIN, REACTOR_HEAD, COMMUNICATIONS, COOLANT_HALL)),
    CHIEF_ENGINEER("Chief Engineer", Department.ENGINEERING,
            EnumSet.of(MAINTENANCE, SERVICE, ENGINEERING, REACTOR_CHAMBER, SERVER_ROOM, SURFACE, COMMAND, ADMIN, TELECOM, ENGINEERING_HEAD, COMMUNICATIONS, ELECTRICAL, COOLANT_HALL)),
    HEAD_SECURITY("Head of Security", Department.SECURITY,
            EnumSet.of(MAINTENANCE, SERVICE, ENGINEERING, RESEARCH, REQUISITIONS, MEDICAL, SECURITY, ARMOURY, SURFACE, COMMAND, ADMIN, SECURITY_HEAD, COMMUNICATIONS)),
    RESEARCH_DIRECTOR("Research Director", Department.RESEARCH,
            EnumSet.of(MAINTENANCE, RESEARCH, CYCLOTRON, SERVER_ROOM, COMMAND, ADMIN, RESEARCH_HEAD, COMMUNICATIONS)),
    CHIEF_MEDICAL_OFFICER("Chief Medical Officer", Department.MEDICAL, EnumSet.of(MAINTENANCE, MEDICAL, COMMAND, ADMIN, MEDICAL_HEAD, COMMUNICATIONS)),
    REQUISITIONS_LEAD("Requisitions Lead", Department.REQUISITIONS, EnumSet.of(MAINTENANCE, REQUISITIONS, COMMAND, ADMIN, REQUISITIONS_HEAD, COMMUNICATIONS, SUPPLY_CONSOLE)),
    REACTOR_OPERATOR("Reactor Operator", Department.REACTOR_OPERATIONS, EnumSet.of(MAINTENANCE, REACTOR_CONTROL, REACTOR_CHAMBER)),
    REACTOR_TECHNICIAN("Reactor Technician", Department.REACTOR_OPERATIONS, EnumSet.of(REACTOR_CONTROL, REACTOR_CHAMBER)),
    ENGINEER("Engineer", Department.ENGINEERING, EnumSet.of(MAINTENANCE, ENGINEERING, REACTOR_CHAMBER, SERVER_ROOM, TELECOM, ELECTRICAL, COOLANT_HALL)),
    TECHNICAL_ASSISTANT("Technical Assistant", Department.ENGINEERING, EnumSet.of(MAINTENANCE, ENGINEERING, ELECTRICAL, COOLANT_HALL)),
    SCIENTIST("Scientist", Department.RESEARCH, EnumSet.of(RESEARCH, CYCLOTRON)),
    INTERN("Intern", Department.RESEARCH, EnumSet.of(RESEARCH)),
    SECURITY_OFFICER("Security Officer", Department.SECURITY, EnumSet.of(MAINTENANCE, SECURITY)),
    SECURITY_CADET("Security Cadet", Department.SECURITY, EnumSet.of(SECURITY)),
    MEDICAL_DOCTOR("Medical Doctor", Department.MEDICAL, EnumSet.of(MAINTENANCE, MEDICAL)),
    MEDICAL_RESIDENT("Medical Resident", Department.MEDICAL, EnumSet.of(MEDICAL)),
    REQUISITIONS_TECHNICIAN("Requisitions Technician", Department.REQUISITIONS, EnumSet.of(MAINTENANCE, REQUISITIONS, SUPPLY_CONSOLE)),
    FACILITY_TECHNICIAN("Facility Technician", Department.SERVICE, EnumSet.of(MAINTENANCE, SERVICE)),
    MESS_TECHNICIAN("Mess Technician", Department.SERVICE, EnumSet.of(SERVICE)),
    JANITORIAL("Janitorial", Department.SERVICE, EnumSet.of(MAINTENANCE, SERVICE));

    private final String displayName;
    private final Department department;
    private final Set<AccessFlag> defaultFlags;

    IdJob(String displayName, Department department, Set<AccessFlag> defaultFlags) {
        this.displayName = displayName;
        this.department = department;
        this.defaultFlags = defaultFlags;
    }

    public IdTier tier() {
        if (this == SITE_DIRECTOR) return IdTier.GOLD;
        return defaultFlags.contains(COMMAND) ? IdTier.SILVER : IdTier.NORMAL;
    }

    public String displayName() {
        return displayName;
    }

    public Department department() {
        return department;
    }

    public Set<AccessFlag> defaultFlags() {
        return EnumSet.copyOf(defaultFlags);
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Optional<IdJob> byKey(String key) {
        for (IdJob job : values()) if (job.key().equals(key)) return Optional.of(job);
        return Optional.empty();
    }
}
