package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.common.Snapshot;
import dev.mirny.zarya.zone.ZoneKind;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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

    private static final Loop[] LOOPS = {
            new Loop(ModSounds.ALARM_STARTUP::get, SoundSource.MASTER, ALARM_VOLUME, Snapshot::startupAlarm),
            new Loop(ModSounds.POWERSURGE_ALARM::get, SoundSource.MASTER, ALARM_VOLUME,
                    s -> wantedInControlRoom(s.mrsaAlarm(), ClientZones.in(ZoneKind.REACTOR_CONTROL_ROOM))),
            new Loop(ModSounds.ALARM_REACTOR::get, SoundSource.MASTER, ALARM_VOLUME,
                    s -> wantedInControlRoom(s.criticalAlarm(), ClientZones.in(ZoneKind.REACTOR_CONTROL_ROOM))),
    };

    private static final Map<String, SoundInstance> COMMANDED = new HashMap<>();
    private static Set<String> commanded = new LinkedHashSet<>();

    private AlarmManager() {
    }

    public static boolean wantedInControlRoom(boolean alarming, boolean inControlRoom) {
        return alarming && inControlRoom;
    }

    public static void setCommanded(List<String> active) {
        commanded = new LinkedHashSet<>(active);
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
        tickCommanded(sounds);
    }

    private static void tickCommanded(net.minecraft.client.sounds.SoundManager sounds) {
        COMMANDED.entrySet().removeIf(e -> {
            boolean keep = commanded.contains(e.getKey()) && sounds.isActive(e.getValue());
            if (!commanded.contains(e.getKey())) sounds.stop(e.getValue());
            return !keep;
        });
        for (String name : commanded) {
            var holder = ModSounds.ALARM_FILES.get(name);
            if (holder == null || COMMANDED.containsKey(name)) continue;
            SoundInstance playing = new SimpleSoundInstance(holder.get().getLocation(), SoundSource.MASTER, ALARM_VOLUME, 1.0F,
                    RandomSource.create(), true, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
            COMMANDED.put(name, playing);
            sounds.play(playing);
        }
    }

    public static void reset() {
        var sounds = Minecraft.getInstance().getSoundManager();
        for (SoundInstance playing : COMMANDED.values()) sounds.stop(playing);
        COMMANDED.clear();
        commanded = new LinkedHashSet<>();
        for (Loop loop : LOOPS) {
            if (loop.playing != null) sounds.stop(loop.playing);
            loop.playing = null;
        }
    }
}
