package dev.mirny.zarya.client;

import dev.mirny.zarya.block.CblExhaustBE;
import dev.mirny.zarya.block.CblGasPoints;
import dev.mirny.zarya.block.FuelLineBE;
import dev.mirny.zarya.block.FuelLineBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class CblGasEffects {
    private CblGasEffects() {
    }

    public static void fuelLine(Level level, BlockPos pos, BlockState state, FuelLineBE be) {
        if (!be.burst) return;
        RandomSource r = level.random;
        Vec3 at = CblGasPoints.line(pos, state.getValue(FuelLineBlock.FACING), CblGasPoints.LINE_RUPTURE);
        if (!be.venting) {
            if (r.nextInt(12) == 0) level.addParticle(ParticleTypes.SMOKE, at.x + jitter(r, 0.1), at.y, at.z + jitter(r, 0.1), 0, -0.01, 0);
            return;
        }
        Vec3 down = new Vec3(0, -1, 0);
        for (int n = 0; n < 4; n++) jet(level, r, ParticleTypes.CLOUD, at, down, 0.22, 0.09, 0.12);
        if (r.nextInt(2) == 0) jet(level, r, ParticleTypes.LARGE_SMOKE, at, down, 0.12, 0.05, 0.1);
    }

    public static void exhaust(Level level, BlockPos pos, BlockState state, CblExhaustBE be) {
        if (!be.venting && !be.purging) return;
        RandomSource r = level.random;
        Vec3 mouth = CblGasPoints.exhaustMouth(pos, state);
        Vec3 normal = CblGasPoints.exhaustNormal(state);
        if (be.venting) {
            for (int n = 0; n < 5; n++) farJet(level, r, ParticleTypes.CLOUD, mouth, normal, 0.32, 0.1, 0.32);
            farJet(level, r, ParticleTypes.LARGE_SMOKE, mouth, normal, 0.18, 0.06, 0.3);
        }
        if (be.purging) {
            if (r.nextInt(2) == 0) farJet(level, r, ParticleTypes.CLOUD, mouth, normal, 0.045, 0.015, 0.3);
            if (r.nextInt(3) == 0) farJet(level, r, ParticleTypes.WHITE_SMOKE, mouth, normal, 0.03, 0.01, 0.32);
        }
    }

    private static void farJet(Level level, RandomSource r, ParticleOptions type, Vec3 at, Vec3 dir, double speed, double spread, double area) {
        ParticleStatus wanted = Minecraft.getInstance().options.particles().get();
        if (wanted == ParticleStatus.MINIMAL || wanted == ParticleStatus.DECREASED && r.nextInt(3) == 0) return;
        double v = speed * (0.7 + 0.6 * r.nextDouble());
        level.addParticle(type, true, at.x + jitter(r, area), at.y + jitter(r, area * 0.5), at.z + jitter(r, area),
                dir.x * v + jitter(r, spread), dir.y * v + jitter(r, spread), dir.z * v + jitter(r, spread));
    }

    private static void jet(Level level, RandomSource r, ParticleOptions type, Vec3 at, Vec3 dir, double speed, double spread, double area) {
        double v = speed * (0.7 + 0.6 * r.nextDouble());
        level.addParticle(type, at.x + jitter(r, area), at.y + jitter(r, area * 0.5), at.z + jitter(r, area),
                dir.x * v + jitter(r, spread), dir.y * v + jitter(r, spread), dir.z * v + jitter(r, spread));
    }

    private static double jitter(RandomSource r, double amount) {
        return (r.nextDouble() - 0.5) * 2 * amount;
    }
}
