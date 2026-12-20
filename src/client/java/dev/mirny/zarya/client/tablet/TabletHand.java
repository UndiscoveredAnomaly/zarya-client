package dev.mirny.zarya.client.tablet;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.item.TabletItem;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class TabletHand {
    private TabletHand() {
    }

    @SubscribeEvent
    public static void hide(RenderHandEvent event) {
        if (Minecraft.getInstance().screen instanceof TabletScreen && event.getItemStack().getItem() instanceof TabletItem) event.setCanceled(true);
    }
}
