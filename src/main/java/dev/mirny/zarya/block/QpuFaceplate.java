package dev.mirny.zarya.block;

public final class QpuFaceplate {
    public static final int N = 20;
    public static final int HOLE = 12;
    public static final double PITCH = 1.55;
    public static final double BORDER = 0.5;
    public static final double EDGE = 24;

    private static final int LO = (N - HOLE) / 2;
    private static final int HI = LO + HOLE;
    private static final int[][] INDEX = new int[N][N];
    private static final int[][] CELL = new int[QpuSwap.BUTTONS][];

    static {
        int n = 0;
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                if (r >= LO && r < HI && c >= LO && c < HI) {
                    INDEX[r][c] = -1;
                    continue;
                }
                INDEX[r][c] = n;
                CELL[n] = new int[]{r, c};
                n++;
            }
        }
    }

    private QpuFaceplate() {
    }

    public static int buttonAt(double mx, double my) {
        int c = cell((EDGE - BORDER - mx) / PITCH);
        int r = cell((EDGE - BORDER - my) / PITCH);
        if (r < 0 || c < 0) return -1;
        return INDEX[r][c];
    }

    private static int cell(double f) {
        if (f < -BORDER / PITCH || f >= N + BORDER / PITCH) return -1;
        return (int) Math.max(0, Math.min(N - 1, Math.floor(f)));
    }

    public static double[] centre(int button) {
        int[] rc = CELL[button];
        return new double[]{EDGE - BORDER - (rc[1] + 0.5) * PITCH, EDGE - BORDER - (rc[0] + 0.5) * PITCH};
    }

    public static double[] toModel(double originX, double originY, double originZ, float facingYRot, double wx, double wy, double wz) {
        double a = Math.toRadians(180.0 - facingYRot);
        double x = wx - (originX + 0.5);
        double y = wy - (originY + 0.5);
        double z = wz - (originZ + 0.5);
        double lx = x * Math.cos(a) - z * Math.sin(a);
        double lz = x * Math.sin(a) + z * Math.cos(a);
        return new double[]{lx * 16 + 8, y * 16 + 8, lz * 16 + 8};
    }

    public static int[][] ringOffsets(int stepX, int stepZ) {
        boolean alongZ = stepZ != 0;
        int[][] out = new int[8][];
        int n = 0;
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) continue;
                out[n++] = new int[]{stepX + (alongZ ? a : 0), b, stepZ + (alongZ ? 0 : a)};
            }
        }
        return out;
    }
}
