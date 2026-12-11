package dev.mirny.zarya.common;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;

public record ModelEntry(UUID player, ModelKind kind, String hash, int size) {
    public static ModelEntry none(UUID player) {
        return new ModelEntry(player, ModelKind.NONE, "", 0);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUUID(player);
        buf.writeByte(kind.id());
        buf.writeUtf(hash, ModelLimits.HASH_LENGTH);
        buf.writeVarInt(size);
    }

    public static ModelEntry read(FriendlyByteBuf buf) {
        UUID player = buf.readUUID();
        ModelKind kind = ModelKind.fromId(buf.readByte());
        String hash = buf.readUtf(ModelLimits.HASH_LENGTH);
        int size = buf.readVarInt();
        return new ModelEntry(player, kind, hash, size);
    }
}
