package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public final class CollapseCreaks {
    private static final float MOAN_VOLUME = 1.0F;
    private static final double GAP_MIN = 2.0;
    private static final double GAP_MAX = 7.0;
    private static final double NEAR = 4.0;
    private static final double FAR = 16.0;
    private static final double HEIGHT = 2.5;

    private static final RandomSource RANDOM = RandomSource.create();
    private static SoundInstance moan;
    private static int untilCreak;

    private CollapseCreaks() {
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        var sounds = mc.getSoundManager();
        boolean want = mc.player != null && CollapseCreakLook.active(ClientState.get(), ClientState.p4Clock());
        if (moan != null && !sounds.isActive(moan)) moan = null;
        if (!want) {
            reset();
            return;
        }
        if (moan == null) {
            moan = new SimpleSoundInstance(ModSounds.SCAFFOLDING_MOAN.get().getLocation(), SoundSource.AMBIENT, MOAN_VOLUME, 1.0F,
                    RandomSource.create(), true, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
            sounds.play(moan);
        }
        if (--untilCreak > 0) return;
        untilCreak = (int) Math.round(20 * (GAP_MIN + RANDOM.nextDouble() * (GAP_MAX - GAP_MIN)));
        double angle = RANDOM.nextDouble() * Math.PI * 2;
        double distance = NEAR + RANDOM.nextDouble() * (FAR - NEAR);
        Vec3 at = mc.player.position().add(Math.cos(angle) * distance, 1 + (RANDOM.nextDouble() * 2 - 1) * HEIGHT, Math.sin(angle) * distance);
        sounds.play(new SimpleSoundInstance(ModSounds.CREAK.get().getLocation(), SoundSource.AMBIENT, 0.7F + RANDOM.nextFloat() * 0.3F,
                0.85F + RANDOM.nextFloat() * 0.3F, RandomSource.create(), false, 0, SoundInstance.Attenuation.LINEAR, at.x, at.y, at.z, false));
    }

    public static void reset() {
        if (moan != null) Minecraft.getInstance().getSoundManager().stop(moan);
        moan = null;
        untilCreak = 0;
    }
}
