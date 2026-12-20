package dev.mirny.zarya.comms;

public enum CommsScreenState {
    OFF, BOOTING, DENIED, ONLINE, POWERING_DOWN;

    public static final int LINE_TICKS = 14;
    public static final int BOOT_LINES = 4;
    public static final int BOOT_TICKS = LINE_TICKS * BOOT_LINES + 16;
    public static final int DENIED_TICKS = 70;
    public static final int POWER_DOWN_TICKS = 50;

    public static CommsScreenState of(boolean card, boolean authorised, long sinceInsert, long sinceRemoved) {
        if (card) {
            if (sinceInsert < BOOT_TICKS) return BOOTING;
            return authorised ? ONLINE : DENIED;
        }
        return sinceRemoved >= 0 && sinceRemoved < POWER_DOWN_TICKS ? POWERING_DOWN : OFF;
    }

    public boolean interactive() {
        return this == ONLINE;
    }
}
