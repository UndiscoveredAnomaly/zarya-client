package dev.mirny.zarya.block;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class GridFootprint {
    private static final double MIN_VOLUME = 0.05;

    public final int width;
    public final int height;
    public final int depth;
    public final int anchorI;
    public final int anchorJ;
    public final int anchorK;
    private final List<double[]>[][][] local;
    private final List<int[]> cells = new ArrayList<>();

    @SuppressWarnings("unchecked")
    public GridFootprint(String resource, int width, int height, int depth, int anchorI, int anchorJ, int anchorK, boolean mirrorY) {
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.anchorI = anchorI;
        this.anchorJ = anchorJ;
        this.anchorK = anchorK;
        local = (List<double[]>[][][]) new List[width][height][depth];
        List<double[]> boxes = readBoxes(resource);
        if (mirrorY) {
            List<double[]> flipped = new ArrayList<>();
            for (double[] b : boxes) flipped.add(new double[]{b[0], height * 16 - b[4], b[2], b[3], height * 16 - b[1], b[5]});
            boxes = flipped;
        }
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                for (int k = 0; k < depth; k++) {
                    List<double[]> clipped = new ArrayList<>();
                    for (double[] b : boxes) {
                        double x0 = Math.max(b[0], i * 16), y0 = Math.max(b[1], j * 16), z0 = Math.max(b[2], k * 16);
                        double x1 = Math.min(b[3], i * 16 + 16), y1 = Math.min(b[4], j * 16 + 16), z1 = Math.min(b[5], k * 16 + 16);
                        if (x1 > x0 && y1 > y0 && z1 > z0 && (x1 - x0) * (y1 - y0) * (z1 - z0) > MIN_VOLUME) {
                            clipped.add(new double[]{x0 - i * 16, y0 - j * 16, z0 - k * 16, x1 - i * 16, y1 - j * 16, z1 - k * 16});
                        }
                    }
                    if (!clipped.isEmpty()) {
                        local[i][j][k] = clipped;
                        cells.add(new int[]{i, j, k});
                    }
                }
            }
        }
        if (local[anchorI][anchorJ][anchorK] == null) throw new IllegalStateException("The footprint " + resource + " has no anchor cell");
    }

    private static List<double[]> readBoxes(String resource) {
        List<double[]> out = new ArrayList<>();
        try (InputStream in = GridFootprint.class.getResourceAsStream(resource)) {
            if (in == null) throw new IllegalStateException("Missing " + resource);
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
            throw new IllegalStateException("Cannot read " + resource, e);
        }
        return out;
    }

    public List<int[]> cells() {
        return cells;
    }

    public boolean has(int i, int j, int k) {
        return i >= 0 && i < width && j >= 0 && j < height && k >= 0 && k < depth && local[i][j][k] != null;
    }

    public List<double[]> boxes(int i, int j, int k) {
        return has(i, j, k) ? local[i][j][k] : null;
    }

    public boolean isAnchor(int i, int j, int k) {
        return i == anchorI && j == anchorJ && k == anchorK;
    }

    public int[] offset(int quarter, int i, int j, int k) {
        int[] d = MrsaFootprint.turn(i - anchorI, k - anchorK, quarter);
        return new int[]{d[0], j - anchorJ, d[1]};
    }
}
