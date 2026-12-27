package dev.mirny.zarya.common;

public record BodyShape(double eyes, double lean, double scale) {
    private static final double PX = 1.0 / 17.0667;
    private static final double EYES_OVER_HIPS = 19.5;
    private static final double TOP_OVER_EYES = 6.0;
    private static final double SHOULDERS = 8.0;
    private static final double CHEST_FOLLOWS = 0.16;

    private static final double[] LEGS = {-4.6, 4.6, 0, 0, -3, 4.5};
    private static final double[] TORSO = {-SHOULDERS, SHOULDERS, -1, 14, -4, 4};
    private static final double[] NECK = {-3, 3, 14, 16, -3, 3};
    private static final double[] SKULL = {-6, 6, -4, TOP_OVER_EYES, -6, 3.5};
    private static final double[] SNOUT = {-1.8, 1.8, -4, 0.3, 3.5, 10.3};

    public record Hit(double along, boolean head) {
    }

    private record Ray(double x, double y, double z, double dx, double dy, double dz) {
        Ray turn(double yaw) {
            double sin = Math.sin(Math.toRadians(yaw));
            double cos = Math.cos(Math.toRadians(yaw));
            return new Ray(-x * cos - z * sin, y, -x * sin + z * cos, -dx * cos - dz * sin, dy, -dx * sin + dz * cos);
        }

        Ray move(double up, double forward) {
            return new Ray(x, y - up, z - forward, dx, dy, dz);
        }

        Ray tilt(double degrees) {
            double sin = Math.sin(Math.toRadians(degrees));
            double cos = Math.cos(Math.toRadians(degrees));
            return new Ray(x, y * cos + z * sin, z * cos - y * sin, dx, dy * cos + dz * sin, dz * cos - dy * sin);
        }
    }

    private double px() {
        return PX * scale;
    }

    private double hips() {
        return Math.max(0.0, eyes - Math.cos(Math.toRadians(lean)) * EYES_OVER_HIPS * px());
    }

    public double headForward() {
        return Math.sin(Math.toRadians(lean)) * EYES_OVER_HIPS * px();
    }

    public double top() {
        return eyes + TOP_OVER_EYES * px();
    }

    public double halfWidth() {
        return SHOULDERS * px();
    }

    public Hit clip(double x, double y, double z, double dx, double dy, double dz, double bodyYaw, double headYaw, double grow) {
        Ray ray = new Ray(x, y, z, dx, dy, dz);
        Ray body = ray.turn(bodyYaw);
        double[] legs = LEGS.clone();
        legs[3] = hips() / px();
        double best = nearest(Double.MAX_VALUE, body, legs, grow);
        double chestYaw = bodyYaw + CHEST_FOLLOWS * wrap(headYaw - bodyYaw);
        Ray torso = ray.turn(chestYaw).move(hips(), 0).tilt(lean);
        best = nearest(best, torso, TORSO, grow);
        best = nearest(best, torso, NECK, grow);
        double yaw = Math.toRadians(chestYaw);
        double forward = headForward();
        Ray head = new Ray(x + Math.sin(yaw) * forward, y - eyes, z - Math.cos(yaw) * forward, dx, dy, dz).turn(headYaw);
        double atHead = nearest(nearest(Double.MAX_VALUE, head, SKULL, grow), head, SNOUT, grow);
        if (atHead <= best) return atHead > 1.0 ? null : new Hit(atHead, true);
        return best > 1.0 ? null : new Hit(best, false);
    }

    private static double wrap(double degrees) {
        double turned = degrees % 360.0;
        return turned >= 180.0 ? turned - 360.0 : turned < -180.0 ? turned + 360.0 : turned;
    }

    private double nearest(double best, Ray ray, double[] box, double grow) {
        double near = 0.0;
        double far = 1.0;
        double[] from = {ray.x, ray.y, ray.z};
        double[] along = {ray.dx, ray.dy, ray.dz};
        for (int i = 0; i < 3; i++) {
            double widen = i == 1 ? 0.0 : grow;
            double low = box[i * 2] * px() - widen;
            double high = box[i * 2 + 1] * px() + widen;
            if (Math.abs(along[i]) < 1.0e-9) {
                if (from[i] < low || from[i] > high) return best;
                continue;
            }
            double a = (low - from[i]) / along[i];
            double b = (high - from[i]) / along[i];
            near = Math.max(near, Math.min(a, b));
            far = Math.min(far, Math.max(a, b));
            if (near > far) return best;
        }
        return Math.min(best, near);
    }
}
