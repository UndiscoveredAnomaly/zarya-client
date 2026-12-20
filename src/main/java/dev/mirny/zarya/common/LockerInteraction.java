package dev.mirny.zarya.common;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.block.LockerBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = ZaryaMod.ID)
public final class LockerInteraction {
    private LockerInteraction() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().getBlockState(event.getPos()).getBlock() instanceof LockerBlock) event.setUseBlock(TriState.TRUE);
    }
}
