package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.block.QpuFaceplateHit;
import net.minecraft.world.InteractionResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class QpuFaceplateSwing {
    private QpuFaceplateSwing() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().isClientSide()) return;
        if (QpuFaceplateHit.resolve(event.getLevel(), event.getPos(), event.getHitVec(), event.getEntity().getEyePosition()) == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }
}
