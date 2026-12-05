package dev.mirny.zarya.client;

import net.minecraft.client.OptionInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class ZaryaMusicOptions {
    public static final String CAPTION = "soundCategory.zarya_music";

    private ZaryaMusicOptions() {
    }

    public static OptionInstance<Double> slider() {
        return new OptionInstance<>(
                CAPTION,
                OptionInstance.noTooltip(),
                ZaryaMusicOptions::label,
                OptionInstance.UnitDouble.INSTANCE,
                ZaryaClientConfig.musicVolume(),
                ZaryaClientConfig::setMusicVolume);
    }

    public static float volume() {
        return (float) ZaryaClientConfig.musicVolume();
    }

    private static Component label(Component caption, double value) {
        if (value <= 0.0) {
            return Component.translatable("options.generic_value", caption, CommonComponents.OPTION_OFF);
        }
        return Component.translatable("options.percent_value", caption, (int) Math.round(value * 100.0));
    }
}
