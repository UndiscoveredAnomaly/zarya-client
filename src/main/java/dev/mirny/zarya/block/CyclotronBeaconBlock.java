package dev.mirny.zarya.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;

public class CyclotronBeaconBlock extends AlertBeaconBlock {
    private static final MapCodec<CyclotronBeaconBlock> CODEC = simpleCodec(CyclotronBeaconBlock::new);

    public CyclotronBeaconBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
}
