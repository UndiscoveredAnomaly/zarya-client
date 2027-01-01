package dev.mirny.zarya.common;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ChemMix(Map<String, Double> contents, double kelvin, double fuse, String primed, int color, String label) {
    public static final double ROOM_K = 293;
    public static final int LABEL_LIMIT = 24;
    public static final ChemMix EMPTY = new ChemMix(Map.of(), ROOM_K, -1, "", 0, "");

    public static final Codec<ChemMix> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(Codec.STRING, Codec.DOUBLE).optionalFieldOf("contents", Map.of()).forGetter(ChemMix::contents),
            Codec.DOUBLE.optionalFieldOf("kelvin", ROOM_K).forGetter(ChemMix::kelvin),
            Codec.DOUBLE.optionalFieldOf("fuse", -1.0).forGetter(ChemMix::fuse),
            Codec.STRING.optionalFieldOf("primed", "").forGetter(ChemMix::primed),
            Codec.INT.optionalFieldOf("color", 0).forGetter(ChemMix::color),
            Codec.STRING.optionalFieldOf("label", "").forGetter(ChemMix::label)).apply(i, ChemMix::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChemMix> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public static final ChemMix EPIPEN = new ChemMix(Map.of("epinephrine", 10.0, "formaldehyde", 3.0, "sanguirite", 2.0), ROOM_K, -1, "", 0xD2FFFA, "");

    public ChemMix {
        contents = Map.copyOf(contents);
    }

    public double total() {
        double sum = 0;
        for (double v : contents.values()) sum += v;
        return sum;
    }

    public ChemMix named(String name) {
        return new ChemMix(contents, kelvin, fuse, primed, color, name);
    }
}
