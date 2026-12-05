package dev.mirny.zarya.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

final class FadingMusic extends AbstractTickableSoundInstance {
    private static final double TICK = 0.05;

    private final double fadeIn;
    private double age;
    private double fadeOutFor = -1;
    private double fadeOutAge;
    private float fadeOutFrom = 1F;

    FadingMusic(SoundEvent event, boolean loop, double fadeIn) {
        super(event, SoundSource.MASTER, RandomSource.create());
        this.looping = loop;
        this.delay = 0;
        this.attenuation = SoundInstance.Attenuation.NONE;
        this.relative = true;
        this.fadeIn = fadeIn;
        this.volume = fadeIn > 0 ? 0F : 1F;
    }

    @Override
    public float getVolume() {
        return super.getVolume() * ZaryaMusicOptions.volume();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    void fadeOut(double seconds) {
        if (fadeOutFor >= 0) return;
        fadeOutFor = Math.max(seconds, TICK);
        fadeOutAge = 0;
        fadeOutFrom = volume;
    }

    boolean fadingOut() {
        return fadeOutFor >= 0;
    }

    @Override
    public void tick() {
        age += TICK;
        if (fadeOutFor >= 0) {
            fadeOutAge += TICK;
            volume = (float) (fadeOutFrom * Math.max(0, 1 - fadeOutAge / fadeOutFor));
            if (fadeOutAge >= fadeOutFor) stop();
            return;
        }
        volume = fadeIn > 0 ? (float) Math.min(1, age / fadeIn) : 1F;
    }

    void end() {
        stop();
    }
}
