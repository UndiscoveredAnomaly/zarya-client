package dev.mirny.zarya.block;

public enum RackKind {
    SERVER_A("rack_server_a", "rack_server_a", false, false),
    SERVER_A_BURNING("rack_server_a_burning", "rack_server_a", true, false),
    SERVER_B("rack_server_b", "rack_server_b", false, false),
    SERVER_B_BURNING("rack_server_b_burning", "rack_server_b", true, false),
    SERVER_C("rack_server_c", "rack_server_c", false, false),
    SERVER_C_BURNING("rack_server_c_burning", "rack_server_c", true, false),
    SERVER_AEAS("rack_server_aeas", "rack_server_aeas", false, false),
    SERVER_AEAS_BURNING("rack_server_aeas_burning", "rack_server_aeas", true, false),
    TERMINAL("rack_screen", "rack_screen", false, true);

    private final String blockId;
    private final String model;
    private final boolean burning;
    private final boolean screen;

    RackKind(String blockId, String model, boolean burning, boolean screen) {
        this.blockId = blockId;
        this.model = model;
        this.burning = burning;
        this.screen = screen;
    }

    public String blockId() {
        return blockId;
    }

    public String model() {
        return model;
    }

    public boolean burning() {
        return burning;
    }

    public boolean screen() {
        return screen;
    }
}
