package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;

public class AlertBeaconOffsetBlock extends AlertBeaconBlock {
    private static final MapCodec<AlertBeaconOffsetBlock> CODEC = simpleCodec(AlertBeaconOffsetBlock::new);

    public AlertBeaconOffsetBlock(Properties properties) {
        super(properties, OUTSET);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
}
