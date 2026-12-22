package dev.mirny.zarya.common;

public final class EvacScript {
    private EvacScript() {
    }

    public static final double BOARDING = 180;
    public static final double TRANSIT = 300;
    public static final double POST_SHIFT = 120;
    public static final double DOORS_CLOSE_BEFORE = 6.5;
    public static final double IDLE_DEPART_AT = EvacTiming.DEFAULT_MINUTES * 60 + BOARDING;

    public static double arriveAt(double departAt) {
        return departAt - BOARDING;
    }

    public static double doorsClose(double departAt) {
        return departAt - DOORS_CLOSE_BEFORE;
    }

    public static double stationAt(double departAt) {
        return departAt + TRANSIT;
    }

    public static double recallCloses(double departAt) {
        return arriveAt(departAt) / 2;
    }
}
