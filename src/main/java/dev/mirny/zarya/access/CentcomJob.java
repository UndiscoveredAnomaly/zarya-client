package dev.mirny.zarya.access;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public enum CentcomJob {
    CENTRAL_COMMAND("Central Command"),
    DEATH_COMMANDO("Death Commando"),
    ERT_INTERN("Emergency Response Intern"),
    ERT_COMMANDER("Emergency Response Commander"),
    ERT_SECURITY("Security Response Officer"),
    ERT_ENGINEERING("Engineering Response Officer"),
    ERT_MEDICAL("Medical Response Officer"),
    ERT_CHAPLAIN("Religious Response Officer"),
    ERT_JANITOR("Janitorial Response Officer"),
    ERT_CLOWN("Entertainment Response Officer"),
    CENTCOM_COMMANDER("CentCom Commander"),
    CENTCOM_OFFICIAL("CentCom Official"),
    ADMIRAL("Admiral"),
    SPECIAL_OPS_OFFICER("Special Ops Officer"),
    CENTCOM_INTERN("CentCom Intern"),
    CENTCOM_MEDICAL_OFFICER("CentCom Medical Officer"),
    CENTCOM_RESEARCH_OFFICER("CentCom Research Officer");

    public static final Set<AccessFlag> CENTCOM_FLAGS = java.util.Collections.unmodifiableSet(EnumSet.allOf(AccessFlag.class));

    private final String displayName;

    CentcomJob(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public Set<AccessFlag> defaultFlags() {
        return EnumSet.copyOf(CENTCOM_FLAGS);
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Optional<CentcomJob> byKey(String key) {
        for (CentcomJob job : values()) if (job.key().equals(key)) return Optional.of(job);
        return Optional.empty();
    }
}
