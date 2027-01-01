package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CorpseHotbarPayload(List<ItemStack> items) implements CustomPacketPayload {
    public static final Type<CorpseHotbarPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "corpse_hotbar"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CorpseHotbarPayload> CODEC =
            ItemStack.OPTIONAL_LIST_STREAM_CODEC.map(CorpseHotbarPayload::new, CorpseHotbarPayload::items);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CorpseHotbarPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().corpseHotbar(payload.items));
    }
}
