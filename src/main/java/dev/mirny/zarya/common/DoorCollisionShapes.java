package dev.mirny.zarya.common;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class DoorCollisionShapes {

    private DoorCollisionShapes() {
    }

    public static VoxelShape acrossBox(BlockState state, double partMin, double minAcross, double maxAcross) {
        double min = Math.max(0.0, Math.min(1.0, minAcross - partMin));
        double max = Math.max(0.0, Math.min(1.0, maxAcross - partMin));
        Direction across = state.getValue(BlockStateProperties.HORIZONTAL_FACING).getCounterClockWise();
        return switch (across) {
            case Direction.EAST -> Shapes.box(min, 0.0, 0.0, max, 1.0, 1.0);
            case Direction.WEST -> Shapes.box(1.0 - max, 0.0, 0.0, 1.0 - min, 1.0, 1.0);
            case Direction.SOUTH -> Shapes.box(0.0, 0.0, min, 1.0, 1.0, max);
            case Direction.NORTH -> Shapes.box(0.0, 0.0, 1.0 - max, 1.0, 1.0, 1.0 - min);
            default -> Shapes.empty();
        };
    }

    public static VoxelShape postStrip(BlockState state, int localX, double width) {
        double partMin = localX - 0.5;
        double partMax = localX + 0.5;
        if (localX < 0) {
            return acrossBox(state, partMin, partMin, partMin + width);
        }
        return acrossBox(state, partMin, partMax - width, partMax);
    }

    public static VoxelShape halfDepthBox(BlockState state, double y1, double y2) {
        return switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
            case Direction.NORTH -> Shapes.box(0.0, y1, 0.0, 1.0, y2, 0.5);
            case Direction.SOUTH -> Shapes.box(0.0, y1, 0.5, 1.0, y2, 1.0);
            case Direction.WEST -> Shapes.box(0.0, y1, 0.0, 0.5, y2, 1.0);
            case Direction.EAST -> Shapes.box(0.5, y1, 0.0, 1.0, y2, 1.0);
            default -> Shapes.empty();
        };
    }

    public static VoxelShape frameCorner(BlockState state, int xPart, double width) {
        boolean minSide = xPart == 2;
        return switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
            case Direction.NORTH -> minSide
                    ? Shapes.box(0.0, 0.0, 0.0, width, 1.0, 0.5)
                    : Shapes.box(1.0 - width, 0.0, 0.0, 1.0, 1.0, 0.5);
            case Direction.SOUTH -> minSide
                    ? Shapes.box(1.0 - width, 0.0, 0.5, 1.0, 1.0, 1.0)
                    : Shapes.box(0.0, 0.0, 0.5, width, 1.0, 1.0);
            case Direction.WEST -> minSide
                    ? Shapes.box(0.0, 0.0, 1.0 - width, 0.5, 1.0, 1.0)
                    : Shapes.box(0.0, 0.0, 0.0, 0.5, 1.0, width);
            case Direction.EAST -> minSide
                    ? Shapes.box(0.5, 0.0, 0.0, 1.0, 1.0, width)
                    : Shapes.box(0.5, 0.0, 1.0 - width, 1.0, 1.0, 1.0);
            default -> Shapes.empty();
        };
    }
}
