package dev.mirny.zarya.client.tablet;

final class Pinpoint {
    static final double HOME_YAW = -0.26;
    static final double HOME_PITCH = 0.46;
    private static final double SMALLEST = 25;
    private static final double MARGIN = 1.08;
    private static final double LENS = 6.5;
    private static final double STEEPEST = 1.5;
    private static final double TURN = 0.008;

    double yaw = HOME_YAW;
    double pitch = HOME_PITCH;

    void turn(double dx, double dy) {
        yaw += dx * TURN;
        pitch = Math.max(-STEEPEST, Math.min(STEEPEST, pitch + dy * TURN));
    }

    void home() {
        yaw = HOME_YAW;
        pitch = HOME_PITCH;
    }

    double[] project(double right, double up, double forward) {
        double a = right * Math.cos(yaw) - forward * Math.sin(yaw);
        double b = right * Math.sin(yaw) + forward * Math.cos(yaw);
        double y = up * Math.cos(pitch) + b * Math.sin(pitch);
        double depth = -up * Math.sin(pitch) + b * Math.cos(pitch);
        double scale = LENS / (LENS + depth);
        return new double[]{a * scale, -y * scale, depth};
    }

    static double heading(float yRot) {
        return Math.toRadians(yRot + 180);
    }

    static double[] relative(double east, double up, double south, double heading) {
        double north = -south;
        return new double[]{east * Math.cos(heading) - north * Math.sin(heading), up, east * Math.sin(heading) + north * Math.cos(heading)};
    }

    static double half(double[] offset) {
        double far = Math.max(Math.abs(offset[0]), Math.max(Math.abs(offset[1]), Math.abs(offset[2]))) * MARGIN;
        double half = SMALLEST;
        while (half < far) half *= 2;
        return half;
    }

    static int metres(double[] offset) {
        return (int) Math.round(Math.sqrt(offset[0] * offset[0] + offset[1] * offset[1] + offset[2] * offset[2]));
    }

    static String height(double up) {
        long metres = Math.round(up);
        return metres == 0 ? "LEVEL" : Math.abs(metres) + " m " + (metres < 0 ? "BELOW" : "ABOVE");
    }
}
