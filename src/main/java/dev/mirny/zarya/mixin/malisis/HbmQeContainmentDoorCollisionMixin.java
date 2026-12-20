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

@Mixin(targets = "dev.mostlyharmless.malisisdoorsreborn.hbm.block.HbmQeContainmentDoorBlock", remap = false)
public abstract class HbmQeContainmentDoorCollisionMixin {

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
        int xPart = state.getValue(X_PART);
        int localY = state.getValue(Y_PART);
        if (xPart != 0 && xPart != 2) {
            return;
        }
        VoxelShape shape = DoorCollisionShapes.frameCorner(state, xPart, 0.25);
        if (localY == 2) {
            shape = Shapes.or(shape, DoorCollisionShapes.halfDepthBox(state, 0.25, 1.0));
        }
        double raise = Math.max(0.0, Math.min(1.0, progress)) * 2.25;
        double minY = Math.max(0.0, raise - localY);
        if (minY < 1.0) {
            shape = Shapes.or(shape, DoorCollisionShapes.halfDepthBox(state, minY, 1.0));
        }
        cir.setReturnValue(shape);
    }
}
