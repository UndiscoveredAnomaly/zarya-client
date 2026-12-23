package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record FollowSoundPayload(ResourceLocation sound, SoundSource source, float volume) implements CustomPacketPayload {
    public static final Type<FollowSoundPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "follow_sound"));

    public static final StreamCodec<FriendlyByteBuf, FollowSoundPayload> CODEC = StreamCodec.of(FollowSoundPayload::write, FollowSoundPayload::read);

    private static void write(FriendlyByteBuf buf, FollowSoundPayload p) {
        buf.writeResourceLocation(p.sound);
        buf.writeEnum(p.source);
        buf.writeFloat(p.volume);
    }

    private static FollowSoundPayload read(FriendlyByteBuf buf) {
        return new FollowSoundPayload(buf.readResourceLocation(), buf.readEnum(SoundSource.class), buf.readFloat());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(FollowSoundPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().followSound(payload.sound, payload.source, payload.volume));
    }
}
