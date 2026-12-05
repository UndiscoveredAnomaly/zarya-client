package dev.mirny.zarya.block;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class GridShapes {
    private final GridFootprint footprint;
    private final Map<Long, VoxelShape> shapes = new HashMap<>();

    public GridShapes(GridFootprint footprint) {
        this.footprint = footprint;
    }

    public GridFootprint footprint() {
        return footprint;
    }

    public static int quarterTurns(Direction facing) {
        return MrsaFootprint.quarterTurns(facing.toYRot());
    }

    public BlockPos cellPos(BlockPos anchor, int quarter, int i, int j, int k) {
        int[] d = footprint.offset(quarter, i, j, k);
        return anchor.offset(d[0], d[1], d[2]);
    }

    public BlockPos anchorOf(BlockPos cell, int quarter, int i, int j, int k) {
        int[] d = footprint.offset(quarter, i, j, k);
        return cell.offset(-d[0], -d[1], -d[2]);
    }

    public VoxelShape of(int quarter, int i, int j, int k) {
        long key = ((long) i << 16) | ((long) j << 8) | k | ((long) (quarter & 3) << 32);
        return shapes.computeIfAbsent(key, kk -> {
            List<double[]> boxes = footprint.boxes(i, j, k);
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
}
