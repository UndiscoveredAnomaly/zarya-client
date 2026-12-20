package dev.mirny.zarya.common.chat;

public enum HeadsetKind {
    BASIC("headset", false),
    BASIC_TWO_WAY("headset_two_way", true),
    COMMAND("headset_command", false),
    COMMAND_ALT("headset_command_alt", true),
    ENGINEERING("headset_engineering", false),
    REACTOR_OPS("headset_reactor_ops", false),
    RESEARCH("headset_research", false),
    SECURITY("headset_security", false),
    MEDICAL("headset_medical", false),
    REQUISITIONS("headset_requisitions", false),
    SERVICE("headset_service", false),
    CENTRAL_COMMAND("headset_central_command", false),
    CENTRAL_COMMAND_ALT("headset_central_command_alt", true);

    private final String itemId;
    private final boolean twoWay;

    HeadsetKind(String itemId, boolean twoWay) {
        this.itemId = itemId;
        this.twoWay = twoWay;
    }

    public String itemId() {
        return itemId;
    }

    public boolean twoWay() {
        return twoWay;
    }
}
