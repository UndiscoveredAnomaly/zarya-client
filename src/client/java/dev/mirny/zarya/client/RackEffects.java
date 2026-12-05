package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.block.RackBE;
import dev.mirny.zarya.block.RackBlock;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class RackEffects {
    private RackEffects() {
    }

    public static void tick(Level level, BlockPos pos, BlockState state, RackBE be) {
        double t = RackFire.sinceP3(ClientState.get(), ClientState.p4Clock());
        if (t < 0) return;
        RackFire.Burn burn = RackFire.of(pos.asLong(), t);
        if (burn.none()) return;
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        if (!camera.isInitialized()) return;
        Vec3 eye = camera.getPosition();
        Vector3f look = camera.getLookVector();
        if (!RackCulling.worthIt(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, eye.x, eye.y, eye.z, look.x, look.y, look.z)) return;

        Direction front = state.getValue(RackBlock.FACING);
        Direction across = front.getClockWise();
        RandomSource random = level.random;
        double cx = pos.getX() + 0.5;
        double cz = pos.getZ() + 0.5;
        for (int n = count(random, burn.smoke() / 20F); n > 0; n--) {
            level.addParticle(ParticleTypes.LARGE_SMOKE, cx + jitter(random, 0.35), pos.getY() + 2.03, cz + jitter(random, 0.35),
                    jitter(random, 0.015), 0.05 + random.nextDouble() * 0.04, jitter(random, 0.015));
        }
        double fx = cx + front.getStepX() * 0.53;
        double fz = cz + front.getStepZ() * 0.53;
        double fy = pos.getY() + 28.15 / 16;
        double reach = 0.1 + 0.8 * Math.min(1, burn.flame() / RackFire.FLAME_MAX);
        for (int n = count(random, burn.flame() / 20F); n > 0; n--) {
            double side = jitter(random, 0.34);
            level.addParticle(ParticleTypes.FLAME, fx + across.getStepX() * side, fy - random.nextDouble() * reach + 0.1, fz + across.getStepZ() * side,
                    front.getStepX() * 0.012 + jitter(random, 0.006), 0.02 + random.nextDouble() * 0.02, front.getStepZ() * 0.012 + jitter(random, 0.006));
            if (random.nextInt(2) == 0) {
                level.addParticle(ParticleTypes.SMOKE, fx + across.getStepX() * side, fy + 0.1, fz + across.getStepZ() * side,
                        front.getStepX() * 0.02, 0.03, front.getStepZ() * 0.02);
            }
        }
        for (int n = count(random, burn.sparks() / 20F); n > 0; n--) {
            double side = jitter(random, 0.4);
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, fx + across.getStepX() * side, pos.getY() + 0.4 + random.nextDouble() * 1.5, fz + across.getStepZ() * side,
                    front.getStepX() * 0.05 + jitter(random, 0.03), jitter(random, 0.03), front.getStepZ() * 0.05 + jitter(random, 0.03));
        }
    }

    static int count(RandomSource random, float rate) {
        int whole = (int) rate;
        return whole + (random.nextFloat() < rate - whole ? 1 : 0);
    }

    private static double jitter(RandomSource random, double amount) {
        return (random.nextDouble() - 0.5) * 2 * amount;
    }
}
