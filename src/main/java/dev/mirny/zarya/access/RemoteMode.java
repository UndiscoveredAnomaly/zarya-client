package dev.mirny.zarya.access;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum RemoteMode implements StringRepresentable {
    OPEN("Open", ReaderOverride.OPEN),
    LOCK("Lock", ReaderOverride.LOCKED),
    EMERGENCY("Emergency", ReaderOverride.EMERGENCY);

    public static final Codec<RemoteMode> CODEC = StringRepresentable.fromEnum(RemoteMode::values);
    public static final StreamCodec<ByteBuf, RemoteMode> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(i -> values()[Math.floorMod(i, values().length)], RemoteMode::ordinal);

    private final String label;
    private final ReaderOverride override;

    RemoteMode(String label, ReaderOverride override) {
        this.label = label;
        this.override = override;
    }

    public String label() {
        return label;
    }

    public ReaderOverride override() {
        return override;
    }

    public RemoteMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public float modelIndex() {
        return ordinal() / 2F;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
