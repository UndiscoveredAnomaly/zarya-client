package dev.mirny.zarya.block;

public enum MiniMonitorContent {
    REACTOR("Reactor Statistics", false),
    COOLANT("Coolant Reservoir", false),
    MAINFRAME_STATUS("Mainframe Status", true),
    MAINFRAME_SAFETY("Mainframe Safety and Network", true),
    QPU_STATUS("QPU Monitoring", true),
    FACILITY("Facility Status", false),
    EVACUATION("Evacuation Route", false),
    NOTICE("Notice Board", false),
    EXTERNAL("External Conditions", false),
    NO_SIGNAL("No Signal", false),
    CHAMBER("Reactor Chamber", false),
    DATUM_TERMINAL("DATUM Terminal", false),
    CYCLOTRON("Cyclotron", false),
    SYNTH_FIELD("Synthesizer Field", false),
    SYNTH_LATTICE("Synthesizer Lattice", false),
    CREW("Crew Monitor", false);

    private final String title;
    private final boolean mainframe;

    MiniMonitorContent(String title, boolean mainframe) {
        this.title = title;
        this.mainframe = mainframe;
    }

    public String title() {
        return title;
    }

    public boolean mainframe() {
        return mainframe;
    }

    public boolean dressing() {
        return this == FACILITY || this == EVACUATION || this == NOTICE || this == EXTERNAL || this == NO_SIGNAL
                || this == CHAMBER;
    }

    public boolean terminal() {
        return this == DATUM_TERMINAL;
    }

    public boolean cyclotron() {
        return this == CYCLOTRON;
    }

    public boolean synth() {
        return this == SYNTH_FIELD || this == SYNTH_LATTICE;
    }

    public boolean ownScreen() {
        return terminal() || cyclotron() || synth() || this == CREW;
    }
}
