package dev.mirny.zarya.mixin.malisis;

import dev.mirny.zarya.common.DoorCollisionShapes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "dev.mostlyharmless.malisisdoorsreborn.hbm.block.HbmRoundAirlockDoorBlock", remap = false)
public abstract class HbmRoundAirlockDoorCollisionMixin {

    @Shadow
    @Final
    public static IntegerProperty X_PART;

    @Shadow
    @Final
    public static IntegerProperty Y_PART;

    @Inject(
            method = "collisionShapeForPart(Lnet/minecraft/world/level/block/state/BlockState;F)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"),
            cancellable = true,
            remap = false)
    private void zarya$fixEdgeCollision(BlockState state, float progress, CallbackInfoReturnable<VoxelShape> cir) {
        int localX = state.getValue(X_PART) - 2;
        int localY = state.getValue(Y_PART);
        if (localX != -1 && localX != 2) {
            return;
        }
        if (localY < 0 || localY >= 4) {
            return;
        }
        double slide = Math.max(0.0, Math.min(1.0, progress)) * 1.5;
        double gapMin = 0.625 - slide;
        double gapMax = 0.375 + slide;
        if (gapMin >= gapMax) {
            cir.setReturnValue(Shapes.block());
            return;
        }
        VoxelShape shape = Shapes.empty();
        if (localY == 3) {
            shape = Shapes.or(shape, Shapes.box(0.0, 0.5, 0.0, 1.0, 1.0, 1.0));
        }
        double partMin = localX - 0.5;
        double partMax = localX + 0.5;
        double leftMax = Math.min(partMax, gapMin);
        if (leftMax > partMin) {
            shape = Shapes.or(shape, DoorCollisionShapes.acrossBox(state, partMin, partMin, leftMax));
        }
        double rightMin = Math.max(partMin, gapMax);
        if (rightMin < partMax) {
            shape = Shapes.or(shape, DoorCollisionShapes.acrossBox(state, partMin, rightMin, partMax));
        }
        cir.setReturnValue(shape);
    }
}
