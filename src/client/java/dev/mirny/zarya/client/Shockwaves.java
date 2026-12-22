package dev.mirny.zarya.client;

import dev.mirny.zarya.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class Shockwaves {
    private static final double SEEN_FOR = 3;
    private static final double FORGET_AFTER = 30;

    static final class Wave {
        final BlockPos core;
        final double start;
        final Shockwave.Spec spec;

        Wave(BlockPos core, double start, Shockwave.Spec spec) {
            this.core = core;
            this.start = start;
            this.spec = spec;
        }
    }

    private static final List<Wave> WAVES = new ArrayList<>();
    private static final Map<BlockPos, Double> CORES = new HashMap<>();

    private Shockwaves() {
    }

    static void noteCore(BlockPos core) {
        CORES.put(core.immutable(), now());
    }

    static List<Wave> wavesOf(BlockPos core) {
        List<Wave> out = null;
        for (Wave w : WAVES) {
            if (!w.core.equals(core)) continue;
            if (out == null) out = new ArrayList<>(2);
            out.add(w);
        }
        return out == null ? List.of() : out;
    }

    public static boolean trigger() {
        return trigger(ShockwaveSettings.spec());
    }

    public static boolean trigger(Shockwave.Spec spec) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) return false;
        double start = clock(level);
        double nearest = Double.POSITIVE_INFINITY;
        double seenAfter = now() - SEEN_FOR;
        for (Map.Entry<BlockPos, Double> core : CORES.entrySet()) {
            if (core.getValue() < seenAfter) continue;
            BlockPos at = core.getKey();
            WAVES.add(new Wave(at, start, spec));
            nearest = Math.min(nearest, mc.player.position().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(at)));
        }
        double felt = Shockwave.felt(spec, Double.isInfinite(nearest) ? 0 : nearest);
        if (felt <= 0) return true;
        ScreenShakes.shake(spec.shake(), felt);
        if (spec.volume() > 0) play(spec.volume() * (float) felt, spec.pitch());
        return true;
    }

    static void feel(ScreenShake.Spec shake, float range) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        double nearest = Double.POSITIVE_INFINITY;
        double seenAfter = now() - SEEN_FOR;
        for (Map.Entry<BlockPos, Double> core : CORES.entrySet()) {
            if (core.getValue() < seenAfter) continue;
            nearest = Math.min(nearest, mc.player.position().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(core.getKey())));
        }
        double felt = Shockwave.felt(new Shockwave.Spec(0F, 0F, 1F, 0F, 1F, range, 0F, 1F, shake), Double.isInfinite(nearest) ? 0 : nearest);
        if (felt > 0) ScreenShakes.shake(shake, felt);
    }

    public static void tick() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            reset();
            return;
        }
        double time = clock(level);
        for (Iterator<Wave> it = WAVES.iterator(); it.hasNext(); ) {
            Wave w = it.next();
            if (time < w.start || Shockwave.finished(w.spec, time - w.start)) it.remove();
        }
        double forgetBefore = now() - FORGET_AFTER;
        CORES.values().removeIf(seen -> seen < forgetBefore);
    }

    public static void reset() {
        WAVES.clear();
        CORES.clear();
    }

    private static void play(float volume, float pitch) {
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(ModSounds.CORE_SHOCKWAVE.get().getLocation(), SoundSource.MASTER,
                volume, pitch, RandomSource.create(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
    }

    private static double now() {
        return System.nanoTime() / 1e9;
    }

    private static double clock(ClientLevel level) {
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        return AnimClock.seconds(level.getGameTime(), partialTick);
    }
}
