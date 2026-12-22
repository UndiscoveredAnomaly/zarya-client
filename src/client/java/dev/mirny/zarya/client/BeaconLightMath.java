package dev.mirny.zarya.client;

public final class BeaconLightMath {
    public static final int MAX_BEACONS = 8;
    public static final int STRIDE = 24;
    public static final int RADIUS = 8;
    public static final int GRID = 2 * RADIUS + 1;
    public static final int CELLS = GRID * GRID * GRID;
    public static final int ATLAS_WIDTH = GRID * GRID;
    public static final int ATLAS_HEIGHT = GRID * MAX_BEACONS;
    public static final int MAX_STEPS = 28;
    public static final int SHADOW_SIZE = 256;
    public static final int SHADOW_FACES = 6;
    public static final int SHADOW_LAYERS = MAX_BEACONS * SHADOW_FACES;
    public static final float SHADOW_NEAR = 0.05F;
    public static final float SHADOW_FAR = RADIUS + 1.5F;

    public static final int POS = 0;
    public static final int RANGE = 3;
    public static final int COLOR = 4;
    public static final int LEVEL = 7;
    public static final int BEAM = 8;
    public static final int AXIS = 12;
    public static final int OMNI = 15;
    public static final int SLOT = 19;
    public static final int GRID_ORIGIN = 20;
    public static final int FACE_BASE = 23;

    private static final double MIN_DIRECTION = 1e-6;
    private static final double SPREAD_FALLOFF = 0.35;
    private static final double REACH_START = 0.55;
    public static final double MIN_HEIGHT = 0.45;
    public static final double SURFACE_MIN = 0.35;
    public static final double AXIS_BLEND = 0.6;
    public static final double VISIBILITY_TAU = 0.12;

    private BeaconLightMath() {
    }

    public static int atlasX(int x, int z) {
        return x + z * GRID;
    }

    public static int atlasY(int slot, int y) {
        return y + slot * GRID;
    }

    public static int cell(int x, int y, int z) {
        return (y * GRID + z) * GRID + x;
    }

    public static double beamK(double widthDegrees) {
        double w = Math.toRadians(Math.max(0.5, widthDegrees));
        return 2 / (w * w);
    }

    public static double spreadTan(double spreadDegrees) {
        return Math.tan(Math.toRadians(Math.max(1, Math.min(85, spreadDegrees))));
    }

    public static double[] beam(double[] u, double[] v, double angleRadians) {
        double c = Math.cos(angleRadians);
        double s = Math.sin(angleRadians);
        return new double[]{u[0] * c - v[0] * s, u[1] * c - v[1] * s, u[2] * c - v[2] * s};
    }

    public static double attenuation(double dist, double range) {
        double t = clamp01((dist - range * REACH_START) / (range - range * REACH_START));
        double smooth = t * t * (3 - 2 * t);
        return 1 / (1 + SPREAD_FALLOFF * dist * dist) * (1 - smooth);
    }

    public static double sweep(double cosTheta, double radial, double beamK) {
        double h = Math.max(Math.exp(-(1 - cosTheta) * beamK), Math.exp(-(1 + cosTheta) * beamK));
        double around = Math.min(1, Math.sqrt(2 / (Math.PI * beamK)));
        double t = clamp01(radial / AXIS_BLEND);
        return around + (h - around) * t * t * (3 - 2 * t);
    }

    public static double profile(double cosTheta, double radial, double height, double dist, double beamK, double spreadTan) {
        double h = sweep(cosTheta, radial, beamK);
        double tall = MIN_HEIGHT + dist * spreadTan;
        return h * Math.exp(-height * height / (tall * tall));
    }

    public static double surface(double facing) {
        return SURFACE_MIN + (1 - SURFACE_MIN) * facing;
    }

    public static double limit(double raw, double peak) {
        return raw / (1 + raw / peak);
    }

