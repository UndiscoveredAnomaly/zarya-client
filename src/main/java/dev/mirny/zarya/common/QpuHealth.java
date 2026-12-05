package dev.mirny.zarya.common;

public enum QpuHealth {
    NOMINAL("NOMINAL"), OKAY("OKAY"), DEGRADED("DEGRADED"), CRITICAL("CRITICAL"), OFFLINE("OFFLINE");

    public static final int UNITS = 3;
    private static final int PULLED_SHIFT = 3 * UNITS;

    public final String display;

    QpuHealth(String display) {
        this.display = display;
    }

    public boolean repairable() {
        return ordinal() >= DEGRADED.ordinal();
    }

    public boolean startReady() {
        return ordinal() <= OKAY.ordinal();
    }

    public static QpuHealth byOrdinal(int i) {
        QpuHealth[] all = values();
        return all[Math.max(0, Math.min(all.length - 1, i))];
    }

    public static int pack(QpuHealth[] health, boolean[] pulled) {
        int bits = 0;
        for (int i = 0; i < UNITS; i++) {
            bits |= health[i].ordinal() << (3 * i);
            if (pulled[i]) bits |= 1 << (PULLED_SHIFT + i);
        }
        return bits;
    }

    public static QpuHealth unpack(int bits, int unit) {
        return byOrdinal((bits >> (3 * unit)) & 7);
    }

    public static boolean unpackPulled(int bits, int unit) {
        return (bits & (1 << (PULLED_SHIFT + unit))) != 0;
    }
}
