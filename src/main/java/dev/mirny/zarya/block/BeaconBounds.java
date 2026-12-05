package dev.mirny.zarya.block;

public final class BeaconBounds {
    public static final double HEIGHT = 8.4;

    private BeaconBounds() {
    }

    public static double[] of(int axis, boolean positive, double shiftUnits) {
        double[] lo = {4, 4, 4};
        double[] hi = {12, 12, 12};
        if (positive) {
            lo[axis] = Math.min(16, shiftUnits);
            hi[axis] = Math.min(16, shiftUnits + HEIGHT);
        } else {
            lo[axis] = Math.max(0, 16 - shiftUnits - HEIGHT);
            hi[axis] = Math.max(0, 16 - shiftUnits);
        }
        return new double[]{lo[0], lo[1], lo[2], hi[0], hi[1], hi[2]};
    }
}
