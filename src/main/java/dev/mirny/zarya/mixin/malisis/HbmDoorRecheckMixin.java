package dev.mirny.zarya.mixin.malisis;

import dev.mirny.zarya.common.MovingDoor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = {
        "dev.mostlyharmless.malisisdoorsreborn.hbm.blockentity.HbmCargoDoorBlockEntity",
        "dev.mostlyharmless.malisisdoorsreborn.hbm.blockentity.HbmFireDoorBlockEntity",
        "dev.mostlyharmless.malisisdoorsreborn.hbm.blockentity.HbmQeContainmentDoorBlockEntity",
        "dev.mostlyharmless.malisisdoorsreborn.hbm.blockentity.HbmQeSlidingDoorBlockEntity",
        "dev.mostlyharmless.malisisdoorsreborn.hbm.blockentity.HbmRoundAirlockDoorBlockEntity",
        "dev.mostlyharmless.malisisdoorsreborn.hbm.blockentity.HbmSecureAccessDoorBlockEntity",
        "dev.mostlyharmless.malisisdoorsreborn.hbm.blockentity.HbmSlidingBlastDoorBlockEntity",
        "dev.mostlyharmless.malisisdoorsreborn.hbm.blockentity.HbmSlidingSealDoorBlockEntity",
        "dev.mostlyharmless.malisisdoorsreborn.hbm.blockentity.HbmVaultDoorBlockEntity",
        "dev.mostlyharmless.malisisdoorsreborn.hbm.blockentity.HbmVehicleDoorBlockEntity",
        "dev.mostlyharmless.malisisdoorsreborn.hbm.blockentity.HbmWaterDoorBlockEntity"
}, remap = false)
public abstract class HbmDoorRecheckMixin implements MovingDoor {

    @Unique
    private boolean zarya$wasMoving;

    @Inject(method = "tickServer", at = @At("HEAD"), remap = false)
    private static void zarya$rememberMoving(Level level, BlockPos pos, BlockState state, @Coerce Object door, CallbackInfo ci) {
        ((HbmDoorRecheckMixin) door).zarya$wasMoving = zarya$moving(state, door);
    }

    @Inject(method = "tickServer", at = @At("RETURN"), remap = false)
    private static void zarya$recheckSignal(Level level, BlockPos pos, BlockState state, @Coerce Object door, CallbackInfo ci) {
        if (((HbmDoorRecheckMixin) door).zarya$wasMoving && !zarya$moving(state, door)) {
            level.neighborChanged(pos, Blocks.AIR, pos.below());
        }
    }

    @Unique
    private static boolean zarya$moving(BlockState state, Object door) {
        return state.hasProperty(BlockStateProperties.OPEN)
                && ((MovingDoor) door).isMoving(state.getValue(BlockStateProperties.OPEN));
    }
}
