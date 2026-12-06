package dev.mirny.zarya.common;

import dev.mirny.zarya.common.ReactorConstants;

public final class CollapseEnding {
    public static final double GRAVITY_FROM = ReactorConstants.P4_COLLAPSE_AT - 5;
    public static final double GRAVITY_FULL_AT = ReactorConstants.P4_COLLAPSE_AT + 30;
    public static final double DEFAULT_GRAVITY = 0.15;
    public static final double STRETCH_FROM = 168;
    public static final double DEFAULT_STRETCH_FOV = 165;
    public static final double BLACK_HOLD = 10;
    public static final double FADE_IN = 3;
    public static final double LENGTH = BLACK_HOLD + FADE_IN;
    public static final double PULL_RADIUS = 35;
    public static final double RIP_DISTANCE = 22;
    public static final double RIP_PULL = 0.2;
    public static final double DEFAULT_PULL = RIP_PULL / ((1 - RIP_DISTANCE / PULL_RADIUS) * (1 - RIP_DISTANCE / PULL_RADIUS));
    public static final double DEFAULT_SHADOW = 3 * Math.sqrt(3) / 2;
    public static final double DEFAULT_PULL_SPEED = 3;
    public static final double DEFAULT_SWIRL = 0.1;
    public static final double SWEEP_LIMIT = 16;

    private static volatile double fullGravity = DEFAULT_GRAVITY;
    private static volatile double pullMax = DEFAULT_PULL;
    private static volatile double shadow = DEFAULT_SHADOW;
    private static volatile double pullSpeed = DEFAULT_PULL_SPEED;
    private static volatile double swirlMax = DEFAULT_SWIRL;

    private CollapseEnding() {
    }

    public static double fullGravity() {
        return fullGravity;
    }

    public static void setFullGravity(double scale) {
        fullGravity = Math.max(0, Math.min(1, scale));
    }

    public static double pullMax() {
        return pullMax;
    }

    public static void setPullMax(double acceleration) {
        pullMax = Math.max(0, Math.min(2, acceleration));
    }

    public static double swirlMax() {
        return swirlMax;
    }

    public static void setSwirlMax(double acceleration) {
        swirlMax = Math.max(0, Math.min(1, acceleration));
    }

    public static double shadow() {
        return shadow;
    }

    public static void setShadow(double blocks) {
        shadow = Math.max(0, Math.min(PULL_RADIUS, blocks));
    }

    public static double pullSpeed() {
        return pullSpeed;
    }

    public static void setPullSpeed(double blocksPerTick) {
        pullSpeed = Math.max(0.1, Math.min(5, blocksPerTick));
    }

    public static double speedScale(double speed, double limit) {
        return speed > limit ? limit / speed : 1;
    }

    public static double pull(double distance) {
        if (!(distance < PULL_RADIUS)) return 0;
        double u = 1 - Math.max(0, distance) / PULL_RADIUS;
        return pullMax * u * u;
    }

    public static double swirl(double distance) {
        if (!(distance < PULL_RADIUS)) return 0;
        double u = 1 - Math.max(0, distance) / PULL_RADIUS;
        return swirlMax * u * u;
    }

    public static double segmentDistance(double px, double py, double pz, double ax, double ay, double az, double bx, double by, double bz) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double length2 = dx * dx + dy * dy + dz * dz;
        double t = length2 > 0 ? ((px - ax) * dx + (py - ay) * dy + (pz - az) * dz) / length2 : 0;
        t = Math.max(0, Math.min(1, t));
        double ex = ax + dx * t - px;
        double ey = ay + dy * t - py;
        double ez = az + dz * t - pz;
        return Math.sqrt(ex * ex + ey * ey + ez * ez);
    }

    public static double boxDistance(double x, double y, double z, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        double dx = Math.max(Math.max(minX - x, 0), x - maxX);
        double dy = Math.max(Math.max(minY - y, 0), y - maxY);
        double dz = Math.max(Math.max(minZ - z, 0), z - maxZ);
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public static double gravityScale(double t) {
        return gravityScale(t, fullGravity);
    }

    public static double gravityScale(double t, double full) {
        if (!(t > GRAVITY_FROM)) return 1;
        if (t >= GRAVITY_FULL_AT) return full;
        double u = (t - GRAVITY_FROM) / (GRAVITY_FULL_AT - GRAVITY_FROM);
        return 1 - (1 - full) * u * u * (3 - 2 * u);
    }

    public static double stretch(double t) {
        if (!(t > STRETCH_FROM)) return 0;
        double u = Math.min(1, (t - STRETCH_FROM) / (ReactorConstants.P4_LENGTH - STRETCH_FROM));
        return u * u;
    }

    public static double black(double endAge) {
        if (endAge < 0) return 0;
        if (endAge < BLACK_HOLD) return 1;
        return Math.max(0, 1 - (endAge - BLACK_HOLD) / FADE_IN);
    }
}
