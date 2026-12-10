package dev.mirny.zarya.client;

import dev.mirny.zarya.block.SynthBlock;
import dev.mirny.zarya.block.SynthShapes;
import dev.mirny.zarya.common.SynthView;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class SynthEffects {
    private static final double CHANNEL_R = 17.5;
    private static final double CROWN_R = 22.2;

    private SynthEffects() {
    }

    public static void tick(Level level, BlockPos pos, BlockState state) {
        int quarter = SynthBlock.quarter(state);
        SynthSounds.tick(level, pos, quarter);
        SynthView v = SynthState.get();
        if (!v.powered()) return;
        RandomSource r = level.random;
        if (v.stage() == SynthView.ANNEAL && v.vented() && v.gas() < 1) {
            for (int i = 0; i < 5; i++) {
                double a = r.nextDouble() * Math.PI * 2;
                Vec3 p = SynthShapes.toWorld(pos, quarter, Math.sin(a) * CHANNEL_R, 25.8, Math.cos(a) * CHANNEL_R);
                Vec3 in = SynthShapes.toWorld(pos, quarter, 0, 0, 0).subtract(SynthShapes.toWorld(pos, quarter, Math.sin(a), 0, Math.cos(a)));
                level.addParticle(ParticleTypes.CLOUD, p.x, p.y, p.z, in.x * 0.6, 0.06 + r.nextDouble() * 0.05, in.z * 0.6);
            }
        }
        if (v.stage() == SynthView.OUTRO && v.stageTime() < 3) {
            for (int i = 0; i < 4; i++) {
                double a = r.nextDouble() * Math.PI * 2;
                Vec3 p = SynthShapes.toWorld(pos, quarter, Math.sin(a) * CROWN_R, 71 + r.nextDouble() * 3, Math.cos(a) * CROWN_R);
                Vec3 out = SynthShapes.toWorld(pos, quarter, Math.sin(a), 0, Math.cos(a)).subtract(SynthShapes.toWorld(pos, quarter, 0, 0, 0));
                level.addParticle(ParticleTypes.CLOUD, p.x, p.y, p.z, out.x * 2.0, 0.02, out.z * 2.0);
            }
        }
        if (v.overheat() && r.nextInt(3) == 0) {
            double a = r.nextDouble() * Math.PI * 2;
            Vec3 p = SynthShapes.toWorld(pos, quarter, Math.sin(a) * 17, v.ringY() + 1.6, Math.cos(a) * 17);
            level.addParticle(ParticleTypes.SMOKE, p.x, p.y, p.z, 0, 0.03, 0);
        }
    }
}
