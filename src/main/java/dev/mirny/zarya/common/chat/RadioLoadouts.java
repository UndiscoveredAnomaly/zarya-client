package dev.mirny.zarya.common.chat;

import java.util.List;

public final class RadioLoadouts {
    public record Loadout(boolean twoWay, List<RadioKeyType> keys) {
    }

    private RadioLoadouts() {
    }

    public static Loadout forJobKey(String jobKey) {
        return switch (jobKey) {
            case "site_director" -> new Loadout(true, List.of(RadioKeyType.CAPTAIN));
            case "executive_officer" -> one(RadioKeyType.EXECUTIVE_OFFICER);
            case "head_reactor_operations" -> one(RadioKeyType.HEAD_REACTOR_OPS);
            case "chief_engineer" -> one(RadioKeyType.CHIEF_ENGINEER);
            case "head_security" -> one(RadioKeyType.HEAD_SECURITY);
            case "research_director" -> one(RadioKeyType.RESEARCH_DIRECTOR);
            case "chief_medical_officer" -> one(RadioKeyType.CHIEF_MEDICAL);
            case "requisitions_lead" -> one(RadioKeyType.REQUISITIONS_LEAD);
            case "reactor_technician", "reactor_operator" -> one(RadioKeyType.REACTOR_OPS);
            case "engineer", "technical_assistant" -> one(RadioKeyType.ENGINEERING);
            case "scientist", "intern" -> one(RadioKeyType.SCIENCE);
            case "security_officer", "security_cadet" -> one(RadioKeyType.SECURITY);
            case "medical_doctor", "medical_resident" -> one(RadioKeyType.MEDICAL);
            case "requisitions_technician" -> one(RadioKeyType.REQUISITIONS);
            case "facility_technician", "mess_technician", "janitorial" -> one(RadioKeyType.SERVICE);
            default -> null;
        };
    }

    private static Loadout one(RadioKeyType key) {
        return new Loadout(false, List.of(key));
    }
}
