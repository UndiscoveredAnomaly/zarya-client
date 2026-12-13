package dev.mirny.zarya.access;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record InspectData(int targetId, boolean full, String name, String job, String department, String trim,
                          boolean faceCovered, String holding, boolean hasId, String text, boolean hasMore) {
    public static final StreamCodec<ByteBuf, InspectData> STREAM_CODEC = StreamCodec.of(
            (buf, d) -> {
                ByteBufCodecs.VAR_INT.encode(buf, d.targetId);
                buf.writeBoolean(d.full);
                ByteBufCodecs.STRING_UTF8.encode(buf, d.name);
                ByteBufCodecs.STRING_UTF8.encode(buf, d.job);
                ByteBufCodecs.STRING_UTF8.encode(buf, d.department);
                ByteBufCodecs.STRING_UTF8.encode(buf, d.trim);
                buf.writeBoolean(d.faceCovered);
                ByteBufCodecs.STRING_UTF8.encode(buf, d.holding);
                buf.writeBoolean(d.hasId);
                ByteBufCodecs.STRING_UTF8.encode(buf, d.text);
                buf.writeBoolean(d.hasMore);
            },
            buf -> new InspectData(ByteBufCodecs.VAR_INT.decode(buf), buf.readBoolean(),
                    ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.STRING_UTF8.decode(buf),
                    buf.readBoolean(), ByteBufCodecs.STRING_UTF8.decode(buf), buf.readBoolean(),
                    ByteBufCodecs.STRING_UTF8.decode(buf), buf.readBoolean()));
}
