package dev.mirny.zarya.block;

public enum MachineKind {
    GENERATOR("generator", "Generator"),
    TRANSFORMER("transformer", "Transformer"),
    COMMS_SERVER("comms_server", "Comms Server"),
    PUMP_BEARING("pump_bearing", "Pump Bearing"),
    PUMP_TERMINAL_BOX("pump_terminal_box", "Pump Terminal Box"),
    PUMP_CASING("pump_casing", "Pump Casing"),
    COOLANT_PIPE("pipe_leaking", "Coolant Pipe"),
    COOLANT_PIPE_VERTICAL("pipe_leaking_vertical", "Coolant Pipe"),
    SELF_DESTRUCT("self_destruct", "Self-Destruct Device");

    public final String model;
    public final String title;
    private MachineShape shape;

    MachineKind(String model, String title) {
        this.model = model;
        this.title = title;
    }

    public synchronized MachineShape shape() {
        if (shape == null) shape = MachineShape.load(model);
        return shape;
    }
}
