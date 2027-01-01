package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CharacterActionPayload(Action action, int slot, String name, int age, String pronouns, String description,
                                     String model, boolean feminine) implements CustomPacketPayload {
    public enum Action { REFRESH, SELECT, SAVE, DELETE }

    public static final Type<CharacterActionPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "character_action"));

    public static final StreamCodec<FriendlyByteBuf, CharacterActionPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeEnum(p.action);
                buf.writeVarInt(p.slot);
                buf.writeUtf(p.name, 64);
                buf.writeVarInt(p.age);
                buf.writeUtf(p.pronouns, 64);
                buf.writeUtf(p.description, 1024);
                buf.writeUtf(p.model, dev.mirny.zarya.access.CharacterSlot.MODEL_MAX);
                buf.writeBoolean(p.feminine);
            },
            buf -> new CharacterActionPayload(buf.readEnum(Action.class), buf.readVarInt(), buf.readUtf(64), buf.readVarInt(), buf.readUtf(64), buf.readUtf(1024), buf.readUtf(dev.mirny.zarya.access.CharacterSlot.MODEL_MAX), buf.readBoolean()));

    public static CharacterActionPayload of(Action action, int slot) {
        return new CharacterActionPayload(action, slot, "", 30, "", "", "", false);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CharacterActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerLogic.get().characterAction(payload, context));
    }
}
