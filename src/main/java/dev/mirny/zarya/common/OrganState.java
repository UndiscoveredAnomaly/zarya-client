package dev.mirny.zarya.common;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record OrganState(long since, boolean cold, boolean repaired) {
    public static final Codec<OrganState> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.LONG.fieldOf("since").forGetter(OrganState::since),
            Codec.BOOL.optionalFieldOf("cold", false).forGetter(OrganState::cold),
            Codec.BOOL.optionalFieldOf("repaired", false).forGetter(OrganState::repaired)).apply(i, OrganState::new));
    public static final StreamCodec<FriendlyByteBuf, OrganState> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, OrganState::since, ByteBufCodecs.BOOL, OrganState::cold, ByteBufCodecs.BOOL, OrganState::repaired, OrganState::new);
}
