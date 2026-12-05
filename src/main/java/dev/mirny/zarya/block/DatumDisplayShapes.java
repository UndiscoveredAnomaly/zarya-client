package dev.mirny.zarya.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class DatumDisplayShapes {
    private static final int SLICES = 4;
    private static final double BASE_DEPTH = 4;
    private static final double SLAB = DatumDisplayVariant.SLAB * 16;

    private static final VoxelShape[][][] SHAPES =
            new VoxelShape[DatumDisplayVariant.values().length][4][DatumDisplayVariant.MAX_ROWS];

    static {
        double tan = Math.tan(Math.toRadians(DatumDisplayVariant.TILT_DEGREES));
        for (DatumDisplayVariant variant : DatumDisplayVariant.values()) {
            if (variant.centered()) continue;
            for (int row = 0; row < variant.rows(); row++) {
                for (int turn = 0; turn < 4; turn++) {
                    VoxelShape shape = Shapes.empty();
                    if (variant.tilted()) {
                        for (int k = 0; k < SLICES; k++) {
                            double y0 = k * 16.0 / SLICES;
                            double y1 = (k + 1) * 16.0 / SLICES;
                            double middle = row + (y0 + y1) / 32.0;
                            double depth = Math.min(16, BASE_DEPTH + 16 * middle * tan);
                            shape = Shapes.or(shape, MonitorShapes.turned(0, y0, 0, 16, y1, depth, turn));
                        }
                    } else {
                        double z0 = variant.offset() ? 16 - SLAB : 0;
                        shape = MonitorShapes.turned(0, 0, z0, 16, 16, z0 + SLAB, turn);
                    }
                    SHAPES[variant.ordinal()][turn][row] = shape.optimize();
                }
            }
        }
    }

    private DatumDisplayShapes() {
    }

    static VoxelShape of(DatumDisplayVariant variant, Direction facing, int row) {
        if (variant.centered()) return PlateShapes.of(facing);
        int turn = switch (facing) {
            case SOUTH -> 0;
            case WEST -> 1;
            case NORTH -> 2;
            default -> 3;
        };
        return SHAPES[variant.ordinal()][turn][Math.min(row, variant.rows() - 1)];
    }
}
