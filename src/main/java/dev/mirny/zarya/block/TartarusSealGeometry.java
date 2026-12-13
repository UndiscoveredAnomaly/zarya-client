package dev.mirny.zarya.block;

import java.util.ArrayList;
import java.util.List;

public final class TartarusSealGeometry {
    public static final int WIDTH = 26;
    public static final int HEIGHT = 24;
    public static final int CONTROLLER_Z = 12;
    public static final double HOLE_CENTER_Y = 12.0;
    public static final double HOLE_CENTER_Z = 12.5;
    public static final double RIM_RADIUS = 10.0;
    public static final double DOOR_RADIUS = 10.5;

    private static final float[] DOOR_CENTER = {
            12.56F, 12.56F, 12.56F, 12.56F, 12.56F, 12.56F, 12.56F, 12.56F, 12.55F, 12.48F, 12.38F, 12.38F, 12.59F,
            13.44F, 14.93F, 17.06F, 19.31F, 21.52F, 23.67F, 25.83F, 27.66F, 28.96F, 29.95F, 30.64F, 30.88F};

    public record Cell(int z, int y) {
        public double dz() {
            return z - HOLE_CENTER_Z;
        }

        public double centerY() {
            return y + 0.5;
        }

        public boolean isPlug() {
            double dz = dz();
            double dy = centerY() - HOLE_CENTER_Y;
            return dz * dz + dy * dy < RIM_RADIUS * RIM_RADIUS;
        }
    }

    private static final List<Cell> ALL = new ArrayList<>();
    private static final List<Cell> PLUGS = new ArrayList<>();

    static {
        for (int z = 0; z < WIDTH; z++) {
            for (int y = 0; y < HEIGHT; y++) {
                Cell cell = new Cell(z, y);
                ALL.add(cell);
                if (cell.isPlug()) PLUGS.add(cell);
            }
        }
    }

    private TartarusSealGeometry() {
    }

    public static List<Cell> cells() {
        return ALL;
    }

    public static List<Cell> plugs() {
        return PLUGS;
    }

    public static double doorCenter(double position) {
        double scaled = Math.max(0, Math.min(1, position)) * (DOOR_CENTER.length - 1);
        int low = (int) Math.floor(scaled);
        int high = Math.min(DOOR_CENTER.length - 1, low + 1);
        return DOOR_CENTER[low] + (DOOR_CENTER[high] - DOOR_CENTER[low]) * (scaled - low);
    }

    public static boolean covered(Cell cell, double position) {
        double dy = cell.centerY() - doorCenter(position);
        double dz = cell.dz();
        return dz * dz + dy * dy < DOOR_RADIUS * DOOR_RADIUS;
    }
}
