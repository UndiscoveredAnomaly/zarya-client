package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.NukeTimeline;
import dev.mirny.zarya.common.NukeView;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.ShutdownTimeline;
import dev.mirny.zarya.common.Snapshot;
import net.minecraft.client.Minecraft;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class MusicManager {
    private static final int NONE = 0;

    private static SoundInstance current;
    private static int currentKey = NONE;
    private static int lastMeltdown;
    private static int lastOutcome;
    private static boolean lastPurging;
    private static boolean lastStarting;
    private static final double STARTUP_FRESH = 5;
    private static final double SHUTDOWN_FRESH = 5;
    private static final double SHUTDOWN_FADE_OUT = 2.5;
    private static final List<FadingMusic> dying = new ArrayList<>();
    private static final int BUILD = 300;
    private static final int RELEASE = 301;
    private static final int OUTRO = 302;
    private static final int NUKE_QUIET = 400;
    private static final int NUKE_COUNTDOWN = 401;
    private static final int NUKE_LAST = 402;
    private static final double NUKE_FRESH = 10;
    private static final double NUKE_FADE_IN = 3;
    private static final double NUKE_CROSS_FADE = 4;
    private static boolean lastArmed;

    private MusicManager() {
    }

    public static void tick() {
        dying.removeIf(FadingMusic::isStopped);
        Snapshot s = ClientState.get();
        int meltdown = s.meltdown();
        int outcome = s.outcome();

        if (nukeMusic()) {
            lastMeltdown = meltdown;
            lastOutcome = outcome;
            lastPurging = s.purgeAge() >= 0;
            lastStarting = s.startingUp();
            return;
        }

        boolean starting = s.startingUp();
        if (starting != lastStarting) {
            lastStarting = starting;
            stop();
            if (starting && ClientState.startupAgeRaw() < STARTUP_FRESH) {
                ClientState.syncStartupToMusic();
                play(ModSounds.STARTUP_MUSIC.get(), false, 200);
            }
        }
        if (starting) return;

        if (shutdownMusic(s)) return;

        boolean purging = s.purgeAge() >= 0;
        if (purging != lastPurging) {
            lastPurging = purging;
            stop();
            if (purging) play(ModSounds.REACTOR_PURGE.get(), false, 100);
            lastMeltdown = meltdown;
            lastOutcome = outcome;
            return;
        }
        if (purging) {
            lastMeltdown = meltdown;
            lastOutcome = outcome;
            return;
        }

        if (meltdown != lastMeltdown || outcome != lastOutcome) {
            if (outcome == Outcome.KABOOM.ordinal()) {
                lastMeltdown = meltdown;
                lastOutcome = outcome;
                return;
            }
            stop();
            if (outcome == NONE && meltdown != NONE) {
                SoundEvent song = switch (Meltdown.values()[meltdown]) {
                    case P1 -> ModSounds.PHASE_1.get();
                    case P2 -> s.cblStuck() ? ModSounds.PHASE_2_FAILED.get() : ModSounds.PHASE_2.get();
                    case P3 -> ModSounds.PHASE_3.get();
                    default -> ModSounds.PHASE_4.get();
                };
                play(song, false, 10 + meltdown);
            }
            lastMeltdown = meltdown;
            lastOutcome = outcome;
            return;
        }

        if (meltdown != NONE || outcome != NONE) return;

        boolean unstable = s.codeYellow();
        int wanted = !unstable ? NONE : s.integrity() > 60 ? 1 : 2;
        if (wanted != currentKey) {
            stop();
            if (wanted == 1) play(ModSounds.MRSA_INSTABILITY_1.get(), true, 1);
            if (wanted == 2) play(ModSounds.MRSA_INSTABILITY_2.get(), true, 2);
        }
    }

    private static boolean nukeMusic() {
        NukeView nuke = NukeClient.view();
        if (!nuke.armed()) {
            if (lastArmed) fadeOutCurrent(SHUTDOWN_FADE_OUT);
            lastArmed = false;
            return false;
        }
        lastArmed = true;
        double left = NukeClient.left();
        double armedFor = NukeClient.armedFor();
        int key = nuke.blast() ? NUKE_QUIET : left <= NukeTimeline.LAST_SONG_LEFT ? NUKE_LAST
                : armedFor >= NukeTimeline.MUSIC_AT ? NUKE_COUNTDOWN : NUKE_QUIET;
        if (key == currentKey) return true;
        boolean crossing = currentKey == NUKE_COUNTDOWN && key == NUKE_LAST;
        fadeOutCurrent(crossing ? NUKE_CROSS_FADE : SHUTDOWN_FADE_OUT);
        if (key == NUKE_COUNTDOWN && armedFor < NukeTimeline.MUSIC_AT + NUKE_FRESH) {
            play(ModSounds.NUKE_COUNTDOWN_MUSIC.get(), false, key, NUKE_FADE_IN);
        } else if (key == NUKE_LAST && left > NukeTimeline.LAST_SONG_LEFT - NUKE_FRESH) {
            play(ModSounds.NUKE_RUNNING_OUT_MUSIC.get(), false, key, crossing ? NUKE_CROSS_FADE : NUKE_FADE_IN);
        }
        currentKey = key;
        return true;
    }

    private static boolean shutdownMusic(Snapshot s) {
        if (!s.shuttingDown()) return false;
        if (s.cblStuck()) {
            if (s.meltdown() != Meltdown.P1.ordinal()) return false;
            if (currentKey != NONE) currentKey = NONE;
            return true;
        }
        double age = ClientState.shutdownAge();
        int key = !s.lasersDisengaged() ? BUILD : age >= ShutdownTimeline.OUTRO_AT ? OUTRO : RELEASE;
        if (key == currentKey) return true;
        if (currentKey != BUILD && currentKey != RELEASE) fadeOutCurrent(SHUTDOWN_FADE_OUT);
        boolean fresh = key == BUILD ? age < SHUTDOWN_FRESH : key == RELEASE ? age < ShutdownTimeline.OUTRO_AT : age < ShutdownTimeline.LENGTH - 5;
        if (fresh) {
            SoundEvent song = key == BUILD ? ModSounds.SHUTDOWN_BUILD.get() : key == RELEASE ? ModSounds.SHUTDOWN_RELEASE.get() : ModSounds.SHUTDOWN_OUTRO.get();
            play(song, false, key);
        }
        currentKey = key;
        return true;
    }

    public static boolean isPlaying() {
        return current != null && Minecraft.getInstance().getSoundManager().isActive(current);
    }

    public static void stop() {
        if (current != null) Minecraft.getInstance().getSoundManager().stop(current);
        current = null;
        currentKey = NONE;
    }

    public static void reset() {
        stop();
        for (FadingMusic fading : dying) fading.end();
        dying.clear();
        lastMeltdown = NONE;
        lastOutcome = NONE;
        lastPurging = false;
        lastStarting = false;
        lastArmed = false;
    }

    private static void play(SoundEvent event, boolean loop, int key) {
        play(event, loop, key, 0);
    }

    private static void play(SoundEvent event, boolean loop, int key, double fadeIn) {
        FadingMusic instance = new FadingMusic(event, loop, fadeIn);
        Minecraft.getInstance().getSoundManager().play(instance);
        current = instance;
        currentKey = key;
    }

    private static void fadeOutCurrent(double seconds) {
        if (current instanceof FadingMusic fading) {
            fading.fadeOut(seconds);
            dying.add(fading);
            current = null;
            currentKey = NONE;
        } else {
            stop();
        }
    }
}
