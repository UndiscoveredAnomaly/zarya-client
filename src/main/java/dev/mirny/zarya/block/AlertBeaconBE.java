package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class AlertBeaconBE extends BlockEntity {
    public AlertBeaconBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.ALERT_BEACON_BE.get(), pos, state);
    }
}
