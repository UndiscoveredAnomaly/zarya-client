package dev.mirny.zarya.client;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.common.CyclotronStates;
import dev.mirny.zarya.common.CyclotronView;
import dev.mirny.zarya.zone.ZoneKind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class CyclotronEffects {
    private static final float LOOP_VOLUME = 0.6F;
    private static final float MUSIC_VOLUME = 0.7F;
    private static final float ALARM_VOLUME = 0.8F;
    private static final float ONCE_VOLUME = 0.8F;
    private static final float GEIGER_VOLUME = 0.7F;
    private static final double SECOND_ALARM_AT = 6.0;
    private static final double FRESH_WARNING = 8.0;
    private static final ScreenShake.Spec BLAST_SHAKE = new ScreenShake.Spec(6F, 6F, 10F, 1.4F);

    private static final class Gated extends AbstractTickableSoundInstance {
        private final float max;
        private float fade;

        Gated(SoundEvent event, SoundSource source, float max) {
            super(event, source, RandomSource.create());
            this.max = max;
            this.looping = true;
            this.delay = 0;
            this.attenuation = SoundInstance.Attenuation.NONE;
            this.relative = true;
            this.volume = 0F;
        }

        void fade(boolean on) {
            fade = ZoneAmbienceLook.fade(fade, on);
            this.volume = fade * max;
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

    private static Gated loop;
    private static Gated music;
    private static Gated alarm;
    private static SoundInstance unstable;
    private static int lastState;
    private static double lastWarn;
    private static double dose;
    private static long doseAt;
    private static boolean wasFault;

    private CyclotronEffects() {
    }

    public static void dose(float next, float shake) {
        dose = next;
        doseAt = System.nanoTime();
        if (shake > 0) ScreenShakes.shake(BLAST_SHAKE, shake);
    }

    private static boolean inside() {
        return ClientZones.in(ZoneKind.CYCLOTRON) || ClientZones.in(ZoneKind.CYCLOTRON_INNER);
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            reset();
            return;
        }
        CyclotronView v = CyclotronState.get();
        boolean in = inside();
        int state = v.state();
        boolean running = state == CyclotronStates.RUNNING;
        boolean fault = state == CyclotronStates.FAULT;
        boolean broken = state == CyclotronStates.BROKEN;

        if (in) {
            if (v.warn() > 0 && lastWarn <= 0 && v.warn() >= FRESH_WARNING) once(ModSounds.CYCLOTRON_ALARM.get(), ALARM_VOLUME);
            if (v.warn() > 0 && lastWarn > SECOND_ALARM_AT && v.warn() <= SECOND_ALARM_AT) once(ModSounds.CYCLOTRON_ALARM.get(), ALARM_VOLUME);
            if (running && lastState == CyclotronStates.LOCKED) once(ModSounds.CYCLOTRON_STARTUP.get(), ONCE_VOLUME);
            if (lastState == CyclotronStates.RUNNING && (state == CyclotronStates.DONE || state == CyclotronStates.FAILED
                    || state == CyclotronStates.LOCKED || state == CyclotronStates.IDLE)) {
                once(ModSounds.CYCLOTRON_SHUTDOWN.get(), ONCE_VOLUME);
            }
            if (fault && !wasFault) {
                unstable = once(ModSounds.CYCLOTRON_UNSTABLE.get(), ONCE_VOLUME);
            }
        }
        if (!fault && unstable != null) {
            mc.getSoundManager().stop(unstable);
            unstable = null;
        }
        lastWarn = v.warn();
        lastState = state;
        wasFault = fault;

        loop = gate(loop, ModSounds.CYCLOTRON_LOOP.get(), SoundSource.AMBIENT, LOOP_VOLUME, running && in);
        music = gate(music, ModSounds.CYCLOTRON_MUSIC.get(), SoundSource.MUSIC, MUSIC_VOLUME, running && in);
        alarm = gate(alarm, ModSounds.CYCLOTRON_ALARM.get(), SoundSource.AMBIENT, ALARM_VOLUME, (fault || broken) && in && !v.acked());
        geiger(mc);
    }

    private static Gated gate(Gated current, SoundEvent event, SoundSource source, float max, boolean on) {
        var sounds = Minecraft.getInstance().getSoundManager();
        if (current != null && !sounds.isActive(current)) current = null;
        if (current == null) {
            if (!on) return null;
            current = new Gated(event, source, max);
            sounds.play(current);
        }
        current.fade(on);
        if (!on && current.silent()) {
            sounds.stop(current);
            return null;
        }
        return current;
    }

    private static SoundInstance once(SoundEvent event, float volume) {
        SoundInstance sound = new SimpleSoundInstance(event.getLocation(), SoundSource.AMBIENT, volume, 1F, RandomSource.create(), false, 0,
                SoundInstance.Attenuation.NONE, 0, 0, 0, true);
        Minecraft.getInstance().getSoundManager().play(sound);
        return sound;
    }

    private static void geiger(Minecraft mc) {
        double age = (System.nanoTime() - doseAt) / 1e9;
        if (dose <= 0 || !CyclotronLook.fresh(age)) return;
        double now = dose + Math.min(age, 0.25);
        if (mc.level.random.nextDouble() >= CyclotronLook.ticksPerSecond(now) / 20.0) return;
        SoundEvent tick = ModSounds.GEIGER_TICKS.get(CyclotronLook.level(now) - 1).get();
        mc.getSoundManager().play(new SimpleSoundInstance(tick.getLocation(), SoundSource.AMBIENT, GEIGER_VOLUME, 1F, RandomSource.create(),
                false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
    }

    public static void reset() {
        var sounds = Minecraft.getInstance().getSoundManager();
        for (Gated g : new Gated[]{loop, music, alarm}) if (g != null) sounds.stop(g);
        if (unstable != null) sounds.stop(unstable);
        loop = null;
        music = null;
        alarm = null;
        unstable = null;
        lastState = 0;
        lastWarn = 0;
        dose = 0;
        wasFault = false;
    }
}
