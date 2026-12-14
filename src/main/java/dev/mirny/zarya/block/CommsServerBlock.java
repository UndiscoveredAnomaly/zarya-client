package dev.mirny.zarya.block;

import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.common.chat.RadioChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class CommsServerBlock extends Block {
    private final RadioChannel channel;

    public CommsServerBlock(Properties properties, RadioChannel channel) {
        super(properties);
        this.channel = channel;
    }

    public RadioChannel channel() {
        return channel;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) ServerLogic.get().commsServerToggle(level, player, channel);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
