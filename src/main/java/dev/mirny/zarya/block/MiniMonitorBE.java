package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MiniMonitorBE extends BlockEntity {
    private static final Set<MiniMonitorBE> CREW_MONITORS = ConcurrentHashMap.newKeySet();

    public MiniMonitorBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.MINI_MONITOR_BE.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide && variant().content() == MiniMonitorContent.CREW) CREW_MONITORS.add(this);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        CREW_MONITORS.remove(this);
    }

    public static Set<MiniMonitorBE> crewMonitors() {
        return CREW_MONITORS;
    }

    public MiniMonitorVariant variant() {
        return ((MiniMonitorBlock) getBlockState().getBlock()).variant();
    }
}
