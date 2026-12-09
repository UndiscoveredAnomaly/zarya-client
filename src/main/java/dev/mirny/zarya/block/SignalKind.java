package dev.mirny.zarya.block;

public enum SignalKind {
    MELTDOWN_1_UP("meltdown_1_up", "Meltdown Phase 1 and Later"),
    MELTDOWN_2_UP("meltdown_2_up", "Meltdown Phase 2 and Later"),
    MELTDOWN_3_UP("meltdown_3_up", "Meltdown Phase 3 and Later"),
    MELTDOWN_4_UP("meltdown_4_up", "Meltdown Phase 4 and Later"),
    MELTDOWN_1("meltdown_1", "Meltdown Phase 1 Only"),
    MELTDOWN_2("meltdown_2", "Meltdown Phase 2 Only"),
    MELTDOWN_3("meltdown_3", "Meltdown Phase 3 Only"),
    MELTDOWN_4("meltdown_4", "Meltdown Phase 4 Only"),

    PHASE_STARTUP("phase_startup", "Startup Phase"),
    PHASE_STALL("phase_stall", "Reaction Stall Phase"),
    PHASE_LOW_POWER("phase_low_power", "Low Power Phase"),
    PHASE_STABLE("phase_stable", "Stable Phase"),
    PHASE_HIGH_POWER("phase_high_power", "High Power Phase"),
    PHASE_OVERHEAT("phase_overheat", "Overheat Phase"),
    PHASE_CRITICAL("phase_critical", "Critical Phase"),

    POWER_ON("power_on", "Facility Power On"),
    POWER_OFF("power_off", "Facility Power Off"),
    REACTOR_ONLINE("reactor_online", "Reactor Online"),
    REACTOR_OFFLINE("reactor_offline", "Reactor Offline"),
    LOCKDOWN_ON("lockdown_on", "Lockdown On"),
    LOCKDOWN_OFF("lockdown_off", "Lockdown Off"),
    GENERATORS_ON("generators_on", "Emergency Generators On"),
    GENERATORS_OFF("generators_off", "Emergency Generators Off"),
    RCMS_LINKED("rcms_linked", "RCMS Linked"),
    RCMS_UNLINKED("rcms_unlinked", "RCMS Unlinked"),

    CODE_YELLOW("code_yellow", "Code Yellow"),
    EVACUATION_OPEN("evacuation_open", "Evacuation Open"),
    EVACUATION_INBOUND("evacuation_inbound", "Evacuation Inbound"),
    EVACUATION_BOARDING("evacuation_boarding", "Evacuation Boarding"),
    EVACUATION_T60("evacuation_t60", "Evacuation T-60 and Later"),
    EVACUATION_T30("evacuation_t30", "Evacuation T-30 and Later"),
    EVACUATION_T10("evacuation_t10", "Evacuation T-10 and Later"),
    EVACUATION_DOORS_CLOSING("evacuation_doors_closing", "Evacuation Doors Closing"),
    EVACUATION_DEPARTED("evacuation_departed", "Evacuation Departed"),
    EVACUATION_ESSENTIAL("evacuation_essential", "Evacuation Essential Personnel and Later"),
    PURGE_RUNNING("purge_running", "Reactor Purge Running"),

    ALERT_GREEN("alert_green", "Alert Code Green"),
    ALERT_BLUE("alert_blue", "Alert Code Blue"),
    ALERT_YELLOW("alert_yellow", "Alert Code Yellow"),
    ALERT_ORANGE("alert_orange", "Alert Code Orange"),
    ALERT_RED("alert_red", "Alert Code Red"),
    ALERT_BLACK("alert_black", "Alert Code Black"),
    ALERT_CYAN("alert_cyan", "Alert Code Cyan"),
    ALERT_GRAY("alert_gray", "Alert Code Gray"),
    ALERT_VIOLET("alert_violet", "Alert Code Violet"),
    ALERT_WHITE("alert_white", "Alert Code White"),
    ALERT_GOLD("alert_gold", "Alert Code Gold"),
    ALERT_YELLOW_UP("alert_yellow_up", "Alert Code Yellow and Worse"),
    ALERT_ORANGE_UP("alert_orange_up", "Alert Code Orange and Worse"),
    ALERT_RED_UP("alert_red_up", "Alert Code Red and Worse"),

    CYCLOTRON_WARNING("cyclotron_warning", "Cyclotron Warning"),
    CYCLOTRON_STARTING("cyclotron_starting", "Cyclotron Starting"),
    CYCLOTRON_ON("cyclotron_on", "Cyclotron On"),
    CYCLOTRON_OFF("cyclotron_off", "Cyclotron Off"),
    CYCLOTRON_FAULT("cyclotron_fault", "Cyclotron Fault"),
    CYCLOTRON_LOCKDOWN("cyclotron_lockdown", "Cyclotron Lockdown"),
    CYCLOTRON_COUNTDOWN("cyclotron_countdown", "Cyclotron Countdown"),
    CYCLOTRON_EXPLOSION("cyclotron_explosion", "Cyclotron Explosion"),
    CYCLOTRON_OFFLINE("cyclotron_offline", "Cyclotron Offline"),
    CYCLOTRON_POWER("cyclotron_power", "Cyclotron Sector Power"),

    OUTCOME_SHUTDOWN("outcome_shutdown", "Outcome Shutdown"),
    OUTCOME_PURGED("outcome_purged", "Outcome Purged"),
    OUTCOME_KABOOM("outcome_kaboom", "Outcome Kaboom");

    private final String id;
    private final String display;

    SignalKind(String id, String display) {
        this.id = id;
        this.display = display;
    }

    public String blockId() {
        return "signal_" + id;
    }

    public String display() {
        return "Signal: " + display;
    }

}