    public static double[] multiplier(double[] rgb, double strength, double peak) {
        double[] raw = {rgb[0] * strength, rgb[1] * strength, rgb[2] * strength};
        double top = Math.max(raw[0], Math.max(raw[1], raw[2]));
        if (top <= 0) return new double[]{1, 1, 1};
        double g = limit(top, peak);
        double coverage = g / peak;
        return new double[]{raw[0] * g / top + 1 - coverage, raw[1] * g / top + 1 - coverage, raw[2] * g / top + 1 - coverage};
    }

    public static float ease(float current, float target, double seconds) {
        if (seconds <= 0) return current;
        double k = 1 - Math.exp(-seconds / VISIBILITY_TAU);
        return (float) (current + (target - current) * k);
    }

    public static double floorBase(double scene, double coverage, double floor) {
        return scene + coverage * Math.max(floor - scene, 0);
    }

    public static double[] composed(double[] scene, double[] rgb, double strength, double peak, double floor) {
        double[] t = multiplier(rgb, strength, peak);
        double raw = Math.max(rgb[0], Math.max(rgb[1], rgb[2])) * strength;
        double coverage = raw <= 0 ? 0 : limit(raw, peak) / peak;
        double[] out = new double[3];
        for (int i = 0; i < 3; i++) out[i] = floorBase(scene[i], coverage, floor) * t[i];
        return out;
    }

    public static double shape(double ambient, double profile) {
        return ambient + (1 - ambient) * profile;
    }

    public static boolean occluded(boolean[] solid, double[] a, double[] b) {
        double dx = b[0] - a[0];
        double dy = b[1] - a[1];
        double dz = b[2] - a[2];
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1e-4) return false;
        double[] dir = {dx / len, dy / len, dz / len};
        int[] cell = {(int) Math.floor(a[0]), (int) Math.floor(a[1]), (int) Math.floor(a[2])};
        int[] end = {(int) Math.floor(b[0]), (int) Math.floor(b[1]), (int) Math.floor(b[2])};
        int[] step = new int[3];
        double[] delta = new double[3];
        double[] max = new double[3];
        for (int i = 0; i < 3; i++) {
            step[i] = dir[i] >= 0 ? 1 : -1;
            delta[i] = 1 / Math.max(Math.abs(dir[i]), MIN_DIRECTION);
            double next = cell[i] + (step[i] > 0 ? 1 : 0);
            max[i] = Math.abs(next - a[i]) * delta[i];
        }
        for (int i = 0; i < MAX_STEPS; i++) {
            if (same(cell, end)) return false;
            int axis;
            if (max[0] <= max[1] && max[0] <= max[2]) axis = 0;
            else if (max[1] <= max[2]) axis = 1;
            else axis = 2;
            if (max[axis] > len) return false;
            cell[axis] += step[axis];
            max[axis] += delta[axis];
            if (cell[0] < 0 || cell[1] < 0 || cell[2] < 0 || cell[0] >= GRID || cell[1] >= GRID || cell[2] >= GRID) return false;
            if (same(cell, end)) return false;
            if (solid[cell(cell[0], cell[1], cell[2])]) return true;
        }
        return false;
    }

    private static boolean same(int[] a, int[] b) {
        return a[0] == b[0] && a[1] == b[1] && a[2] == b[2];
    }

    public static void pack(float[] out, int slot, double[] posRel, float range, float[] rgb, float level, double[] beam,
                            double[] axis, boolean omni, double[] gridOriginRel, int faceBase) {
        int o = slot * STRIDE;
        for (int i = 0; i < STRIDE; i++) out[o + i] = 0;
        for (int i = 0; i < 3; i++) {
            out[o + POS + i] = (float) posRel[i];
            out[o + COLOR + i] = rgb[i];
            out[o + BEAM + i] = (float) beam[i];
            out[o + AXIS + i] = (float) axis[i];
            out[o + GRID_ORIGIN + i] = (float) gridOriginRel[i];
        }
        out[o + RANGE] = range;
        out[o + LEVEL] = level;
        out[o + OMNI] = omni ? 1 : 0;
        out[o + SLOT] = slot;
        out[o + FACE_BASE] = faceBase;
    }

    private static double clamp01(double v) {
        return Math.max(0, Math.min(1, v));
    }
}
