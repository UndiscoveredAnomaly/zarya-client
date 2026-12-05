package dev.mirny.zarya.common;

public enum QpuStage {
    NONE, LAG, GARBLE, DEAD;

    public static final double LAG_SECONDS = 3;
    public static final double GARBLE_LAG_SECONDS = 6;
    public static final double REROLL_SECONDS = 20;
    public static final int[] GARBLED_BY_STATE = {2, 5, 9, 12};

    public static boolean online(QpuHealth health, boolean pulled) {
        return !pulled && health != QpuHealth.OFFLINE;
    }

    public static int onlineCount(QpuHealth[] health, boolean[] pulled) {
        int n = 0;
        for (int i = 0; i < QpuHealth.UNITS; i++) if (online(health[i], pulled[i])) n++;
        return n;
    }

    public static QpuStage of(int onlineCount) {
        return switch (onlineCount) {
            case 3 -> NONE;
            case 2 -> LAG;
            case 1 -> GARBLE;
            default -> DEAD;
        };
    }

    public static QpuStage of(Snapshot s) {
        int n = 0;
        for (int i = 0; i < QpuHealth.UNITS; i++) {
            if (online(QpuHealth.unpack(s.qpuBits(), i), QpuHealth.unpackPulled(s.qpuBits(), i))) n++;
        }
        return of(n);
    }

    public static int garbledCount(Snapshot s) {
        for (int i = 0; i < QpuHealth.UNITS; i++) {
            QpuHealth h = QpuHealth.unpack(s.qpuBits(), i);
            if (online(h, QpuHealth.unpackPulled(s.qpuBits(), i))) return GARBLED_BY_STATE[Math.min(h.ordinal(), GARBLED_BY_STATE.length - 1)];
        }
        return 0;
    }

    public double lagSeconds() {
        return this == GARBLE ? GARBLE_LAG_SECONDS : this == LAG ? LAG_SECONDS : 0;
    }
}
