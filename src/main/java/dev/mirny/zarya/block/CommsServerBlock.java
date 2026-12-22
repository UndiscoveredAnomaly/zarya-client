package dev.mirny.zarya.block;

import dev.mirny.zarya.common.chat.RadioChannel;

public class CommsServerBlock extends MachineBlock {
    private final RadioChannel channel;

    public CommsServerBlock(Properties properties, RadioChannel channel) {
        super(properties, MachineKind.COMMS_SERVER);
        this.channel = channel;
    }

    public RadioChannel channel() {
        return channel;
    }
}
