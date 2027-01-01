package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CharacterPayload(int active, List<String> names, String name, int age, String pronouns, String description, String model,
                               boolean feminine, String message) implements CustomPacketPayload {
    public static final Type<CharacterPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "character"));

    public static final StreamCodec<FriendlyByteBuf, CharacterPayload> CODEC = StreamCodec.of(CharacterPayload::write, CharacterPayload::read);

    private static void write(FriendlyByteBuf buf, CharacterPayload p) {
        buf.writeVarInt(p.active + 1);
        buf.writeVarInt(p.names.size());
        for (String n : p.names) buf.writeUtf(n, 48);
        buf.writeUtf(p.name, 48);
        buf.writeVarInt(p.age);
        buf.writeUtf(p.pronouns, 48);
        buf.writeUtf(p.description, 1024);
        buf.writeUtf(p.model, dev.mirny.zarya.access.CharacterSlot.MODEL_MAX);
        buf.writeBoolean(p.feminine);
        buf.writeUtf(p.message, 160);
    }

    private static CharacterPayload read(FriendlyByteBuf buf) {
        int active = buf.readVarInt() - 1;
        int n = buf.readVarInt();
        List<String> names = new ArrayList<>(n);
        for (int i = 0; i < n; i++) names.add(buf.readUtf(48));
        return new CharacterPayload(active, names, buf.readUtf(48), buf.readVarInt(), buf.readUtf(48), buf.readUtf(1024), buf.readUtf(dev.mirny.zarya.access.CharacterSlot.MODEL_MAX), buf.readBoolean(), buf.readUtf(160));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CharacterPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().character(payload));
    }
}
