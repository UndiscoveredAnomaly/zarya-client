package dev.mirny.zarya.block;

import dev.mirny.zarya.common.Grid;

public enum SwitchgearKind {
    PRIMARY("switchgear_primary", Grid.PRIMARY, "PRIMARY Grid Switchgear"),
    AUXILIARY("switchgear_auxiliary", Grid.AUXILIARY, "AUXILIARY Grid Switchgear"),
    EXTERNAL("switchgear_external", Grid.EXTERNAL, "EXTERNAL Grid Switchgear");

    private final String id;
    private final Grid grid;
    private final String title;

    SwitchgearKind(String id, Grid grid, String title) {
        this.id = id;
        this.grid = grid;
        this.title = title;
    }

    public String blockId() {
        return id;
    }

    public String model() {
        return id;
    }

    public Grid grid() {
        return grid;
    }

    public String title() {
        return title;
    }
}
