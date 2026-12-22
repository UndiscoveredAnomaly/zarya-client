package dev.mirny.zarya.block;

public class PumpSpotBlock extends MachineBlock {
    private final int pump;

    public PumpSpotBlock(Properties properties, MachineKind kind, int pump) {
        super(properties, kind);
        this.pump = pump;
    }

    public int pump() {
        return pump;
    }
}
