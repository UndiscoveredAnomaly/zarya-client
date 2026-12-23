package dev.mirny.zarya.client;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.zone.ZoneKind;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ZoneAmbience {
    private static final float VOLUME = 0.5F;

    private static final Map<DeferredHolder<SoundEvent, SoundEvent>, EnumSet<ZoneKind>> SOUNDS = new LinkedHashMap<>();
    private static final Map<DeferredHolder<SoundEvent, SoundEvent>, Loop> LOOPS = new LinkedHashMap<>();
    private static final MaintenancePlaylist PLAYLIST = new MaintenancePlaylist(new Random());
    private static Track track;
    private static float trackFade;
    private static int gap;
    private static ClientLevel level;

    static {
        SOUNDS.put(ModSounds.AMBIENCE_SERVER_ROOM, EnumSet.of(ZoneKind.SERVER_ROOM));
        SOUNDS.put(ModSounds.AMBIENCE_ENGINEERING, EnumSet.of(ZoneKind.ENGINEERING));
        SOUNDS.put(ModSounds.AMBIENCE_NUKE, EnumSet.of(ZoneKind.NUKE, ZoneKind.PRE_NUKE));
        SOUNDS.put(ModSounds.AMBIENCE_FOUNDATION, EnumSet.of(ZoneKind.FOUNDATION));
    }

    private ZoneAmbience() {
    }

    private static final class Loop extends AbstractTickableSoundInstance {
        private float fade;

        Loop(SoundEvent event) {
            super(event, SoundSource.AMBIENT, RandomSource.create());
            this.looping = true;
            this.delay = 0;
            this.attenuation = SoundInstance.Attenuation.NONE;
            this.relative = true;
            this.volume = 0F;
        }

        void fade(boolean inZone) {
            fade = ZoneAmbienceLook.fade(fade, inZone);
            this.volume = fade * VOLUME;
        }

        boolean silent() {
            return fade <= 0F;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
        }
    }

    private static final class Track extends AbstractTickableSoundInstance {
        Track(String name) {
            super(SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath("zarya", "sfx.maintenance." + name)), SoundSource.AMBIENT, RandomSource.create());
            this.attenuation = SoundInstance.Attenuation.NONE;
            this.relative = true;
        }

        void level(float fade) {
            this.volume = fade * VOLUME;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
        }
    }

    private static void tickMaintenance(SoundManager sounds) {
        boolean inZone = ClientZones.in(ZoneKind.MAINTENANCE);
        trackFade = ZoneAmbienceLook.fade(trackFade, inZone);
        if (track != null && !sounds.isActive(track)) {
            track = null;
            gap = PLAYLIST.gapTicks();
        }
        if (!inZone && trackFade <= 0F) {
            if (track != null) sounds.stop(track);
            track = null;
            gap = 0;
            return;
        }
        if (track != null) {
            track.level(trackFade);
        } else if (inZone) {
            if (gap > 0) {
                gap--;
                return;
            }
            track = new Track(PLAYLIST.next());
            track.level(trackFade);
            sounds.play(track);
        }
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel now = mc.level;
        if (now == null || mc.player == null) return;
        if (now != level) {
            reset();
            level = now;
        }
        var sounds = mc.getSoundManager();
        tickMaintenance(sounds);
        for (Map.Entry<DeferredHolder<SoundEvent, SoundEvent>, EnumSet<ZoneKind>> e : SOUNDS.entrySet()) {
            boolean inZone = e.getValue().stream().anyMatch(ClientZones::in);
            Loop loop = LOOPS.get(e.getKey());
            if (loop != null && !sounds.isActive(loop)) {
                LOOPS.remove(e.getKey());
                loop = null;
            }
            if (loop == null) {
                if (!inZone) continue;
                loop = new Loop(e.getKey().get());
                LOOPS.put(e.getKey(), loop);
                sounds.play(loop);
            }
            loop.fade(inZone);
            if (!inZone && loop.silent()) {
                sounds.stop(loop);
                LOOPS.remove(e.getKey());
            }
        }
    }

    public static void reset() {
        var sounds = Minecraft.getInstance().getSoundManager();
        for (Loop loop : LOOPS.values()) sounds.stop(loop);
        LOOPS.clear();
        if (track != null) sounds.stop(track);
        track = null;
        trackFade = 0F;
        gap = 0;
        level = null;
    }
}
