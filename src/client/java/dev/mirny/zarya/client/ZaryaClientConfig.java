package dev.mirny.zarya.client;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ZaryaClientConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.DoubleValue MUSIC_VOLUME;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        MUSIC_VOLUME = builder
                .comment("Volume of ZARYA's music tracks. Independent of the vanilla Music slider.")
                .defineInRange("zaryaMusicVolume", 1.0, 0.0, 1.0);
        SPEC = builder.build();
    }

    private ZaryaClientConfig() {
    }

    public static double musicVolume() {
        return MUSIC_VOLUME.get();
    }

    public static void setMusicVolume(double value) {
        MUSIC_VOLUME.set(Math.max(0.0, Math.min(1.0, value)));
        MUSIC_VOLUME.save();
    }
}
