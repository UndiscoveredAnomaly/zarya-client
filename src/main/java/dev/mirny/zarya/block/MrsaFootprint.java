package dev.mirny.zarya.block;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class MrsaFootprint {
    public static final int WIDTH = 7;
    public static final int HEIGHT = 7;
    public static final int DEPTH = 3;
    public static final int ANCHOR_I = 3;
    public static final int ANCHOR_J = 3;
    public static final int ANCHOR_K = 2;

    private static final double MIN_VOLUME = 0.05;
    private static final List<double[]>[][][] LOCAL = newGrid();
    private static final List<int[]> CELLS = new ArrayList<>();

    @SuppressWarnings("unchecked")
    private static List<double[]>[][][] newGrid() {
        return (List<double[]>[][][]) new List[WIDTH][HEIGHT][DEPTH];
    }

    static {
        List<double[]> boxes = readBoxes();
        for (int i = 0; i < WIDTH; i++) {
            for (int j = 0; j < HEIGHT; j++) {
                for (int k = 0; k < DEPTH; k++) {
                    List<double[]> clipped = new ArrayList<>();
                    for (double[] b : boxes) {
                        double x0 = Math.max(b[0], i * 16), y0 = Math.max(b[1], j * 16), z0 = Math.max(b[2], k * 16);
                        double x1 = Math.min(b[3], i * 16 + 16), y1 = Math.min(b[4], j * 16 + 16), z1 = Math.min(b[5], k * 16 + 16);
                        if (x1 > x0 && y1 > y0 && z1 > z0 && (x1 - x0) * (y1 - y0) * (z1 - z0) > MIN_VOLUME) {
                            clipped.add(new double[]{x0 - i * 16, y0 - j * 16, z0 - k * 16, x1 - i * 16, y1 - j * 16, z1 - k * 16});
                        }
                    }
                    if (!clipped.isEmpty()) {
                        LOCAL[i][j][k] = clipped;
                        CELLS.add(new int[]{i, j, k});
                    }
                }
            }
        }
        if (LOCAL[ANCHOR_I][ANCHOR_J][ANCHOR_K] == null) throw new IllegalStateException("The MRSA array has no anchor cell");
    }

    private MrsaFootprint() {
    }

    private static List<double[]> readBoxes() {
        List<double[]> out = new ArrayList<>();
        try (InputStream in = MrsaFootprint.class.getResourceAsStream("/data/zarya/mrsa/array_boxes.txt")) {
            if (in == null) throw new IllegalStateException("Missing data/zarya/mrsa/array_boxes.txt");
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line = r.readLine(); line != null; line = r.readLine()) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("\\s+");
                double[] b = new double[6];
                for (int n = 0; n < 6; n++) b[n] = Double.parseDouble(p[n]);
                out.add(b);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the MRSA array boxes", e);
        }
        return out;
    }

    public static List<int[]> cells() {
        return CELLS;
    }

    public static boolean has(int i, int j, int k) {
        return i >= 0 && i < WIDTH && j >= 0 && j < HEIGHT && k >= 0 && k < DEPTH && LOCAL[i][j][k] != null;
    }

    public static List<double[]> boxes(int i, int j, int k) {
        return has(i, j, k) ? LOCAL[i][j][k] : null;
    }

    public static int quarterTurns(float yRot) {
        int degrees = Math.round(180F - yRot);
        return ((degrees / 90) % 4 + 4) % 4;
    }

    public static int[] turn(int x, int z, int quarter) {
        return switch (quarter & 3) {
            case 0 -> new int[]{x, z};
            case 1 -> new int[]{z, -x};
            case 2 -> new int[]{-x, -z};
            default -> new int[]{-z, x};
        };
    }

    public static double[] turn(double x, double z, int quarter) {
        return switch (quarter & 3) {
            case 0 -> new double[]{x, z};
            case 1 -> new double[]{z, -x};
            case 2 -> new double[]{-x, -z};
            default -> new double[]{-z, x};
        };
    }

    public static int[] offset(int quarter, int i, int j, int k) {
        int[] d = turn(i - ANCHOR_I, k - ANCHOR_K, quarter);
        return new int[]{d[0], j - ANCHOR_J, d[1]};
    }

    public static double[] toModel(int quarter, double x, double y, double z) {
        double[] p = turn(x, z, (4 - (quarter & 3)) & 3);
        return new double[]{(p[0] + ANCHOR_I + 0.5) * 16, (y + ANCHOR_J + 0.5) * 16, (p[1] + ANCHOR_K + 0.5) * 16};
    }

    public static boolean overHatch(double x, double y, double z) {
        return x >= 44 && x <= 68 && z >= 37 && z <= 48 && y >= 76 && y <= 82;
    }
}
