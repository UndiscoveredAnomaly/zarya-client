package dev.mirny.zarya.common;

import java.util.Set;

public enum ToolKind {
    SCREWDRIVER("screwdriver", 1.0F, Set.of(ToolUse.SCREW)),
    WIRECUTTERS("wirecutters", 1.0F, Set.of(ToolUse.CUT)),
    WRENCH("wrench", 1.0F, Set.of(ToolUse.WRENCH)),
    CROWBAR("crowbar", 1.0F, Set.of(ToolUse.LEVER)),
    MULTITOOL("multitool", 1.0F, Set.of(ToolUse.DIAGNOSE)),
    BASIC_WELDER("basic_welding_tool", 1.0F, Set.of(), Set.of(ToolUse.WELD), "welder"),
    WELDER("welding_tool", 1.0F, Set.of(), Set.of(ToolUse.WELD), "welder"),
    EXPERIMENTAL_WELDER("experimental_welding_tool", 0.5F, Set.of(), Set.of(ToolUse.WELD), "welder"),
    HAND_DRILL("hand_drill", 0.7F, Set.of(ToolUse.SCREW), Set.of(ToolUse.WRENCH), "drill"),
    JAWS("jaws_of_life", 0.7F, Set.of(ToolUse.PRY, ToolUse.LEVER), Set.of(ToolUse.CUT), "jaws"),
    SYNDICATE_JAWS("syndicate_jaws_of_life", 0.5F, Set.of(ToolUse.PRY, ToolUse.LEVER), Set.of(ToolUse.CUT), "jaws"),
    PRY_BAR("pry_bar", 1.3F, Set.of(ToolUse.PRY, ToolUse.LEVER)),
    EXPERIMENTAL_WIRECUTTERS("experimental_wirecutters", 0.5F, Set.of(ToolUse.CUT, ToolUse.CUT_DISK)),
    CABLE_COIL("cable_coil", 1.0F, Set.of(ToolUse.SPLICE));

    public static final float PRY_SECONDS = 5F;

    public final String id;
    public final float speed;
    private final Set<ToolUse> first;
    private final Set<ToolUse> second;
    public final String switchSound;

    ToolKind(String id, float speed, Set<ToolUse> uses) {
        this(id, speed, uses, uses, null);
    }

    ToolKind(String id, float speed, Set<ToolUse> first, Set<ToolUse> second, String switchSound) {
        this.id = id;
        this.speed = speed;
        this.first = first;
        this.second = second;
        this.switchSound = switchSound;
    }

    public int fuel() {
        return switch (this) {
            case BASIC_WELDER -> 20;
            case WELDER -> 40;
            case EXPERIMENTAL_WELDER -> 60;
            default -> 0;
        };
    }

    public boolean regenerates() {
        return this == EXPERIMENTAL_WELDER;
    }

    public boolean gauge() {
        return this == BASIC_WELDER || this == WELDER;
    }

    public boolean switches() {
        return switchSound != null;
    }

    public boolean does(ToolUse use, int mode) {
        return (switches() && mode == 1 ? second : first).contains(use);
    }

    public int ticks(float seconds) {
        return Math.max(1, Math.round(seconds * 20F * speed));
    }
}
