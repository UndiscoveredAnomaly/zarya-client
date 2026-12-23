package dev.mirny.zarya.client;

import dev.mirny.zarya.block.MachineShape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

final class CoolantJet {
    private static final int DROPS = 7;
    private static final double SPEED = 0.42;
    private static final double SPREAD = 0.09;
    private static final float RED = 0.18F;
    private static final float GREEN = 0.86F;
    private static final float BLUE = 1F;
    private static final float MIST = 0.92F;

    private CoolantJet() {
    }

    static void spray(Level level, BlockPos anchor, MachineShape shape, int quarter, boolean upright) {
        double[] out = shape.direction(0, 0, -1, 4 - quarter);
        double[] along = upright ? new double[]{0, 1, 0} : shape.direction(1, 0, 0, 4 - quarter);
        RandomSource random = level.random;
        int leak = 0;
        for (double[] point : shape.points().values()) {
            double[] w = shape.toWorld(point[0], point[1], point[2], quarter);
            double x = anchor.getX() + w[0];
            double y = anchor.getY() + w[1];
            double z = anchor.getZ() + w[2];
            double fan = (leak - (shape.points().size() - 1) / 2.0) * 0.09;
            double lift = leak % 2 == 0 ? 0.16 : -0.02;
            leak++;
            for (int n = 0; n < DROPS; n++) {
                double speed = SPEED * (0.7 + random.nextDouble() * 0.6);
                add(ParticleTypes.SPLASH, x, y, z,
                        (out[0] + along[0] * fan) * speed + random.nextGaussian() * SPREAD * 0.4,
                        lift + along[1] * fan * speed + random.nextGaussian() * SPREAD * 0.6,
                        (out[2] + along[2] * fan) * speed + random.nextGaussian() * SPREAD * 0.4, 1.7F, RED, GREEN, BLUE);
            }
            if (random.nextInt(4) == 0) {
                double speed = SPEED * 0.45;
                add(ParticleTypes.POOF, x, y, z, out[0] * speed + along[0] * fan * speed, lift * 0.3 + along[1] * fan * speed, out[2] * speed + along[2] * fan * speed, 0.35F, MIST, 0.98F, BLUE);
            }
        }
    }

    private static void add(ParticleOptions type, double x, double y, double z, double vx, double vy, double vz, float size,
                            float red, float green, float blue) {
        Particle particle = Minecraft.getInstance().particleEngine.createParticle(type, x, y, z, 0, 0, 0);
        if (particle == null) return;
        particle.setParticleSpeed(vx, vy, vz);
        particle.setColor(red, green, blue);
        particle.scale(size);
    }
}
