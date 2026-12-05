package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.common.Snapshot;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class AlarmManager {
    private static final float ALARM_VOLUME = 0.8F;
    private static final float MELTDOWN_ALARM_VOLUME = 0.6F;

    private static final Loop[] LOOPS = {
            new Loop(ModSounds.ALARM_STARTUP::get, SoundSource.MASTER, ALARM_VOLUME, Snapshot::startupAlarm),
            new Loop(ModSounds.POWERSURGE_ALARM::get, SoundSource.MASTER, ALARM_VOLUME, Snapshot::powersurgeAlarm),
            new Loop(ModSounds.ALARM_BASS::get, SoundSource.MASTER, ALARM_VOLUME, Snapshot::mrsaAlarm),
            new Loop(ModSounds.MELTDOWN_ALARM::get, SoundSource.MASTER, MELTDOWN_ALARM_VOLUME, Snapshot::meltdownAlarm),
    };

    private AlarmManager() {
    }

    private static final class Loop {
        final Supplier<SoundEvent> event;
        final SoundSource source;
        final float volume;
        final Function<Snapshot, Boolean> wanted;
        SoundInstance playing;

        Loop(Supplier<SoundEvent> event, SoundSource source, float volume, Function<Snapshot, Boolean> wanted) {
            this.event = event;
            this.source = source;
            this.volume = volume;
            this.wanted = wanted;
        }
    }

    public static void tick() {
        Snapshot s = ClientState.get();
        var sounds = Minecraft.getInstance().getSoundManager();
        for (Loop loop : LOOPS) {
            boolean want = loop.wanted.apply(s);
            if (loop.playing != null && !sounds.isActive(loop.playing)) loop.playing = null;
            if (want && loop.playing == null) {
                loop.playing = new SimpleSoundInstance(loop.event.get().getLocation(), loop.source, loop.volume, 1.0F,
                        RandomSource.create(), true, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
                sounds.play(loop.playing);
            } else if (!want && loop.playing != null) {
                sounds.stop(loop.playing);
                loop.playing = null;
            }
        }
    }

    public static void reset() {
        var sounds = Minecraft.getInstance().getSoundManager();
        for (Loop loop : LOOPS) {
            if (loop.playing != null) sounds.stop(loop.playing);
            loop.playing = null;
        }
    }
}
