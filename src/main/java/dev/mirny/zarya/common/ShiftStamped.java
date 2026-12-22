package dev.mirny.zarya.common;

public interface ShiftStamped {
    String KEY = "shift_stamp";
    int UNSTAMPED = 0;

    int shiftStamp();

    void setShiftStamp(int shift);

    boolean expire();

    default boolean refresh(int now) {
        int stamp = shiftStamp();
        if (stamp == now) return false;
        boolean stale = stamp > UNSTAMPED;
        if (stale && !expire()) return false;
        setShiftStamp(now);
        return stale;
    }
}
