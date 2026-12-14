package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.Department;
import dev.mirny.zarya.access.IdCardData;
import dev.mirny.zarya.block.KeycardReaderBlock;
import dev.mirny.zarya.item.IdCardItem;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class AccessClient {
    private AccessClient() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ZaryaMod.KEYCARD_READER_BE.get(), KeycardReaderRenderer::new);
        event.registerBlockEntityRenderer(ZaryaMod.INTERCOM_BE.get(), IntercomRenderer::new);
    }

    @SubscribeEvent
    public static void blockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> tint == 0 ? 0xFF000000 | state.getValue(KeycardReaderBlock.DEPARTMENT).rgb() : -1,
                ZaryaMod.KEYCARD_READER.get());
    }

    @SubscribeEvent
    public static void itemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tint) -> tint == 0 ? 0xFF000000 | Department.NONE.rgb() : -1, ZaryaMod.KEYCARD_READER_ITEM.get());
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(ZaryaMod.ID_CARD.get(),
                ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "trim"), (stack, level, entity, seed) -> {
                    IdCardData data = IdCardItem.data(stack);
                    return data.trimJob().map(job -> job.ordinal() + 1F).orElse(0F);
                }));
    }
}
