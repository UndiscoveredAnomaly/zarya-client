package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SurgeryConsoleBlock extends DeskBlock {
    private static final int CHECK_TICKS = 5;
    private static final MapCodec<SurgeryConsoleBlock> CODEC = simpleCodec(SurgeryConsoleBlock::new);

    public SurgeryConsoleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(COL) == 0 && state.getValue(ROW) == 0 ? new SurgeryConsoleBE(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ZaryaMod.SURGERY_CONSOLE_BE.get(), (l, p, s, be) -> {
            if (l.getGameTime() % CHECK_TICKS == 0) ServerLogic.get().surgeryConsole(be);
        });
    }
}
