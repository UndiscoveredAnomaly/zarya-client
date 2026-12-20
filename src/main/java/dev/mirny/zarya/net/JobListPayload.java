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

public record JobListPayload(boolean open, int shift, int elapsed, String alert, int crew, double total, double[] departments,
                             String current, String message, List<Entry> entries) implements CustomPacketPayload {
    public static final int OPEN = 0;
    public static final int LOCKED = 1;
    public static final int FULL = 2;

    public record Entry(String key, int free, int slots, int state, String note) {
    }

    public static final Type<JobListPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "job_list"));

    public static final StreamCodec<FriendlyByteBuf, JobListPayload> CODEC = StreamCodec.of(JobListPayload::write, JobListPayload::read);

    private static void write(FriendlyByteBuf buf, JobListPayload p) {
        buf.writeBoolean(p.open);
        buf.writeVarInt(p.shift);
        buf.writeVarInt(p.elapsed);
        buf.writeUtf(p.alert, 16);
        buf.writeVarInt(p.crew);
        buf.writeDouble(p.total);
        buf.writeVarInt(p.departments.length);
        for (double d : p.departments) buf.writeDouble(d);
        buf.writeUtf(p.current, 48);
        buf.writeUtf(p.message, 160);
        buf.writeVarInt(p.entries.size());
        for (Entry e : p.entries) {
            buf.writeUtf(e.key, 48);
            buf.writeVarInt(e.free);
            buf.writeVarInt(e.slots);
            buf.writeByte(e.state);
            buf.writeUtf(e.note, 64);
        }
    }

    private static JobListPayload read(FriendlyByteBuf buf) {
        boolean open = buf.readBoolean();
        int shift = buf.readVarInt();
        int elapsed = buf.readVarInt();
        String alert = buf.readUtf(16);
        int crew = buf.readVarInt();
        double total = buf.readDouble();
        double[] departments = new double[Math.min(buf.readVarInt(), 32)];
        for (int i = 0; i < departments.length; i++) departments[i] = buf.readDouble();
        String current = buf.readUtf(48);
        String message = buf.readUtf(160);
        int n = Math.min(buf.readVarInt(), 64);
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < n; i++) entries.add(new Entry(buf.readUtf(48), buf.readVarInt(), buf.readVarInt(), buf.readByte(), buf.readUtf(64)));
        return new JobListPayload(open, shift, elapsed, alert, crew, total, departments, current, message, entries);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(JobListPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLogic.get().jobList(payload));
    }
}
