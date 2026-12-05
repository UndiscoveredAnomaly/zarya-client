package dev.mirny.zarya.client;

import dev.mirny.zarya.ModParticles;
import dev.mirny.zarya.block.MrsaExhaustBE;
import dev.mirny.zarya.block.MrsaExhaustBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class MrsaExhaustEffects {
    private static final double MOUTH = 0.55;

    private MrsaExhaustEffects() {
    }

    private static long countedTick = Long.MIN_VALUE;
    private static int seen;
    private static int lastCount;

    public static void tick(Level level, BlockPos pos, BlockState state, MrsaExhaustBE be) {
        int exhausts = countExhausts(level);
        MrsaLook look = MrsaLook.now();
        if (look.smoke() <= 0 && look.fire() <= 0) return;
        MrsaExhaustBudget budget = MrsaExhaustBudget.of(look.smoke(), look.fire(), exhausts);
        ParticleEngine engine = Minecraft.getInstance().particleEngine;

        Direction way = state.getValue(MrsaExhaustBlock.FACING);
        double dx = way.getStepX(), dy = way.getStepY(), dz = way.getStepZ();
        double x = pos.getX() + 0.5 + dx * MOUTH;
        double y = pos.getY() + 0.5 + dy * MOUTH;
        double z = pos.getZ() + 0.5 + dz * MOUTH;
        RandomSource random = level.random;
        double speed = look.speed();
        for (int n = count(random, budget.smoke()); n > 0; n--) {
            double rise = way == Direction.DOWN ? 0 : (0.02 + random.nextFloat() * 0.03) * speed;
            spawn(engine, ModParticles.MRSA_SMOKE.get(), budget.size(), x + spread(random, dx, 0.14), y + spread(random, dy, 0.14), z + spread(random, dz, 0.14),
                    dx * 0.1 * speed + jitter(random, 0.03 * speed), dy * 0.1 * speed + rise, dz * 0.1 * speed + jitter(random, 0.03 * speed));
        }
        for (int n = count(random, budget.fire()); n > 0; n--) {
            spawn(engine, ModParticles.MRSA_FLAME.get(), budget.size(), x + spread(random, dx, 0.1), y + spread(random, dy, 0.1), z + spread(random, dz, 0.1),
                    dx * 0.16 * speed + jitter(random, 0.02 * speed), dy * 0.16 * speed + jitter(random, 0.02 * speed),
                    dz * 0.16 * speed + jitter(random, 0.02 * speed));
        }
    }

    private static void spawn(ParticleEngine engine, SimpleParticleType type, float size, double x, double y, double z, double vx, double vy, double vz) {
        Particle particle = engine.createParticle(type, x, y, z, vx, vy, vz);
        if (particle != null && size > 1) particle.scale(size);
    }

    private static int countExhausts(Level level) {
        long now = level.getGameTime();
        if (now != countedTick) {
            lastCount = seen;
            seen = 0;
            countedTick = now;
        }
        seen++;
        return Math.max(lastCount, seen);
    }

    static int count(RandomSource random, float rate) {
        int whole = (int) rate;
        return whole + (random.nextFloat() < rate - whole ? 1 : 0);
    }

    private static double spread(RandomSource random, double axisStep, double amount) {
        return axisStep != 0 ? 0 : jitter(random, amount);
    }

    private static double jitter(RandomSource random, double amount) {
        return (random.nextDouble() - 0.5) * 2 * amount;
    }
}
