package dev.mirny.zarya.block;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MachineShape {
    public final int width;
    public final int height;
    public final int depth;
    public final int anchorI;
    public final int anchorK;
    private final double[][] cells;
    private final double[][] more;
    private final Map<String, double[]> parts = new LinkedHashMap<>();
    private final Map<String, double[]> pivots = new HashMap<>();
    private final Map<String, double[]> points = new LinkedHashMap<>();

    public static MachineShape load(String id) {
        String resource = "/data/zarya/machines/" + id + ".cells";
        List<String> lines = new ArrayList<>();
        try (InputStream in = MachineShape.class.getResourceAsStream(resource)) {
            if (in == null) throw new IllegalStateException("Missing " + resource);
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line = r.readLine(); line != null; line = r.readLine()) lines.add(line);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + resource, e);
        }
        return parse(lines);
    }

    static MachineShape parse(List<String> lines) {
        String[] size = lines.getFirst().trim().split("\\s+");
        return new MachineShape(Integer.parseInt(size[1]), Integer.parseInt(size[2]), Integer.parseInt(size[3]), lines);
    }

    private MachineShape(int width, int height, int depth, List<String> lines) {
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.cells = new double[width * height * depth][];
        this.more = new double[width * height * depth][];
        for (String line : lines) {
            String[] f = line.trim().split("\\s+");
            switch (f[0]) {
                case "cell" -> {
                    double[] box = new double[6];
                    for (int n = 0; n < 6; n++) box[n] = Double.parseDouble(f[4 + n]);
                    cells[index(Integer.parseInt(f[1]), Integer.parseInt(f[2]), Integer.parseInt(f[3]))] = box;
                }
                case "also" -> {
                    double[] box = new double[6];
                    for (int n = 0; n < 6; n++) box[n] = Double.parseDouble(f[4 + n]);
                    more[index(Integer.parseInt(f[1]), Integer.parseInt(f[2]), Integer.parseInt(f[3]))] = box;
                }
                case "part" -> parts.put(f[1], numbers(f, 6));
                case "pivot" -> pivots.put(f[1], numbers(f, 3));
                case "point" -> points.put(f[1], numbers(f, 3));
                default -> {
                }
            }
        }
        int bestI = -1;
        int bestK = Integer.MAX_VALUE;
        double middle = (width - 1) / 2.0;
        for (int i = 0; i < width; i++) {
            for (int k = 0; k < depth; k++) {
                if (cells[index(i, 0, k)] == null) continue;
                if (k < bestK || k == bestK && Math.abs(i - middle) < Math.abs(bestI - middle)) {
                    bestI = i;
                    bestK = k;
                }
            }
        }
        if (bestI < 0) throw new IllegalStateException("A machine with nothing on the ground");
        this.anchorI = bestI;
        this.anchorK = bestK;
    }

    private static double[] numbers(String[] f, int count) {
        double[] out = new double[count];
        for (int n = 0; n < count; n++) out[n] = Double.parseDouble(f[2 + n]);
        return out;
    }

    public int size() {
        return cells.length;
    }

    public int index(int i, int j, int k) {
        return (j * depth + k) * width + i;
    }

    public int anchor() {
        return index(anchorI, 0, anchorK);
    }

    public int i(int cell) {
        return cell % width;
    }

    public int j(int cell) {
        return cell / (width * depth);
    }

    public int k(int cell) {
        return cell / width % depth;
    }

    public double[] box(int cell) {
        return cells[cell];
    }

    public double[] also(int cell) {
        return more[cell];
    }

    public double[] part(String name) {
        return parts.get(name);
    }

    public double[] pivot(String name) {
        return pivots.get(name);
    }

    public Map<String, double[]> points() {
        return points;
    }

    public int[] offset(int cell, int quarter) {
        int[] d = MrsaFootprint.turn(i(cell) - anchorI, k(cell) - anchorK, quarter);
        return new int[]{d[0], j(cell), d[1]};
    }

    private static double[] turned(double x, double z, int quarter) {
        return switch (quarter & 3) {
            case 0 -> new double[]{x, z};
            case 1 -> new double[]{z, -x};
            case 2 -> new double[]{-x, -z};
            default -> new double[]{-z, x};
        };
    }

    public double[] toWorld(double x, double y, double z, int quarter) {
        double[] d = turned((x - anchorI * 16 - 8) / 16, (z - anchorK * 16 - 8) / 16, quarter);
        return new double[]{d[0] + 0.5, y / 16, d[1] + 0.5};
    }

    public double[] toModel(double x, double y, double z, int quarter) {
        double[] d = turned(x - 0.5, z - 0.5, 4 - (quarter & 3));
        return new double[]{d[0] * 16 + anchorI * 16 + 8, y * 16, d[1] * 16 + anchorK * 16 + 8};
    }

    public double[] direction(double x, double y, double z, int quarter) {
        double[] d = turned(x, z, 4 - (quarter & 3));
        return new double[]{d[0], y, d[1]};
    }
}
