package dev.mirny.zarya.common;

public record PlantView(float[] values, byte[] controls, long flags, int firstTrip, long[] alarms, long[] acked, long[] silenced,
                        int testing, long[] blocked) {
    public static final int ALARM_WORDS = (Annunciator.values().length + 63) / 64;
    public static final int CONTROL_WORDS = (PlantControl.values().length + 63) / 64;
    public static final PlantView EMPTY = new PlantView(new float[PlantValue.COUNT], new byte[PlantControl.values().length], 0, 0,
            new long[ALARM_WORDS], new long[PlantPanel.values().length * ALARM_WORDS], new long[PlantPanel.values().length * ALARM_WORDS], 0, new long[CONTROL_WORDS]);

    public int mode() {
        return Math.round(values[PlantValue.MODE.ordinal()]);
    }

    public double get(PlantValue v) {
        return values[v.ordinal()];
    }

    public int get(PlantControl c) {
        return controls[c.ordinal()];
    }

    public boolean is(PlantFlag f) {
        return f.in(flags);
    }

    public boolean alarm(Annunciator a) {
        return bit(alarms, 0, a);
    }

    public boolean acked(PlantPanel p, Annunciator a) {
        return bit(acked, p.ordinal() * ALARM_WORDS, a);
    }

    public boolean silenced(PlantPanel p, Annunciator a) {
        return bit(silenced, p.ordinal() * ALARM_WORDS, a);
    }

    public boolean testing(PlantPanel p) {
        return (testing & 1 << p.ordinal()) != 0;
    }

    public boolean blocked(PlantControl c) {
        return (blocked[c.ordinal() >> 6] & 1L << (c.ordinal() & 63)) != 0;
    }

    public TripCause trip() {
        return TripCause.values()[firstTrip];
    }

    public static boolean bit(long[] words, int from, Annunciator a) {
        return (words[from + (a.ordinal() >> 6)] & 1L << (a.ordinal() & 63)) != 0;
    }
}
