package dev.mirny.zarya.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public record QpuFaceplateHit(BlockPos mount, int button) {
    public static QpuFaceplateHit resolve(LevelAccessor level, BlockPos clicked, BlockHitResult hit, Vec3 eye) {
        BlockState clickedState = level.getBlockState(clicked);
        if (clickedState.getBlock() instanceof QpuMountBlock) return null;
        Direction face;
        BlockPos at;
        if (clickedState.getBlock() instanceof QpuFaceplateBlock) {
            face = clickedState.getValue(QpuFaceplateBlock.FACING);
            at = QpuFaceplateBlock.findMount(level, clicked, face);
        } else {
            face = hit.getDirection();
            if (face.getAxis().isVertical()) return null;
            at = findBeside(level, clicked, face);
        }
        if (at == null) return null;
        Vec3 p = onPlane(hit.getLocation(), eye, face, at);
        double[] m = QpuFaceplate.toModel(at.getX(), at.getY(), at.getZ(), face.toYRot(), p.x, p.y, p.z);
        int button = QpuFaceplate.buttonAt(m[0], m[1]);
        return button < 0 ? null : new QpuFaceplateHit(at, button);
    }

    static Vec3 onPlane(Vec3 hit, Vec3 eye, Direction face, BlockPos mount) {
        boolean alongX = face.getAxis() == Direction.Axis.X;
        double plane = (alongX ? mount.getX() : mount.getZ()) + 0.5 + 0.5 * (alongX ? face.getStepX() : face.getStepZ());
        double from = alongX ? eye.x : eye.z;
        double span = (alongX ? hit.x : hit.z) - from;
        if (Math.abs(span) < 1e-6) return hit;
        double t = (plane - from) / span;
        if (t < 0 || t > 4) return hit;
        return eye.add(hit.subtract(eye).scale(t));
    }

    private static BlockPos findBeside(LevelAccessor level, BlockPos clicked, Direction face) {
        boolean alongX = face.getAxis() == Direction.Axis.X;
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) continue;
                BlockPos at = clicked.offset(alongX ? 0 : a, b, alongX ? a : 0);
                BlockState state = level.getBlockState(at);
                if (state.getBlock() instanceof QpuMountBlock && state.getValue(QpuMountBlock.FACING) == face) return at;
            }
        }
        return null;
    }
}
