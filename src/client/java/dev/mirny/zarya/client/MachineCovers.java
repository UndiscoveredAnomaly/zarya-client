package dev.mirny.zarya.client;

final class MachineCovers {
    static final String PANEL = "maintenance_panel";
    static final String ENGINE_DOOR = "door_engine";
    static final String CONTROLS_DOOR = "door_controls";

    private MachineCovers() {
    }

    static String over(String model, String part) {
        return switch (model) {
            case "comms_server" -> part.startsWith("wire_") || part.startsWith("disk_latch_") || part.equals("fuses")
                    || part.equals("hard_disk") ? PANEL : null;
            case "generator" -> engine(part) ? ENGINE_DOOR
                    : part.equals("start_button") || part.equals("stop_button") ? CONTROLS_DOOR : null;
            default -> null;
        };
    }

    private static boolean engine(String part) {
        return part.startsWith("air_filter") || part.startsWith("oil_filter") || part.startsWith("intake_")
                || part.startsWith("starter_") || part.startsWith("turbo") || part.equals("exhaust_clamp");
    }
}
