package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.common.chat.ChatLineLimits;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ChatLinePayload(int category, int channel, String speaker, String tag, String text, boolean loud)
        implements CustomPacketPayload {
    public static final Type<ChatLinePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "chat_line"));
    public static final StreamCodec<FriendlyByteBuf, ChatLinePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ChatLinePayload::category,
            ByteBufCodecs.VAR_INT, ChatLinePayload::channel,
            ByteBufCodecs.stringUtf8(ChatLineLimits.SPEAKER), ChatLinePayload::speaker,
            ByteBufCodecs.stringUtf8(ChatLineLimits.TAG), ChatLinePayload::tag,
            ByteBufCodecs.stringUtf8(ChatLineLimits.TEXT), ChatLinePayload::text,
            ByteBufCodecs.BOOL, ChatLinePayload::loud,
            ChatLinePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ChatLinePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().chatLine(payload.category, payload.channel, payload.speaker, payload.tag, payload.text, payload.loud));
    }
}
