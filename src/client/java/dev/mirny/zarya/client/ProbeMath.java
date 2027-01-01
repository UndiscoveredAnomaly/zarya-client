package dev.mirny.zarya.client;

final class ProbeMath {
    static final int FACES = 6;
    static final int COLUMNS = 3;
    static final int ROWS = 2;
    static final int SIZE = 512;
    static final int GUTTER = 4;
    static final float TAN = (float) SIZE / (SIZE - 2 * GUTTER);
    static final float NEAR = 0.05F;
    static final float FAR = 160F;

    private static final float[][] FORWARD = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

    private ProbeMath() {
    }

    static float[] forward(int face) {
        return FORWARD[face];
    }

    static float[] up(int face) {
        return face == 2 || face == 3 ? new float[]{0, 0, 1} : new float[]{0, 1, 0};
    }

    static float[] right(int face) {
        float[] f = forward(face);
        float[] u = up(face);
        return new float[]{f[1] * u[2] - f[2] * u[1], f[2] * u[0] - f[0] * u[2], f[0] * u[1] - f[1] * u[0]};
    }

    static float depthScale() {
        return -(FAR + NEAR) / (FAR - NEAR);
    }

    static float depthOffset() {
        return -2F * FAR * NEAR / (FAR - NEAR);
    }

    static double[] atlas(double x, double y, double z) {
        double ax = Math.abs(x);
        double ay = Math.abs(y);
        double az = Math.abs(z);
        int face;
        double major;
        double s;
        double t;
        if (ax >= ay && ax >= az) {
            face = x > 0 ? 0 : 1;
            major = ax;
            s = Math.signum(x) * z;
            t = y;
        } else if (ay >= az) {
            face = y > 0 ? 2 : 3;
            major = ay;
            s = Math.signum(y) * x;
            t = z;
        } else {
            face = z > 0 ? 4 : 5;
            major = az;
            s = -Math.signum(z) * x;
            t = y;
        }
        double u = s / (major * TAN) * 0.5 + 0.5;
        double v = t / (major * TAN) * 0.5 + 0.5;
        return new double[]{(u + face % COLUMNS) / COLUMNS, (v + face / COLUMNS) / ROWS, face};
    }
}
