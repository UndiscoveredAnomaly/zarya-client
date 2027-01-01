package dev.mirny.zarya.block;

public enum MiniMonitorVariant {
    PANEL("reactor_stats_panel", MiniMonitorSize.W3H2, false, false),
    PANEL_OFFSET("reactor_stats_panel_offset", MiniMonitorSize.W3H2, false, true),
    TILTED("reactor_stats_tilted", MiniMonitorSize.W3H2, true, false),
    COOLANT_PANEL("coolant_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.COOLANT),
    COOLANT_PANEL_OFFSET("coolant_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.COOLANT),
    COOLANT_TILTED("coolant_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.COOLANT),
    W3H1_PANEL("reactor_stats_3x1_panel", MiniMonitorSize.W3H1, false, false),
    W3H1_PANEL_OFFSET("reactor_stats_3x1_panel_offset", MiniMonitorSize.W3H1, false, true),
    W3H1_TILTED("reactor_stats_3x1_tilted", MiniMonitorSize.W3H1, true, false),
    W1H2_PANEL("reactor_stats_1x2_panel", MiniMonitorSize.W1H2, false, false),
    W1H2_PANEL_OFFSET("reactor_stats_1x2_panel_offset", MiniMonitorSize.W1H2, false, true),
    W1H2_TILTED("reactor_stats_1x2_tilted", MiniMonitorSize.W1H2, true, false),
    W2H1_PANEL("reactor_stats_2x1_panel", MiniMonitorSize.W2H1, false, false),
    W2H1_PANEL_OFFSET("reactor_stats_2x1_panel_offset", MiniMonitorSize.W2H1, false, true),
    W2H1_TILTED("reactor_stats_2x1_tilted", MiniMonitorSize.W2H1, true, false),
    MAINFRAME_STATUS_PANEL("mainframe_status_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.MAINFRAME_STATUS),
    MAINFRAME_STATUS_PANEL_OFFSET("mainframe_status_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.MAINFRAME_STATUS),
    MAINFRAME_STATUS_TILTED("mainframe_status_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.MAINFRAME_STATUS),
    MAINFRAME_SAFETY_PANEL("mainframe_safety_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.MAINFRAME_SAFETY),
    MAINFRAME_SAFETY_PANEL_OFFSET("mainframe_safety_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.MAINFRAME_SAFETY),
    MAINFRAME_SAFETY_TILTED("mainframe_safety_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.MAINFRAME_SAFETY),
    QPU_STATUS_PANEL("qpu_status_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.QPU_STATUS),
    QPU_STATUS_PANEL_OFFSET("qpu_status_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.QPU_STATUS),
    QPU_STATUS_TILTED("qpu_status_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.QPU_STATUS),
    FACILITY_PANEL("facility_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.FACILITY),
    FACILITY_PANEL_OFFSET("facility_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.FACILITY),
    FACILITY_TILTED("facility_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.FACILITY),
    FACILITY_W3H1_PANEL("facility_3x1_panel", MiniMonitorSize.W3H1, false, false, MiniMonitorContent.FACILITY),
    FACILITY_W3H1_PANEL_OFFSET("facility_3x1_panel_offset", MiniMonitorSize.W3H1, false, true, MiniMonitorContent.FACILITY),
    FACILITY_W3H1_TILTED("facility_3x1_tilted", MiniMonitorSize.W3H1, true, false, MiniMonitorContent.FACILITY),
    FACILITY_W1H2_PANEL("facility_1x2_panel", MiniMonitorSize.W1H2, false, false, MiniMonitorContent.FACILITY),
    FACILITY_W1H2_PANEL_OFFSET("facility_1x2_panel_offset", MiniMonitorSize.W1H2, false, true, MiniMonitorContent.FACILITY),
    FACILITY_W1H2_TILTED("facility_1x2_tilted", MiniMonitorSize.W1H2, true, false, MiniMonitorContent.FACILITY),
    FACILITY_W2H1_PANEL("facility_2x1_panel", MiniMonitorSize.W2H1, false, false, MiniMonitorContent.FACILITY),
    FACILITY_W2H1_PANEL_OFFSET("facility_2x1_panel_offset", MiniMonitorSize.W2H1, false, true, MiniMonitorContent.FACILITY),
    FACILITY_W2H1_TILTED("facility_2x1_tilted", MiniMonitorSize.W2H1, true, false, MiniMonitorContent.FACILITY),
    EVACUATION_PANEL("evacuation_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.EVACUATION),
    EVACUATION_PANEL_OFFSET("evacuation_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.EVACUATION),
    EVACUATION_TILTED("evacuation_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.EVACUATION),
    EVACUATION_W3H1_PANEL("evacuation_3x1_panel", MiniMonitorSize.W3H1, false, false, MiniMonitorContent.EVACUATION),
    EVACUATION_W3H1_PANEL_OFFSET("evacuation_3x1_panel_offset", MiniMonitorSize.W3H1, false, true, MiniMonitorContent.EVACUATION),
    EVACUATION_W3H1_TILTED("evacuation_3x1_tilted", MiniMonitorSize.W3H1, true, false, MiniMonitorContent.EVACUATION),
    EVACUATION_W1H2_PANEL("evacuation_1x2_panel", MiniMonitorSize.W1H2, false, false, MiniMonitorContent.EVACUATION),
    EVACUATION_W1H2_PANEL_OFFSET("evacuation_1x2_panel_offset", MiniMonitorSize.W1H2, false, true, MiniMonitorContent.EVACUATION),
    EVACUATION_W1H2_TILTED("evacuation_1x2_tilted", MiniMonitorSize.W1H2, true, false, MiniMonitorContent.EVACUATION),
    EVACUATION_W2H1_PANEL("evacuation_2x1_panel", MiniMonitorSize.W2H1, false, false, MiniMonitorContent.EVACUATION),
    EVACUATION_W2H1_PANEL_OFFSET("evacuation_2x1_panel_offset", MiniMonitorSize.W2H1, false, true, MiniMonitorContent.EVACUATION),
    EVACUATION_W2H1_TILTED("evacuation_2x1_tilted", MiniMonitorSize.W2H1, true, false, MiniMonitorContent.EVACUATION),
    NOTICE_PANEL("notice_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.NOTICE),
    NOTICE_PANEL_OFFSET("notice_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.NOTICE),
    NOTICE_TILTED("notice_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.NOTICE),
    NOTICE_W3H1_PANEL("notice_3x1_panel", MiniMonitorSize.W3H1, false, false, MiniMonitorContent.NOTICE),
    NOTICE_W3H1_PANEL_OFFSET("notice_3x1_panel_offset", MiniMonitorSize.W3H1, false, true, MiniMonitorContent.NOTICE),
    NOTICE_W3H1_TILTED("notice_3x1_tilted", MiniMonitorSize.W3H1, true, false, MiniMonitorContent.NOTICE),
    NOTICE_W1H2_PANEL("notice_1x2_panel", MiniMonitorSize.W1H2, false, false, MiniMonitorContent.NOTICE),
    NOTICE_W1H2_PANEL_OFFSET("notice_1x2_panel_offset", MiniMonitorSize.W1H2, false, true, MiniMonitorContent.NOTICE),
    NOTICE_W1H2_TILTED("notice_1x2_tilted", MiniMonitorSize.W1H2, true, false, MiniMonitorContent.NOTICE),
    NOTICE_W2H1_PANEL("notice_2x1_panel", MiniMonitorSize.W2H1, false, false, MiniMonitorContent.NOTICE),
    NOTICE_W2H1_PANEL_OFFSET("notice_2x1_panel_offset", MiniMonitorSize.W2H1, false, true, MiniMonitorContent.NOTICE),
    NOTICE_W2H1_TILTED("notice_2x1_tilted", MiniMonitorSize.W2H1, true, false, MiniMonitorContent.NOTICE),
    EXTERNAL_PANEL("external_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.EXTERNAL),
    EXTERNAL_PANEL_OFFSET("external_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.EXTERNAL),
    EXTERNAL_TILTED("external_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.EXTERNAL),
    EXTERNAL_W3H1_PANEL("external_3x1_panel", MiniMonitorSize.W3H1, false, false, MiniMonitorContent.EXTERNAL),
    EXTERNAL_W3H1_PANEL_OFFSET("external_3x1_panel_offset", MiniMonitorSize.W3H1, false, true, MiniMonitorContent.EXTERNAL),
    EXTERNAL_W3H1_TILTED("external_3x1_tilted", MiniMonitorSize.W3H1, true, false, MiniMonitorContent.EXTERNAL),
    EXTERNAL_W1H2_PANEL("external_1x2_panel", MiniMonitorSize.W1H2, false, false, MiniMonitorContent.EXTERNAL),
    EXTERNAL_W1H2_PANEL_OFFSET("external_1x2_panel_offset", MiniMonitorSize.W1H2, false, true, MiniMonitorContent.EXTERNAL),
    EXTERNAL_W1H2_TILTED("external_1x2_tilted", MiniMonitorSize.W1H2, true, false, MiniMonitorContent.EXTERNAL),
    EXTERNAL_W2H1_PANEL("external_2x1_panel", MiniMonitorSize.W2H1, false, false, MiniMonitorContent.EXTERNAL),
    EXTERNAL_W2H1_PANEL_OFFSET("external_2x1_panel_offset", MiniMonitorSize.W2H1, false, true, MiniMonitorContent.EXTERNAL),
    EXTERNAL_W2H1_TILTED("external_2x1_tilted", MiniMonitorSize.W2H1, true, false, MiniMonitorContent.EXTERNAL),
    NO_SIGNAL_PANEL("no_signal_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.NO_SIGNAL),
    NO_SIGNAL_PANEL_OFFSET("no_signal_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.NO_SIGNAL),
    NO_SIGNAL_TILTED("no_signal_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.NO_SIGNAL),
    NO_SIGNAL_W3H1_PANEL("no_signal_3x1_panel", MiniMonitorSize.W3H1, false, false, MiniMonitorContent.NO_SIGNAL),
    NO_SIGNAL_W3H1_PANEL_OFFSET("no_signal_3x1_panel_offset", MiniMonitorSize.W3H1, false, true, MiniMonitorContent.NO_SIGNAL),
    NO_SIGNAL_W3H1_TILTED("no_signal_3x1_tilted", MiniMonitorSize.W3H1, true, false, MiniMonitorContent.NO_SIGNAL),
    NO_SIGNAL_W1H2_PANEL("no_signal_1x2_panel", MiniMonitorSize.W1H2, false, false, MiniMonitorContent.NO_SIGNAL),
    NO_SIGNAL_W1H2_PANEL_OFFSET("no_signal_1x2_panel_offset", MiniMonitorSize.W1H2, false, true, MiniMonitorContent.NO_SIGNAL),
    NO_SIGNAL_W1H2_TILTED("no_signal_1x2_tilted", MiniMonitorSize.W1H2, true, false, MiniMonitorContent.NO_SIGNAL),
    NO_SIGNAL_W2H1_PANEL("no_signal_2x1_panel", MiniMonitorSize.W2H1, false, false, MiniMonitorContent.NO_SIGNAL),
    NO_SIGNAL_W2H1_PANEL_OFFSET("no_signal_2x1_panel_offset", MiniMonitorSize.W2H1, false, true, MiniMonitorContent.NO_SIGNAL),
    NO_SIGNAL_W2H1_TILTED("no_signal_2x1_tilted", MiniMonitorSize.W2H1, true, false, MiniMonitorContent.NO_SIGNAL),
    CHAMBER_PANEL("chamber_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.CHAMBER),
    CHAMBER_PANEL_OFFSET("chamber_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.CHAMBER),
    CHAMBER_TILTED("chamber_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.CHAMBER),
    CHAMBER_W3H1_PANEL("chamber_3x1_panel", MiniMonitorSize.W3H1, false, false, MiniMonitorContent.CHAMBER),
    CHAMBER_W3H1_PANEL_OFFSET("chamber_3x1_panel_offset", MiniMonitorSize.W3H1, false, true, MiniMonitorContent.CHAMBER),
    CHAMBER_W3H1_TILTED("chamber_3x1_tilted", MiniMonitorSize.W3H1, true, false, MiniMonitorContent.CHAMBER),
    CHAMBER_W1H2_PANEL("chamber_1x2_panel", MiniMonitorSize.W1H2, false, false, MiniMonitorContent.CHAMBER),
    CHAMBER_W1H2_PANEL_OFFSET("chamber_1x2_panel_offset", MiniMonitorSize.W1H2, false, true, MiniMonitorContent.CHAMBER),
    CHAMBER_W1H2_TILTED("chamber_1x2_tilted", MiniMonitorSize.W1H2, true, false, MiniMonitorContent.CHAMBER),
    CHAMBER_W2H1_PANEL("chamber_2x1_panel", MiniMonitorSize.W2H1, false, false, MiniMonitorContent.CHAMBER),
    CHAMBER_W2H1_PANEL_OFFSET("chamber_2x1_panel_offset", MiniMonitorSize.W2H1, false, true, MiniMonitorContent.CHAMBER),
    CHAMBER_W2H1_TILTED("chamber_2x1_tilted", MiniMonitorSize.W2H1, true, false, MiniMonitorContent.CHAMBER),
    DATUM_TERMINAL_PANEL("datum_terminal_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.DATUM_TERMINAL),
    DATUM_TERMINAL_PANEL_OFFSET("datum_terminal_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.DATUM_TERMINAL),
    DATUM_TERMINAL_TILTED("datum_terminal_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.DATUM_TERMINAL),
    CYCLOTRON_PANEL("cyclotron_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.CYCLOTRON),
    CYCLOTRON_PANEL_OFFSET("cyclotron_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.CYCLOTRON),
    CYCLOTRON_TILTED("cyclotron_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.CYCLOTRON),
    SYNTH_FIELD_PANEL("synth_field_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.SYNTH_FIELD),
    SYNTH_FIELD_PANEL_OFFSET("synth_field_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.SYNTH_FIELD),
    SYNTH_FIELD_TILTED("synth_field_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.SYNTH_FIELD),
    SYNTH_LATTICE_PANEL("synth_lattice_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.SYNTH_LATTICE),
    SYNTH_LATTICE_PANEL_OFFSET("synth_lattice_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.SYNTH_LATTICE),
    SYNTH_LATTICE_TILTED("synth_lattice_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.SYNTH_LATTICE),
    CREW_PANEL("crew_panel", MiniMonitorSize.W3H2, false, false, MiniMonitorContent.CREW),
    CREW_PANEL_OFFSET("crew_panel_offset", MiniMonitorSize.W3H2, false, true, MiniMonitorContent.CREW),
    CREW_TILTED("crew_tilted", MiniMonitorSize.W3H2, true, false, MiniMonitorContent.CREW);

    public static final double SLAB = 0.5;
    public static final double TILT_DEGREES = MonitorKind.TILT_DEGREES;

    private final String blockId;
    private final MiniMonitorSize size;
    private final boolean tilted;
    private final boolean offset;
    private final MiniMonitorContent content;

    MiniMonitorVariant(String blockId, MiniMonitorSize size, boolean tilted, boolean offset) {
        this(blockId, size, tilted, offset, MiniMonitorContent.REACTOR);
    }

    MiniMonitorVariant(String blockId, MiniMonitorSize size, boolean tilted, boolean offset, MiniMonitorContent content) {
        this.blockId = blockId;
        this.size = size;
        this.tilted = tilted;
        this.offset = offset;
        this.content = content;
    }

    public MiniMonitorContent content() {
        return content;
    }

    public MiniMonitorSize size() {
        return size;
    }

    public int cols() {
        return size.cols();
    }

    public int rows() {
        return size.rows();
    }

    public String blockId() {
        return blockId;
    }

    public String displayName() {
        return content.title() + " Screen (" + size.label() + ", " + (tilted ? "Tilted" : offset ? "Panel Offset" : "Panel") + ")";
    }

    public boolean tilted() {
        return tilted;
    }

    public boolean offset() {
        return offset;
    }

    public double slope() {
        return tilted ? rows() / Math.cos(Math.toRadians(TILT_DEGREES)) : rows();
    }

    public int faceWidth() {
        return (int) Math.round((cols() - 2 * MonitorKind.BEZEL) * MonitorKind.UNITS_PER_BLOCK);
    }

    public int faceHeight() {
        return (int) Math.round((slope() - 2 * MonitorKind.BEZEL) * MonitorKind.UNITS_PER_BLOCK);
    }
}
