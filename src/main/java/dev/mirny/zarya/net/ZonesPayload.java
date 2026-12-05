package dev.mirny.zarya.net;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.zone.ZoneBox;
import dev.mirny.zarya.zone.ZoneKind;
import dev.mirny.zarya.zone.ZoneMap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ZonesPayload(List<ZoneMap.Entry> entries) implements CustomPacketPayload {
    public static final Type<ZonesPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "zones"));

    public static final StreamCodec<FriendlyByteBuf, ZonesPayload> CODEC = StreamCodec.of(ZonesPayload::write, ZonesPayload::read);

    private static void write(FriendlyByteBuf buf, ZonesPayload p) {
        buf.writeVarInt(p.entries.size());
        for (ZoneMap.Entry e : p.entries) {
            ZoneBox box = e.box();
            buf.writeUtf(e.kind().id);
            buf.writeUtf(box.dimension());
            buf.writeInt(box.minX());
            buf.writeInt(box.minY());
            buf.writeInt(box.minZ());
            buf.writeInt(box.maxX());
            buf.writeInt(box.maxY());
            buf.writeInt(box.maxZ());
        }
    }

    private static ZonesPayload read(FriendlyByteBuf buf) {
        int count = buf.readVarInt();
        List<ZoneMap.Entry> entries = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            ZoneKind kind = ZoneKind.byId(buf.readUtf());
            String dimension = buf.readUtf();
            ZoneBox box = new ZoneBox(dimension, buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt());
            if (kind != null) entries.add(new ZoneMap.Entry(kind, box));
        }
        return new ZonesPayload(entries);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ZonesPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().zones(payload.entries));
    }
}
