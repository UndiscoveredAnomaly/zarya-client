package dev.mirny.zarya.block;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SynthShapes {
    public static final int CLOSED = 0;
    public static final int STAIRS = 1;
    public static final int OPEN = 2;

    static final int X_CELLS = 3;
    static final int Y_CELLS = 5;
    static final int Z_CELLS = 5;
    static final int ANCHOR_X = 1;
    static final int ANCHOR_Y = 0;
    static final int ANCHOR_Z = 3;

    private static final int STATIC = 0;
    private static final int DOOR = 1;
    private static final int TREAD = 2;
    private static final int CHIP = 3;

    private static final List<double[]> BOXES = new ArrayList<>();
    private static final List<int[]> CELLS = new ArrayList<>();
    private static final VoxelShape[][][][][] COLLISION = new VoxelShape[4][3][X_CELLS][Y_CELLS][Z_CELLS];
    private static final VoxelShape[][][][][] OUTLINE = new VoxelShape[4][3][X_CELLS][Y_CELLS][Z_CELLS];

    static {
        octagon(24, 0, 15);
        octagon(21.8, 15, 25.6);
        octagon(21.6, 66, 77);
        add(STATIC, -8.6, 25.6, 19.6, 8.6, 66, 20.8);
        add(STATIC, 19.6, 25.6, -8.6, 20.8, 66, 8.6);
        add(STATIC, -20.8, 25.6, -8.6, -19.6, 66, 8.6);
        add(DOOR, -8.6, 25.6, -20.8, 8.6, 66, -19.6);
        double v0 = 8.62, v1 = 20.8, step = (v1 - v0) / 4;
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                for (int i = 0; i < 4; i++) {
                    double ax = v0 + step * i, bx = v0 + step * (i + 1);
                    double az = v1 - step * (i + 1), bz = v1 - step * i;
                    add(STATIC, Math.min(sx * ax, sx * bx), 25.6, Math.min(sz * az, sz * bz), Math.max(sx * ax, sx * bx), 66,
                            Math.max(sz * az, sz * bz));
                }
            }
        }
        for (int i = 0; i < 6; i++) {
            double h = 26 - i * 26.0 / 6;
            double r0 = i == 0 ? 21.0 : 25.5 + (i - 1) * 4.6 + 0.6;
            double r1 = i == 0 ? 25.5 : r0 + 4.0;
            add(TREAD, -5, h - 0.7, -r1, 5, h, -r0);
        }
        add(CHIP, -6.5, 39.5, -6.5, 6.5, 52.2, 6.5);

        for (int x = 0; x < X_CELLS; x++) {
            for (int y = 0; y < Y_CELLS; y++) {
                for (int z = 0; z < Z_CELLS; z++) {
                    if (cellExists(x, y, z)) CELLS.add(new int[]{x, y, z});
                }
            }
        }
        for (int q = 0; q < 4; q++) {
            for (int mode = 0; mode < 3; mode++) {
                for (int[] c : CELLS) {
                    COLLISION[q][mode][c[0]][c[1]][c[2]] = build(q, mode, c[0], c[1], c[2], false);
                    OUTLINE[q][mode][c[0]][c[1]][c[2]] = build(q, mode, c[0], c[1], c[2], true);
                }
            }
        }
    }

    private SynthShapes() {
    }

    private static void octagon(double a, double y0, double y1) {
        double s = a * Math.tan(Math.PI / 8);
        double h = a * 0.7071;
        add(STATIC, -a, y0, -s, a, y1, s);
        add(STATIC, -s, y0, -a, s, y1, a);
        add(STATIC, -h, y0, -h, h, y1, h);
    }

    private static void add(int tag, double x0, double y0, double z0, double x1, double y1, double z1) {
        BOXES.add(new double[]{x0, y0, z0, x1, y1, z1, tag});
    }

    static boolean cellExists(int x, int y, int z) {
        if (z <= 1) return x == ANCHOR_X && y <= 1;
        return true;
    }

    public static List<int[]> cells() {
        return CELLS;
    }

    public static int quarter(Direction facing) {
        return switch (facing) {
            case SOUTH -> 2;
            case EAST -> 1;
            case WEST -> 3;
            default -> 0;
        };
    }

    public static double[] toWorld(double x, double z, int quarter) {
        return switch (quarter & 3) {
            case 1 -> new double[]{-z, x};
            case 2 -> new double[]{-x, -z};
            case 3 -> new double[]{z, -x};
            default -> new double[]{x, z};
        };
    }

    public static double[] toModel(double x, double z, int quarter) {
        return switch (quarter & 3) {
            case 1 -> new double[]{z, -x};
            case 2 -> new double[]{-x, -z};
            case 3 -> new double[]{-z, x};
            default -> new double[]{x, z};
        };
    }

    public static BlockPos cellPos(BlockPos anchor, int quarter, int x, int y, int z) {
        double[] d = toWorld(x - ANCHOR_X, z - ANCHOR_Z, quarter);
        return anchor.offset((int) Math.round(d[0]), y - ANCHOR_Y, (int) Math.round(d[1]));
    }

    public static BlockPos anchorOf(BlockPos pos, int quarter, int x, int y, int z) {
        double[] d = toWorld(x - ANCHOR_X, z - ANCHOR_Z, quarter);
        return pos.offset(-(int) Math.round(d[0]), -(y - ANCHOR_Y), -(int) Math.round(d[1]));
    }

    public static Vec3 toModel(BlockPos anchor, int quarter, Vec3 world) {
        double wx = (world.x - anchor.getX() - 0.5) * 16;
        double wz = (world.z - anchor.getZ() - 0.5) * 16;
        double[] m = toModel(wx, wz, quarter);
        return new Vec3(m[0], (world.y - anchor.getY()) * 16, m[1]);
    }

    public static Vec3 toWorld(BlockPos anchor, int quarter, double x, double y, double z) {
        double[] w = toWorld(x, z, quarter);
        return new Vec3(anchor.getX() + 0.5 + w[0] / 16, anchor.getY() + y / 16, anchor.getZ() + 0.5 + w[1] / 16);
    }

    public static boolean inChamber(Vec3 model) {
        return Math.abs(model.x) + Math.abs(model.z) * 0.414 < 21 && Math.abs(model.z) + Math.abs(model.x) * 0.414 < 21
                && Math.abs(model.x) < 19.6 && Math.abs(model.z) < 19.6 && model.y >= 24 && model.y < 66;
    }

    public static boolean onChip(Vec3 model) {
        return Math.abs(model.x) <= 7 && Math.abs(model.z) <= 7 && model.y >= 39 && model.y <= 53;
    }

    public static boolean onDoor(Vec3 model) {
        return model.z <= -18.5 && model.z >= -22 && Math.abs(model.x) <= 9 && model.y >= 25 && model.y <= 67;
    }

    public static int mode(double door) {
        return door >= 0.97 ? OPEN : door >= 0.4 ? STAIRS : CLOSED;
    }

    public static VoxelShape collision(int quarter, int mode, int x, int y, int z) {
        VoxelShape s = COLLISION[quarter & 3][Math.max(0, Math.min(2, mode))][x][y][z];
        return s == null ? Shapes.empty() : s;
    }

    public static VoxelShape outline(int quarter, int mode, int x, int y, int z) {
        VoxelShape s = OUTLINE[quarter & 3][Math.max(0, Math.min(2, mode))][x][y][z];
        return s == null ? Shapes.empty() : s;
    }

    private static VoxelShape build(int quarter, int mode, int cx, int cy, int cz, boolean outline) {
        double mx = (cx - ANCHOR_X) * 16 - 8;
        double my = (cy - ANCHOR_Y) * 16;
        double mz = (cz - ANCHOR_Z) * 16 - 8;
        VoxelShape shape = Shapes.empty();
        for (double[] b : BOXES) {
            int tag = (int) b[6];
            if (tag == DOOR && mode == OPEN) continue;
            if (tag == TREAD && mode == CLOSED) continue;
            if (tag == CHIP && !outline) continue;
            double x0 = Math.max(b[0], mx), y0 = Math.max(b[1], my), z0 = Math.max(b[2], mz);
            double x1 = Math.min(b[3], mx + 16), y1 = Math.min(b[4], my + 16), z1 = Math.min(b[5], mz + 16);
            if (x1 - x0 < 0.05 || y1 - y0 < 0.05 || z1 - z0 < 0.05) continue;
            double[] a = toWorld(x0 - mx - 8, z0 - mz - 8, quarter);
            double[] c = toWorld(x1 - mx - 8, z1 - mz - 8, quarter);
            shape = Shapes.or(shape, net.minecraft.world.level.block.Block.box(
                    Math.min(a[0], c[0]) + 8, y0 - my, Math.min(a[1], c[1]) + 8,
                    Math.max(a[0], c[0]) + 8, y1 - my, Math.max(a[1], c[1]) + 8));
        }
        return shape.optimize();
    }
}
