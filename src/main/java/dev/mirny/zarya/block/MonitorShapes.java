package dev.mirny.zarya.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class MonitorShapes {
    private static final int SLICES = 4;
    private static final double BASE_DEPTH = 4;

    private static final VoxelShape[][] SHAPES = new VoxelShape[4][MonitorKind.ROWS];

    static {
        double tan = Math.tan(Math.toRadians(MonitorKind.TILT_DEGREES));
        for (int row = 0; row < MonitorKind.ROWS; row++) {
            for (int turn = 0; turn < 4; turn++) {
                VoxelShape shape = Shapes.empty();
                for (int k = 0; k < SLICES; k++) {
                    double y0 = k * 16.0 / SLICES;
                    double y1 = (k + 1) * 16.0 / SLICES;
                    double middle = row + (y0 + y1) / 32.0;
                    double depth = Math.min(16, BASE_DEPTH + 16 * middle * tan);
                    shape = Shapes.or(shape, turned(0, y0, 0, 16, y1, depth, turn));
                }
                SHAPES[turn][row] = shape.optimize();
            }
        }
    }

    private MonitorShapes() {
    }

    static VoxelShape turned(double x0, double y0, double z0, double x1, double y1, double z1, int turn) {
        for (int i = 0; i < turn; i++) {
            double nx0 = 16 - z1;
            double nx1 = 16 - z0;
            double nz0 = x0;
            double nz1 = x1;
            x0 = nx0;
            x1 = nx1;
            z0 = nz0;
            z1 = nz1;
        }
        return Block.box(x0, y0, z0, x1, y1, z1);
    }

    static VoxelShape of(Direction facing, int row) {
        int turn = switch (facing) {
            case SOUTH -> 0;
            case WEST -> 1;
            case NORTH -> 2;
            default -> 3;
        };
        return SHAPES[turn][Math.min(row, MonitorKind.ROWS - 1)];
    }
}
