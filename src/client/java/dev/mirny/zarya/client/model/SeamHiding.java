package dev.mirny.zarya.client.model;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.CommandRoots;
import dev.mirny.zarya.mixin.client.KeyMappingAccessor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class SeamHiding {
    static final String KEY_CATEGORY = "key.categories.zarya_avatars";

    private SeamHiding() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onClientCommands(RegisterClientCommandsEvent event) {
        CommandRoots.remove(event.getDispatcher(), "figura", "cpmclient");
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(SeamHiding::moveKeys);
    }

    private static void moveKeys() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options == null) return;
        var order = KeyMappingAccessor.zarya$sortOrder();
        order.computeIfAbsent(KEY_CATEGORY, k -> order.values().stream().mapToInt(Integer::intValue).max().orElse(0) + 1);
        for (KeyMapping key : mc.options.keyMappings) {
            String category = key.getCategory();
            if (category.equals("figura") || category.equals("key.cpm.category")) ((KeyMappingAccessor) key).zarya$setCategory(KEY_CATEGORY);
        }
    }
}
