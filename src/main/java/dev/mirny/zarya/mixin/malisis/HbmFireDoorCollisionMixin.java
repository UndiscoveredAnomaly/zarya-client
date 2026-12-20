package dev.mirny.zarya.mixin.malisis;

import dev.mirny.zarya.common.DoorCollisionShapes;
import net.minecraft.world.level.block.Block;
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

@Mixin(targets = "dev.mostlyharmless.malisisdoorsreborn.hbm.block.HbmFireDoorBlock", remap = false)
public abstract class HbmFireDoorCollisionMixin {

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
        if (localX != -2 && localX != 1) {
            return;
        }
        VoxelShape shape = DoorCollisionShapes.postStrip(state, localX, 0.25);
        if (localY == 2) {
            shape = Shapes.or(shape, Block.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0));
        }
        double raise = Math.max(0.0, Math.min(1.0, progress)) * 2.75;
        double minY = Math.max(0.0, raise - localY);
        if (minY < 1.0) {
            shape = Shapes.or(shape, Shapes.box(0.0, minY, 0.0, 1.0, 1.0, 1.0));
        }
        cir.setReturnValue(shape);
    }
}
