package dev.mirny.zarya.access;

import static dev.mirny.zarya.access.IdJob.*;

import java.util.EnumSet;
import java.util.Set;

public final class SkeletonAccess {
    private SkeletonAccess() {
    }

    public static Set<AccessFlag> extra(IdJob job, Set<IdJob> staffed) {
        Set<AccessFlag> out = EnumSet.noneOf(AccessFlag.class);
        switch (job) {
            case ENGINEER -> {
                if (none(staffed, REACTOR_OPERATOR, CHIEF_ENGINEER)) out.add(AccessFlag.REACTOR_CONTROL);
            }
            case REACTOR_OPERATOR -> {
                if (none(staffed, ENGINEER, CHIEF_ENGINEER)) {
                    out.add(AccessFlag.SERVER_ROOM);
                    out.add(AccessFlag.TELECOM);
                    out.add(AccessFlag.ELECTRICAL);
                }
            }
            case TECHNICAL_ASSISTANT -> {
                if (none(staffed, ENGINEER, CHIEF_ENGINEER)) {
                    out.addAll(ENGINEER.defaultFlags());
                    out.addAll(extra(ENGINEER, staffed));
                }
            }
            case MEDICAL_DOCTOR -> {
                if (none(staffed, CHEMIST, CHIEF_MEDICAL_OFFICER)) out.add(AccessFlag.CHEMISTRY);
            }
            case MEDICAL_RESIDENT -> {
                if (none(staffed, MEDICAL_DOCTOR, CHIEF_MEDICAL_OFFICER)) out.add(AccessFlag.MAINTENANCE);
                if (none(staffed, CHEMIST, CHIEF_MEDICAL_OFFICER, MEDICAL_DOCTOR)) out.add(AccessFlag.CHEMISTRY);
            }
            case INTERN -> {
                if (none(staffed, SCIENTIST, RESEARCH_DIRECTOR)) out.add(AccessFlag.CYCLOTRON);
            }
            case SECURITY_CADET -> {
                if (none(staffed, SECURITY_OFFICER, HEAD_SECURITY)) out.add(AccessFlag.MAINTENANCE);
            }
            default -> {
            }
        }
        out.removeAll(job.defaultFlags());
        return out;
    }

    private static boolean none(Set<IdJob> staffed, IdJob... jobs) {
        for (IdJob job : jobs) if (staffed.contains(job)) return false;
        return true;
    }
}
