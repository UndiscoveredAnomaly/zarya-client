package dev.mirny.zarya.access;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record IdCardData(String name, String jobTitle, String trim, List<String> access) {
    public static final Codec<IdCardData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("name").forGetter(IdCardData::name),
            Codec.STRING.fieldOf("job_title").forGetter(IdCardData::jobTitle),
            Codec.STRING.fieldOf("trim").forGetter(IdCardData::trim),
            Codec.STRING.listOf().fieldOf("access").forGetter(IdCardData::access)
    ).apply(i, IdCardData::new));

    public static final StreamCodec<ByteBuf, IdCardData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, IdCardData::name,
            ByteBufCodecs.STRING_UTF8, IdCardData::jobTitle,
            ByteBufCodecs.STRING_UTF8, IdCardData::trim,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), IdCardData::access,
            IdCardData::new);

    public static final IdCardData BLANK = new IdCardData("Unassigned", "No job", IdJob.TECHNICAL_ASSISTANT.key(), List.of());

    public IdCardData {
        access = List.copyOf(access);
    }

    public static IdCardData of(String name, String jobTitle, IdJob trim, Set<AccessFlag> access) {
        return new IdCardData(name, jobTitle, trim.key(), access.stream().map(AccessFlag::key).toList());
    }

    public Optional<IdJob> trimJob() {
        return IdJob.byKey(trim);
    }

    public Set<AccessFlag> accessFlags() {
        Set<AccessFlag> out = EnumSet.noneOf(AccessFlag.class);
        for (String key : access) AccessFlag.byKey(key).ifPresent(out::add);
        return out;
    }

    public IdCardData withAccess(Set<AccessFlag> flags) {
        return new IdCardData(name, jobTitle, trim, flags.stream().map(AccessFlag::key).toList());
    }

    public IdCardData withName(String newName) {
        return new IdCardData(newName, jobTitle, trim, access);
    }

    public IdCardData withJobTitle(String title) {
        return new IdCardData(name, title, trim, access);
    }

    public IdCardData withTrim(IdJob job) {
        return new IdCardData(name, jobTitle, job.key(), access);
    }
}
