package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.IdCardData;
import dev.mirny.zarya.item.IdCardItem;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class AccessClient {
    private AccessClient() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ZaryaMod.KEYCARD_READER_BE.get(), KeycardReaderRenderer::new);
        event.registerBlockEntityRenderer(ZaryaMod.INTERCOM_BE.get(), IntercomRenderer::new);
        event.registerBlockEntityRenderer(ZaryaMod.KEYCARD_AUTH_BE.get(), KeycardAuthRenderer::new);
        event.registerBlockEntityRenderer(ZaryaMod.COMMS_CONSOLE_BE.get(), CommsConsoleRenderer::new);
        event.registerBlockEntityRenderer(ZaryaMod.SURGERY_CONSOLE_BE.get(), SurgeryConsoleRenderer::new);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (var card : java.util.List.of(ZaryaMod.ID_CARD, ZaryaMod.ID_CARD_SILVER, ZaryaMod.ID_CARD_GOLD, ZaryaMod.ID_CARD_CENTCOM)) {
                ItemProperties.register(card.get(), ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "trim"),
                        (stack, level, entity, seed) -> {
                            IdCardData data = IdCardItem.data(stack);
                            return data.trimJob().map(job -> job.ordinal() + 1F)
                                    .or(() -> data.trimCentcom().map(job -> job.ordinal() + 1F)).orElse(0F);
                        });
            }
            var remotes = new java.util.ArrayList<>(ZaryaMod.DOOR_REMOTES.values());
            remotes.add(ZaryaMod.OMNI_DOOR_REMOTE);
            for (var remote : remotes) {
                ItemProperties.register(remote.get(), ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "mode"),
                        (stack, level, entity, seed) -> dev.mirny.zarya.item.DoorRemoteItem.mode(stack).modelIndex());
            }
        });
    }
}
