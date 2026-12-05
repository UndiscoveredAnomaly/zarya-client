package dev.mirny.zarya.block;

import java.util.Locale;

public enum DatumDisplayVariant {
    W5H3_PANEL("datum_display_5x3_panel", 5, 3, Form.PANEL, false),
    W5H3_PANEL_OFFSET("datum_display_5x3_panel_offset", 5, 3, Form.OFFSET, false),
    W5H3_TILTED("datum_display_5x3_tilted", 5, 3, Form.TILTED, false),

    W4H3_PANEL("datum_display_4x3_panel", 4, 3, Form.PANEL, true),
    W4H3_PANEL_OFFSET("datum_display_4x3_panel_offset", 4, 3, Form.OFFSET, true),
    W4H3_TILTED("datum_display_4x3_tilted", 4, 3, Form.TILTED, true),

    W3H2_PANEL("datum_display_3x2_panel", 3, 2, Form.PANEL, false),
    W3H2_PANEL_OFFSET("datum_display_3x2_panel_offset", 3, 2, Form.OFFSET, false),
    W3H2_TILTED("datum_display_3x2_tilted", 3, 2, Form.TILTED, false),

    W3H1_PANEL("datum_display_3x1_panel", 3, 1, Form.PANEL, false),
    W3H1_PANEL_OFFSET("datum_display_3x1_panel_offset", 3, 1, Form.OFFSET, false),
    W3H1_TILTED("datum_display_3x1_tilted", 3, 1, Form.TILTED, false),

    W1H2_PANEL("datum_display_1x2_panel", 1, 2, Form.PANEL, false),
    W1H2_PANEL_OFFSET("datum_display_1x2_panel_offset", 1, 2, Form.OFFSET, false),
    W1H2_TILTED("datum_display_1x2_tilted", 1, 2, Form.TILTED, false),

    W2H1_PANEL("datum_display_2x1_panel", 2, 1, Form.PANEL, false),
    W2H1_PANEL_OFFSET("datum_display_2x1_panel_offset", 2, 1, Form.OFFSET, false),
    W2H1_TILTED("datum_display_2x1_tilted", 2, 1, Form.TILTED, false);

    public enum Form {
        PANEL("Panel"),
        OFFSET("Panel Offset"),
        TILTED("Tilted");

        private final String label;

        Form(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    public static final int MAX_COLS = 5;
    public static final int MAX_ROWS = 3;
    public static final double SLAB = MiniMonitorVariant.SLAB;
    public static final double TILT_DEGREES = MiniMonitorVariant.TILT_DEGREES;

    private final String blockId;
    private final int cols;
    private final int rows;
    private final Form form;
    private final boolean centered;

    DatumDisplayVariant(String blockId, int cols, int rows, Form form, boolean centered) {
        this.blockId = blockId;
        this.cols = cols;
        this.rows = rows;
        this.form = form;
        this.centered = centered;
    }

    public String blockId() {
        return blockId;
    }

    public int cols() {
        return cols;
    }

    public int rows() {
        return rows;
    }

    public Form form() {
        return form;
    }

    public boolean centered() {
        return centered;
    }

    public boolean tilted() {
        return form == Form.TILTED;
    }

    public boolean offset() {
        return form == Form.OFFSET;
    }

    public double slope() {
        return tilted() ? rows() / Math.cos(Math.toRadians(TILT_DEGREES)) : rows();
    }

    public int faceWidth() {
        return (int) Math.round((cols() - 2 * MonitorKind.BEZEL) * MonitorKind.UNITS_PER_BLOCK);
    }

    public int faceHeight() {
        return (int) Math.round((slope() - 2 * MonitorKind.BEZEL) * MonitorKind.UNITS_PER_BLOCK);
    }

    public String displayName() {
        return String.format(Locale.ROOT, "DATUM Display (%dx%d, %s)", cols, rows, form.label());
    }
}
