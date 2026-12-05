package dev.mirny.zarya.block;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class MrsaShapes {
    public static final int WIDTH = MrsaFootprint.WIDTH;
    public static final int HEIGHT = MrsaFootprint.HEIGHT;
    public static final int DEPTH = MrsaFootprint.DEPTH;
    public static final int ANCHOR_I = MrsaFootprint.ANCHOR_I;
    public static final int ANCHOR_J = MrsaFootprint.ANCHOR_J;
    public static final int ANCHOR_K = MrsaFootprint.ANCHOR_K;

    private static final Map<Long, VoxelShape> SHAPES = new HashMap<>();

    private MrsaShapes() {
    }

    public static List<int[]> cells() {
        return MrsaFootprint.cells();
    }

    public static int quarterTurns(Direction facing) {
        return MrsaFootprint.quarterTurns(facing.toYRot());
    }

    public static BlockPos cellPos(BlockPos anchor, int quarter, int i, int j, int k) {
        int[] d = MrsaFootprint.offset(quarter, i, j, k);
        return anchor.offset(d[0], d[1], d[2]);
    }

    public static BlockPos anchorOf(BlockPos cell, int quarter, int i, int j, int k) {
        int[] d = MrsaFootprint.offset(quarter, i, j, k);
        return cell.offset(-d[0], -d[1], -d[2]);
    }

    public static VoxelShape of(int quarter, int i, int j, int k) {
        long key = ((long) i << 16) | ((long) j << 8) | k | ((long) (quarter & 3) << 32);
        return SHAPES.computeIfAbsent(key, kk -> {
            List<double[]> boxes = MrsaFootprint.boxes(i, j, k);
            if (boxes == null) return Shapes.empty();
            VoxelShape shape = Shapes.empty();
            for (double[] b : boxes) {
                double[] a = MrsaFootprint.turn(b[0] - 8, b[2] - 8, quarter);
                double[] c = MrsaFootprint.turn(b[3] - 8, b[5] - 8, quarter);
                shape = Shapes.or(shape, Shapes.box(Math.min(a[0], c[0]) / 16 + 0.5, b[1] / 16, Math.min(a[1], c[1]) / 16 + 0.5,
                        Math.max(a[0], c[0]) / 16 + 0.5, b[4] / 16, Math.max(a[1], c[1]) / 16 + 0.5));
            }
            return shape.optimize();
        });
    }

    public static Vec3 toModel(BlockPos anchor, int quarter, Vec3 world) {
        double[] m = MrsaFootprint.toModel(quarter, world.x - (anchor.getX() + 0.5), world.y - (anchor.getY() + 0.5),
                world.z - (anchor.getZ() + 0.5));
        return new Vec3(m[0], m[1], m[2]);
    }

    public static boolean overHatch(Vec3 model) {
        return MrsaFootprint.overHatch(model.x, model.y, model.z);
    }
}
