package dev.mirny.zarya.client;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.block.SynthShapes;
import dev.mirny.zarya.common.SynthView;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class SynthSounds {
    private static final float FADE_PER_TICK = 1F / 20;
    private static final int STALE_TICKS = 10;
    private static final Map<BlockPos, Loop[]> LOOPS = new HashMap<>();

    private SynthSounds() {
    }

    private static SoundEvent sound(int layer) {
        return switch (layer) {
            case SynthSoundLook.BUZZ -> ModSounds.SYNTH_BUZZ.get();
            case SynthSoundLook.QPU_1 -> ModSounds.SYNTH_QPU_1.get();
            case SynthSoundLook.QPU_2 -> ModSounds.SYNTH_QPU_2.get();
            default -> ModSounds.SYNTH_GAS.get();
        };
    }

    public static void tick(Level level, BlockPos pos, int quarter) {
        float[] want = SynthSoundLook.levels(SynthState.get());
        Loop[] loops = LOOPS.computeIfAbsent(pos.immutable(), p -> new Loop[SynthSoundLook.LAYERS]);
        var sounds = Minecraft.getInstance().getSoundManager();
        Vec3 at = SynthShapes.toWorld(pos, quarter, 0, SynthView.CHIP_Y, 0);
        long now = level.getGameTime();
        for (int layer = 0; layer < loops.length; layer++) {
            Loop loop = loops[layer];
            if (loop != null && (loop.isStopped() || !sounds.isActive(loop))) loop = loops[layer] = null;
            if (loop == null) {
                if (want[layer] <= 0) continue;
                loop = loops[layer] = new Loop(sound(layer), at, SynthSoundLook.GAIN[layer]);
                loop.feed(want[layer], now);
                sounds.play(loop);
            }
            loop.feed(want[layer], now);
        }
    }

    public static void reset() {
        var sounds = Minecraft.getInstance().getSoundManager();
        for (Loop[] loops : LOOPS.values()) {
            for (Loop loop : loops) if (loop != null) sounds.stop(loop);
        }
        LOOPS.clear();
    }

    private static final class Loop extends AbstractTickableSoundInstance {
        private final float gain;
        private float level;
        private float target;
        private long fed;

        Loop(SoundEvent sound, Vec3 at, float gain) {
            super(sound, SoundSource.BLOCKS, RandomSource.create());
            this.looping = true;
            this.delay = 0;
            this.attenuation = SoundInstance.Attenuation.LINEAR;
            this.x = at.x;
            this.y = at.y;
            this.z = at.z;
            this.gain = gain;
            this.volume = 0;
        }

        void feed(float target, long now) {
            this.target = target;
            this.fed = now;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            Level world = Minecraft.getInstance().level;
            if (world == null || world.getGameTime() - fed > STALE_TICKS) target = 0;
            level += Math.max(-FADE_PER_TICK, Math.min(FADE_PER_TICK, target - level));
            volume = level * gain;
            if (level <= 0 && target <= 0) stop();
        }
    }
}
