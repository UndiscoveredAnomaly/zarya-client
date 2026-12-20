package dev.mirny.zarya.mixin.malisis;

import java.lang.reflect.Method;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "dev.mostlyharmless.malisisdoorsreborn.hbm.block.HbmVehicleDoorBlock", remap = false)
public abstract class HbmVehicleDoorCollisionMixin {

    @Shadow
    @Final
    public static IntegerProperty X_PART;

    @Shadow
    @Final
    public static IntegerProperty Y_PART;

    @Shadow
    protected abstract VoxelShape movingPanelShape(BlockState state, int localX, float progress);

    @Inject(
            method = "collisionShapeForPart(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"),
            cancellable = true,
            remap = false)
    private void zarya$fixEdgeCollision(BlockState state, BlockGetter level, BlockPos pos, CallbackInfoReturnable<VoxelShape> cir) {
        int localX = state.getValue(X_PART) - 3;
        int localY = state.getValue(Y_PART);
        boolean edge = localX == 3 || localX == -3;
        boolean top = localY == 5;
        if (!edge && !top) {
            return;
        }
        VoxelShape shape = movingPanelShape(state, localX, zarya$progress(level, pos, state));
        if (top) {
            shape = Shapes.or(shape, Shapes.box(0.0, 0.8125, 0.0, 1.0, 1.0, 1.0));
        }
        cir.setReturnValue(shape);
    }

    private static float zarya$progress(BlockGetter level, BlockPos pos, BlockState state) {
        Direction across = state.getValue(BlockStateProperties.HORIZONTAL_FACING).getCounterClockWise();
        int localX = state.getValue(X_PART) - 3;
        int localY = state.getValue(Y_PART);
        BlockPos rootPos = pos.relative(across, -localX).below(localY);
        BlockState root = level.getBlockState(rootPos);
        if (root == null || root.getBlock() != state.getBlock()) {
            return state.getValue(BlockStateProperties.OPEN) ? 1.0f : 0.0f;
        }
        BlockEntity blockEntity = level.getBlockEntity(rootPos);
        if (blockEntity != null) {
            try {
                Method getProgress = blockEntity.getClass().getMethod("getProgress", float.class);
                return ((Number) getProgress.invoke(blockEntity, 1.0f)).floatValue();
            } catch (ReflectiveOperationException ignored) {

            }
        }
        return root.getValue(BlockStateProperties.OPEN) ? 1.0f : 0.0f;
    }
}
