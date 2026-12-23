package dev.mirny.zarya.common;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface PryableDoor {
    BlockPos zarya$root(BlockPos pos, BlockState state);

    boolean zarya$handOpens(Level level, BlockPos root);

    void zarya$force(Level level, BlockPos root, Player player);

    void zarya$close(Level level, BlockPos root);
}
