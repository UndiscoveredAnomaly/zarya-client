package dev.mirny.zarya.client;

import dev.mirny.zarya.block.MassCoilBE;
import dev.mirny.zarya.block.MassCoilBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class MassCoilEffects {
    private static final double SURFACE = 0.5;

    private MassCoilEffects() {
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MassCoilBE be) {
        MassLook look = MassLook.now(((MassCoilBlock) state.getBlock()).rail());
        if (look.sparks() <= 0 && look.fire() <= 0) return;
        Direction[] open = openFaces(level, pos);
        if (open.length == 0) return;
        ParticleEngine engine = Minecraft.getInstance().particleEngine;
        RandomSource random = level.random;
        for (int n = MrsaExhaustEffects.count(random, look.sparks()); n > 0; n--) {
            spawn(engine, ParticleTypes.ELECTRIC_SPARK, pos, open[random.nextInt(open.length)], random, 0.05, 0.03);
        }
        for (int n = MrsaExhaustEffects.count(random, look.fire()); n > 0; n--) {
            spawn(engine, ParticleTypes.FLAME, pos, open[random.nextInt(open.length)], random, 0.07, 0.015);
        }
    }

    static Direction[] openFaces(Level level, BlockPos pos) {
        Direction[] found = new Direction[6];
        int n = 0;
        for (Direction d : Direction.values()) {
            if (level.getBlockState(pos.relative(d)).isAir()) found[n++] = d;
        }
        return java.util.Arrays.copyOf(found, n);
    }

    private static void spawn(ParticleEngine engine, SimpleParticleType type, BlockPos pos, Direction face, RandomSource random,
                              double speed, double scatter) {
        double dx = face.getStepX(), dy = face.getStepY(), dz = face.getStepZ();
        double x = pos.getX() + 0.5 + dx * SURFACE + (dx != 0 ? 0 : (random.nextDouble() - 0.5) * 0.9);
        double y = pos.getY() + 0.5 + dy * SURFACE + (dy != 0 ? 0 : (random.nextDouble() - 0.5) * 0.9);
        double z = pos.getZ() + 0.5 + dz * SURFACE + (dz != 0 ? 0 : (random.nextDouble() - 0.5) * 0.9);
        engine.createParticle(type, x, y, z,
                dx * speed + (random.nextDouble() - 0.5) * scatter * (dx != 0 ? 0.2 : 2),
                dy * speed + (random.nextDouble() - 0.5) * scatter * (dy != 0 ? 0.2 : 2),
                dz * speed + (random.nextDouble() - 0.5) * scatter * (dz != 0 ? 0.2 : 2));
    }
}
