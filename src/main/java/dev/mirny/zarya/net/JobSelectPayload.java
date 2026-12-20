package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record JobSelectPayload(String key) implements CustomPacketPayload {
    public static final Type<JobSelectPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "job_select"));

    public static final StreamCodec<FriendlyByteBuf, JobSelectPayload> CODEC = StreamCodec.of((buf, p) -> buf.writeUtf(p.key, 48), buf -> new JobSelectPayload(buf.readUtf(48)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(JobSelectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().jobSelect(payload, context));
    }
}
