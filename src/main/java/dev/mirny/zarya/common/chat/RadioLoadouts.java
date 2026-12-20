package dev.mirny.zarya.common.chat;

import java.util.ArrayList;
import java.util.List;

public final class RadioLoadouts {
    public record Loadout(HeadsetKind kind, List<RadioKeyType> keys) {
        public boolean twoWay() {
            return kind.twoWay();
        }
    }

    private RadioLoadouts() {
    }

    public static Loadout forJobKey(String jobKey) {
        return switch (jobKey) {
            case "site_director" -> new Loadout(HeadsetKind.COMMAND_ALT, List.of(RadioKeyType.CAPTAIN));
            case "executive_officer" -> new Loadout(HeadsetKind.COMMAND, List.of(RadioKeyType.EXECUTIVE_OFFICER));
            case "head_reactor_operations" -> new Loadout(HeadsetKind.COMMAND, List.of(RadioKeyType.HEAD_REACTOR_OPS));
            case "chief_engineer" -> new Loadout(HeadsetKind.COMMAND, List.of(RadioKeyType.CHIEF_ENGINEER));
            case "head_security" -> new Loadout(HeadsetKind.COMMAND_ALT, List.of(RadioKeyType.HEAD_SECURITY));
            case "research_director" -> new Loadout(HeadsetKind.COMMAND, List.of(RadioKeyType.RESEARCH_DIRECTOR));
            case "chief_medical_officer" -> new Loadout(HeadsetKind.COMMAND, List.of(RadioKeyType.CHIEF_MEDICAL));
            case "requisitions_lead" -> new Loadout(HeadsetKind.COMMAND, List.of(RadioKeyType.REQUISITIONS_LEAD));
            case "reactor_technician", "reactor_operator" -> new Loadout(HeadsetKind.REACTOR_OPS, List.of(RadioKeyType.REACTOR_OPS));
            case "engineer", "technical_assistant" -> new Loadout(HeadsetKind.ENGINEERING, List.of(RadioKeyType.ENGINEERING));
            case "scientist", "intern" -> new Loadout(HeadsetKind.RESEARCH, List.of(RadioKeyType.SCIENCE));
            case "security_officer", "security_cadet" -> new Loadout(HeadsetKind.SECURITY, List.of(RadioKeyType.SECURITY));
            case "medical_doctor", "medical_resident" -> new Loadout(HeadsetKind.MEDICAL, List.of(RadioKeyType.MEDICAL));
            case "requisitions_technician" -> new Loadout(HeadsetKind.REQUISITIONS, List.of(RadioKeyType.REQUISITIONS));
            case "facility_technician", "mess_technician", "janitorial" -> new Loadout(HeadsetKind.SERVICE, List.of(RadioKeyType.SERVICE));
            default -> null;
        };
    }

    public static List<Loadout> presets() {
        List<Loadout> out = new ArrayList<>();
        for (String job : List.of("site_director", "executive_officer", "head_reactor_operations", "chief_engineer", "head_security",
                "research_director", "chief_medical_officer", "requisitions_lead", "reactor_operator", "engineer", "scientist",
                "security_officer", "medical_doctor", "requisitions_technician", "facility_technician")) {
            out.add(forJobKey(job));
        }
        out.add(new Loadout(HeadsetKind.CENTRAL_COMMAND, List.of(RadioKeyType.CENTRAL_COMMAND)));
        out.add(new Loadout(HeadsetKind.CENTRAL_COMMAND_ALT, List.of(RadioKeyType.CENTRAL_COMMAND)));
        out.add(new Loadout(HeadsetKind.CENTRAL_COMMAND_ALT, List.of(RadioKeyType.CENTRAL_COMMAND, RadioKeyType.CAPTAIN)));
        out.add(new Loadout(HeadsetKind.CENTRAL_COMMAND_ALT, List.of(RadioKeyType.CENTRAL_COMMAND, RadioKeyType.SECURITY)));
        out.add(new Loadout(HeadsetKind.CENTRAL_COMMAND_ALT, List.of(RadioKeyType.CENTRAL_COMMAND, RadioKeyType.MEDICAL)));
        out.add(new Loadout(HeadsetKind.CENTRAL_COMMAND_ALT, List.of(RadioKeyType.CENTRAL_COMMAND, RadioKeyType.ENGINEERING)));
        return out;
    }
}
