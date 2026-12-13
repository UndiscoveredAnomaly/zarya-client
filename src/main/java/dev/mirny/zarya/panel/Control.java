package dev.mirny.zarya.panel;

public record Control(String id, Kind kind, float a0, float a1, float b0, float b1, int notches, int rest,
                      float top, float travel, Bind bind, int arg) {

    public enum Kind {
        SLIDER,
        BUTTON
    }

    public enum Bind {
        NONE,
        CBL_LEVEL,
        CBL_PURGE,
        ATMOS_PURGE,
        MASTER,
        VENT,
        PUMP_LEVEL,
        PUMP_ON,
        PUMP_OFF,
        MASS_LEVEL,
        OVERCLOCK,
        MASS_POWER,
        MONITOR_POWER,
        MONITOR_BOOT,
        MAINTENANCE,
        TERMINAL_KEYBOARD,
        FUEL_PUMP,
        RESERVOIR_PUMP,
        GEN_START,
        GRID_LINK,
        RCMS_LINK,
        CODE_DIGIT,
        CODE_CLEAR,
        CODE_ENTER,
        CYCLOTRON_LOCK,
        CYCLOTRON_RELEASE,
        CYCLOTRON_START,
        CYCLOTRON_ABORT,
        CYCLOTRON_ACK,
        CYCLOTRON_BEAM,
        CYCLOTRON_COOLANT,
        CYCLOTRON_GRADE,
        CYCLOTRON_MIX,
        SHOP_UP,
        SHOP_DOWN,
        SHOP_BUY,
        SYNTH_POWER,
        SYNTH_START,
        SYNTH_DOOR,
        SYNTH_ENTER,
        SYNTH_MOVE,
        SYNTH_QUENCH,
        SEAL_ARM,
        SEAL_CONFIRM,
        SEAL_LOCK,
        SEAL_OPEN
    }

    public boolean contains(float a, float b) {
        float slack = 0.15F;
        return a >= a0 - slack && a <= a1 + slack && b >= b0 - slack && b <= b1 + slack;
    }

    public float handleB(int notch) {
        return notches <= 1 ? top : top + travel * notch / (notches - 1);
    }

    public int notchAt(float b) {
        if (notches <= 1) return 0;
        double fraction = (b - top) / travel;
        return (int) Math.max(0, Math.min(notches - 1, Math.round(fraction * (notches - 1))));
    }
}
