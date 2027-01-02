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
    RESEARCH_POWER_ON("research_power_on", "Research Power On"),
    RESEARCH_POWER_OFF("research_power_off", "Research Power Off"),
    MEDICAL_POWER_ON("medical_power_on", "Medical Power On"),
    MEDICAL_POWER_OFF("medical_power_off", "Medical Power Off"),
    RESIDENTIAL_POWER_ON("residential_power_on", "Residential Power On"),
    RESIDENTIAL_POWER_OFF("residential_power_off", "Residential Power Off"),
    LOGISTICS_POWER_ON("logistics_power_on", "Logistics Power On"),
    LOGISTICS_POWER_OFF("logistics_power_off", "Logistics Power Off"),
    ENGINEERING_POWER_ON("engineering_power_on", "Engineering Power On"),
    ENGINEERING_POWER_OFF("engineering_power_off", "Engineering Power Off"),
    SERVICE_POWER_ON("service_power_on", "Reactor Ops Power On"),
    SERVICE_POWER_OFF("service_power_off", "Reactor Ops Power Off"),
    ADMINISTRATION_POWER_ON("administration_power_on", "Administration Power On"),
    ADMINISTRATION_POWER_OFF("administration_power_off", "Administration Power Off"),
    REACTOR_ONLINE("reactor_online", "Reactor Online"),
    REACTOR_OFFLINE("reactor_offline", "Reactor Offline"),
    GENERATORS_ON("generators_on", "Emergency Generators On"),
    GENERATORS_OFF("generators_off", "Emergency Generators Off"),
    RCMS_LINKED("rcms_linked", "RCMS Linked"),
    RCMS_UNLINKED("rcms_unlinked", "RCMS Unlinked"),

    SECTION_LOCKDOWN_SURFACE("lockdown_surface", "Lockdown Surface"),
    SECTION_UNLOCKED_SURFACE("lockdown_surface_off", "Lockdown Surface Off"),
    SECTION_LOCKDOWN_SUPPLY("lockdown_supply", "Lockdown Supply"),
    SECTION_UNLOCKED_SUPPLY("lockdown_supply_off", "Lockdown Supply Off"),
    SECTION_LOCKDOWN_RESIDENTIAL("lockdown_residential", "Lockdown Residential"),
    SECTION_UNLOCKED_RESIDENTIAL("lockdown_residential_off", "Lockdown Residential Off"),
    SECTION_LOCKDOWN_ADMINISTRATION("lockdown_administration", "Lockdown Administration"),
    SECTION_UNLOCKED_ADMINISTRATION("lockdown_administration_off", "Lockdown Administration Off"),
    SECTION_LOCKDOWN_RND("lockdown_rnd", "Lockdown R&D"),
    SECTION_UNLOCKED_RND("lockdown_rnd_off", "Lockdown R&D Off"),
    SECTION_LOCKDOWN_ENGINEERING("lockdown_engineering", "Lockdown Engineering"),
    SECTION_UNLOCKED_ENGINEERING("lockdown_engineering_off", "Lockdown Engineering Off"),
    SECTION_LOCKDOWN_REACTOR_CONTROL("lockdown_reactor_control", "Lockdown Reactor Control Center"),
    SECTION_UNLOCKED_REACTOR_CONTROL("lockdown_reactor_control_off", "Lockdown Reactor Control Center Off"),

    CODE_YELLOW("code_yellow", "MRSA Stress Critical"),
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
    ALERT_AMBER("alert_amber", "Alert Code Amber"),
    ALERT_RED("alert_red", "Alert Code Red"),
    ALERT_DELTA("alert_delta", "Alert Code Delta"),
    ALERT_GAMMA("alert_gamma", "Alert Code Gamma"),
    ALERT_EPSILON("alert_epsilon", "Alert Code Epsilon"),
    ALERT_OMEGA("alert_omega", "Alert Code Omega"),
    ALERT_ALPHA("alert_alpha", "Alert Code Alpha"),

    NUKE_ARMED("nuke_armed", "Nuke Armed"),
    NUKE_LOCKED("nuke_locked", "Nuke Disarm Locked"),
    NUKE_ZERO("nuke_zero", "Nuke Countdown Zero"),
    NUKE_INTRUSION("nuke_intrusion", "Nuke Intrusion"),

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

    REQUISITION_LIFT_AWAY("requisition_lift_away", "Requisition Lift Away"),
    REQUISITION_LIFT_ARRIVING("requisition_lift_arriving", "Requisition Lift Arriving"),
    REQUISITION_LIFT_DOCKED("requisition_lift_docked", "Requisition Lift Docked"),
    REQUISITION_LIFT_SENDING("requisition_lift_sending", "Requisition Lift Sending"),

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
