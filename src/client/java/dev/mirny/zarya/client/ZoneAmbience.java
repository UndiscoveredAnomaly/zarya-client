package dev.mirny.zarya.client;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.zone.ZoneKind;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ZoneAmbience {
    private static final float VOLUME = 0.5F;

    private static final Map<ZoneKind, DeferredHolder<SoundEvent, SoundEvent>> SOUNDS = new EnumMap<>(ZoneKind.class);
    private static final Map<ZoneKind, Loop> LOOPS = new EnumMap<>(ZoneKind.class);
    private static ClientLevel level;

    static {
        SOUNDS.put(ZoneKind.SERVER_ROOM, ModSounds.AMBIENCE_SERVER_ROOM);
        SOUNDS.put(ZoneKind.MAINTENANCE, ModSounds.AMBIENCE_MAINTENANCE);
        SOUNDS.put(ZoneKind.ENGINEERING, ModSounds.AMBIENCE_ENGINEERING);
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

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel now = mc.level;
        if (now == null || mc.player == null) return;
        if (now != level) {
            reset();
            level = now;
        }
        var sounds = mc.getSoundManager();
        for (Map.Entry<ZoneKind, DeferredHolder<SoundEvent, SoundEvent>> e : SOUNDS.entrySet()) {
            boolean inZone = ClientZones.in(e.getKey());
            Loop loop = LOOPS.get(e.getKey());
            if (loop != null && !sounds.isActive(loop)) {
                LOOPS.remove(e.getKey());
                loop = null;
            }
            if (loop == null) {
                if (!inZone) continue;
                loop = new Loop(e.getValue().get());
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
        level = null;
    }
}
