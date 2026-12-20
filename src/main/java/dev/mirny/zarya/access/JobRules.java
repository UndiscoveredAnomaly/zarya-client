package dev.mirny.zarya.access;

import static dev.mirny.zarya.access.IdJob.*;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class JobRules {
    public static final double HOUR = 3600.0;
    public static final int UNLIMITED = 1_000_000;

    public record Requirement(int totalHours, int departmentHours, Department department, int commandHours) {
        public static final Requirement OPEN = new Requirement(0, 0, Department.NONE, 0);
    }

    public record Check(boolean ok, String missing) {
        static final Check OK = new Check(true, "");
    }

    public static final List<IdJob> COMMAND_CHAIN = List.of(SITE_DIRECTOR, EXECUTIVE_OFFICER, RESEARCH_DIRECTOR, CHIEF_ENGINEER,
            CHIEF_MEDICAL_OFFICER, HEAD_SECURITY, HEAD_REACTOR_OPERATIONS, REQUISITIONS_LEAD);

    private static final Map<IdJob, Requirement> REQUIREMENTS = new EnumMap<>(IdJob.class);
    private static final Map<IdJob, Integer> SLOTS = new EnumMap<>(IdJob.class);
    private static volatile Map<IdJob, Integer> configured = Map.of();

    static {
        REQUIREMENTS.put(SECURITY_CADET, new Requirement(2, 0, Department.NONE, 0));
        REQUIREMENTS.put(ENGINEER, new Requirement(3, 2, Department.ENGINEERING, 0));
        REQUIREMENTS.put(SCIENTIST, new Requirement(3, 2, Department.RESEARCH, 0));
        REQUIREMENTS.put(MEDICAL_DOCTOR, new Requirement(3, 2, Department.MEDICAL, 0));
        REQUIREMENTS.put(SECURITY_OFFICER, new Requirement(4, 2, Department.SECURITY, 0));
        REQUIREMENTS.put(REACTOR_TECHNICIAN, new Requirement(5, 3, Department.ENGINEERING, 0));
        REQUIREMENTS.put(REACTOR_OPERATOR, new Requirement(12, 6, Department.REACTOR_OPERATIONS, 0));
        REQUIREMENTS.put(REQUISITIONS_LEAD, new Requirement(15, 6, Department.REQUISITIONS, 0));
        REQUIREMENTS.put(CHIEF_ENGINEER, new Requirement(25, 10, Department.ENGINEERING, 0));
        REQUIREMENTS.put(HEAD_REACTOR_OPERATIONS, new Requirement(25, 10, Department.REACTOR_OPERATIONS, 0));
        REQUIREMENTS.put(HEAD_SECURITY, new Requirement(25, 10, Department.SECURITY, 0));
        REQUIREMENTS.put(RESEARCH_DIRECTOR, new Requirement(25, 10, Department.RESEARCH, 0));
        REQUIREMENTS.put(CHIEF_MEDICAL_OFFICER, new Requirement(25, 10, Department.MEDICAL, 0));
        REQUIREMENTS.put(EXECUTIVE_OFFICER, new Requirement(20, 0, Department.NONE, 5));
        REQUIREMENTS.put(SITE_DIRECTOR, new Requirement(40, 0, Department.NONE, 15));

        SLOTS.put(SITE_DIRECTOR, 1);
        SLOTS.put(EXECUTIVE_OFFICER, 1);
        SLOTS.put(HEAD_REACTOR_OPERATIONS, 1);
        SLOTS.put(CHIEF_ENGINEER, 1);
        SLOTS.put(HEAD_SECURITY, 1);
        SLOTS.put(RESEARCH_DIRECTOR, 1);
        SLOTS.put(CHIEF_MEDICAL_OFFICER, 1);
        SLOTS.put(REQUISITIONS_LEAD, 1);
        SLOTS.put(REACTOR_OPERATOR, 2);
        SLOTS.put(REACTOR_TECHNICIAN, 2);
        SLOTS.put(ENGINEER, 5);
        SLOTS.put(TECHNICAL_ASSISTANT, 3);
        SLOTS.put(SCIENTIST, 4);
        SLOTS.put(INTERN, 2);
        SLOTS.put(MEDICAL_DOCTOR, 4);
        SLOTS.put(MEDICAL_RESIDENT, 2);
        SLOTS.put(SECURITY_OFFICER, 6);
        SLOTS.put(SECURITY_CADET, 2);
        SLOTS.put(REQUISITIONS_TECHNICIAN, 4);
        SLOTS.put(FACILITY_TECHNICIAN, UNLIMITED);
        SLOTS.put(JANITORIAL, 2);
        SLOTS.put(MESS_TECHNICIAN, 2);
    }

    private JobRules() {
    }

    public static Requirement requirement(IdJob job) {
        return REQUIREMENTS.getOrDefault(job, Requirement.OPEN);
    }

    public static int defaultSlots(IdJob job) {
        return SLOTS.getOrDefault(job, 1);
    }

    public static void configureSlots(Map<IdJob, Integer> slots) {
        configured = Map.copyOf(slots);
    }

    public static int slots(IdJob job) {
        return configured.getOrDefault(job, defaultSlots(job));
    }

    public static boolean unlimited(IdJob job) {
        return slots(job) >= UNLIMITED;
    }

    public static boolean isCommandRole(IdJob job) {
        return COMMAND_CHAIN.contains(job);
    }

    public static Check check(IdJob job, JobHours hours) {
        Requirement r = requirement(job);
        if (hours.total() < r.totalHours() * HOUR) return new Check(false, "needs " + hoursLeft(r.totalHours() * HOUR - hours.total()) + " total");
        if (r.departmentHours() > 0 && hours.department(r.department()) < r.departmentHours() * HOUR) {
            return new Check(false, "needs " + hoursLeft(r.departmentHours() * HOUR - hours.department(r.department())) + " in " + r.department().displayName());
        }
        if (r.commandHours() > 0 && hours.command() < r.commandHours() * HOUR) {
            return new Check(false, "needs " + hoursLeft(r.commandHours() * HOUR - hours.command()) + " in command");
        }
        return Check.OK;
    }

    public static int rank(IdJob job) {
        return COMMAND_CHAIN.indexOf(job);
    }

    public static IdJob highestPresent(Iterable<IdJob> present) {
        IdJob best = null;
        for (IdJob job : present) {
            int r = rank(job);
            if (r < 0) continue;
            if (best == null || r < rank(best)) best = job;
        }
        return best;
    }

    public static boolean directorPresent(Iterable<IdJob> present) {
        for (IdJob job : present) if (job == SITE_DIRECTOR) return true;
        return false;
    }

    public static IdJob actingDirector(Iterable<IdJob> present) {
        if (directorPresent(present)) return null;
        return highestPresent(present);
    }

    private static String hoursLeft(double seconds) {
        double h = seconds / HOUR;
        return h >= 1 ? String.format(java.util.Locale.ROOT, "%.1f h", h) : (int) Math.ceil(seconds / 60) + " min";
    }
}
