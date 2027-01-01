package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record DrapesPayload(boolean open, int patient, String name, int selected, List<Part> parts) implements CustomPacketPayload {
    public static final Type<DrapesPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "drapes"));
    public static final StreamCodec<FriendlyByteBuf, DrapesPayload> CODEC = StreamCodec.of(DrapesPayload::write, DrapesPayload::read);

    public record Choice(String id, String label) {
    }

    public record Part(int hurt, boolean covered, boolean draped, String chosen, List<Choice> choices) {
    }

    private static void write(FriendlyByteBuf buf, DrapesPayload payload) {
        buf.writeBoolean(payload.open);
        buf.writeVarInt(payload.patient);
        buf.writeUtf(payload.name);
        buf.writeVarInt(payload.selected);
        buf.writeCollection(payload.parts, (b, part) -> {
            b.writeVarInt(part.hurt());
            b.writeBoolean(part.covered());
            b.writeBoolean(part.draped());
            b.writeUtf(part.chosen());
            b.writeCollection(part.choices(), (c, choice) -> {
                c.writeUtf(choice.id());
                c.writeUtf(choice.label());
            });
        });
    }

    private static DrapesPayload read(FriendlyByteBuf buf) {
        return new DrapesPayload(buf.readBoolean(), buf.readVarInt(), buf.readUtf(), buf.readVarInt(), buf.readList(b -> new Part(
                b.readVarInt(), b.readBoolean(), b.readBoolean(), b.readUtf(), b.readList(c -> new Choice(c.readUtf(), c.readUtf())))));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(DrapesPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().drapes(payload));
    }
}
