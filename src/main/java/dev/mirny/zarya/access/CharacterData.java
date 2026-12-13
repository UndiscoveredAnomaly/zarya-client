package dev.mirny.zarya.access;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record CharacterData(String name, String mini, String full) {
    public static final int NAME_MAX = 32;
    public static final int MINI_MAX = 100;
    public static final int FULL_MAX = 800;

    public static final Codec<CharacterData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("name").forGetter(CharacterData::name),
            Codec.STRING.fieldOf("mini").forGetter(CharacterData::mini),
            Codec.STRING.fieldOf("full").forGetter(CharacterData::full)
    ).apply(i, CharacterData::new));

    public static final CharacterData EMPTY = new CharacterData("", "", "");

    public CharacterData withName(String value) {
        return new CharacterData(value, mini, full);
    }

    public CharacterData withMini(String value) {
        return new CharacterData(name, value, full);
    }

    public CharacterData withFull(String value) {
        return new CharacterData(name, mini, value);
    }
}
