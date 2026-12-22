package dev.mirny.zarya.common;

public final class ToolHint {
    public static final String WRENCH = "Heavy §lbolts§r hold it in place.";
    public static final String SCREWDRIVER = "A few small §lscrews§r hold the cover on.";
    public static final String CROWBAR = "The plating looks §lloose§r.";
    public static final String WELDER = "The §lseam§r is still wide open.";
    public static final String WIRECUTTERS = "There's §lwires§r in your way.";
    public static final String CABLE_COIL = "The terminals are §lbare§r.";
    public static final String MULTITOOL = "Something's off in a way you'd have to §lmeasure§r.";
    public static final String NEW_PART = "There's a §lvacant§r space where something belongs.";
    public static final String ARMORED_WIRES = "The sheathing is far too §ltough§r for these.";

    private ToolHint() {
    }

    public static String of(ToolUse tool) {
        if (tool == null) return NEW_PART;
        return switch (tool) {
            case WRENCH -> WRENCH;
            case SCREW -> SCREWDRIVER;
            case LEVER, PRY -> CROWBAR;
            case WELD -> WELDER;
            case CUT -> WIRECUTTERS;
            case SPLICE -> CABLE_COIL;
            case DIAGNOSE -> MULTITOOL;
            case CUT_DISK -> ARMORED_WIRES;
        };
    }
}
