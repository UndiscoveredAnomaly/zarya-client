package dev.mirny.zarya.block;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.common.ThermitePatch;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ThermiteGroup {
    private static final int[] LIGHT = {0, 6, 9, 12, 15};

    private ThermiteGroup() {
    }

    public static int light(int heat) {
        return LIGHT[Math.max(0, Math.min(LIGHT.length - 1, heat))];
    }

    public record Patch(BlockPos origin, Direction.Axis axis, int width, int height, ThermitePatch.Verdict verdict) {
    }

    public static Direction u(Direction.Axis axis) {
        return axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
    }

    public static Direction v(Direction.Axis axis) {
        return axis == Direction.Axis.Y ? Direction.SOUTH : Direction.UP;
    }

    public static Patch find(BlockGetter level, BlockPos start, Direction.Axis axis) {
        Direction u = u(axis);
        Direction v = v(axis);
        ThermitePatch patch = ThermitePatch.find((du, dv) -> {
            BlockState state = level.getBlockState(start.relative(u, du).relative(v, dv));
            return state.getBlock() instanceof ThermitePanelBlock && state.getValue(ThermitePanelBlock.PHASE) == ThermitePhase.INTACT;
        });
        return new Patch(start.relative(u, patch.minU()).relative(v, patch.minV()), axis, patch.width(), patch.height(), patch.verdict());
    }

    public static List<ThermitePanelBE> members(Level level, Patch patch) {
        List<ThermitePanelBE> found = new ArrayList<>();
        for (int x = 0; x < patch.width(); x++) {
            for (int y = 0; y < patch.height(); y++) {
                if (level.getBlockEntity(patch.origin().relative(u(patch.axis()), x).relative(v(patch.axis()), y)) instanceof ThermitePanelBE part) found.add(part);
            }
        }
        return found;
    }

    public static void pour(Level level, Patch patch, Direction side, long seed) {
        for (int x = 0; x < patch.width(); x++) {
            for (int y = 0; y < patch.height(); y++) {
                if (level.getBlockEntity(patch.origin().relative(u(patch.axis()), x).relative(v(patch.axis()), y)) instanceof ThermitePanelBE part) {
                    part.pour(patch.axis(), x, y, patch.width(), patch.height(), side, seed);
                }
            }
        }
    }

    public static List<ThermitePanelBE> parts(Level level, ThermitePanelBE any) {
        List<ThermitePanelBE> found = new ArrayList<>();
        BlockPos origin = any.origin();
        for (int x = 0; x < any.gw(); x++) {
            for (int y = 0; y < any.gh(); y++) {
                BlockPos at = origin.relative(u(any.axis()), x).relative(v(any.axis()), y);
                if (level.getBlockEntity(at) instanceof ThermitePanelBE part && part.axis() == any.axis() && part.seed() == any.seed()
                        && part.gx() == x && part.gy() == y && part.gw() == any.gw() && part.gh() == any.gh()) {
                    found.add(part);
                }
            }
        }
        return found;
    }

    public static Vec3 point(ThermitePanelBE be, double a, double y, double t) {
        BlockPos origin = be.origin();
        Direction u = u(be.axis());
        Direction v = v(be.axis());
        Direction n = be.poured();
        double depth = n.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1 - t : t;
        double[] at = {0, 0, 0};
        at[u.getAxis().ordinal()] = a;
        at[v.getAxis().ordinal()] = y;
        at[n.getAxis().ordinal()] = depth;
        return new Vec3(origin.getX() + at[0], origin.getY() + at[1], origin.getZ() + at[2]);
    }

    public static void set(Level level, List<ThermitePanelBE> parts, ThermitePhase phase, int heat) {
        for (ThermitePanelBE part : parts) {
            BlockState state = part.getBlockState();
            BlockState next = state.setValue(ThermitePanelBlock.PHASE, phase).setValue(ThermitePanelBlock.HEAT, heat);
            if (next != state) level.setBlock(part.getBlockPos(), next, net.minecraft.world.level.block.Block.UPDATE_ALL);
        }
    }

    public static void ignite(ServerLevel level, ThermitePanelBE any, Direction side) {
        List<ThermitePanelBE> parts = parts(level, any);
        for (ThermitePanelBE part : parts) part.burn(level.getGameTime());
        set(level, parts, ThermitePhase.BURNING, 1);
        play(level, point(any, any.gw() / 2.0, any.gh() / 2.0, 0), ModSounds.THERMITE_IGNITE.get(), 1.4F, 1.0F);
    }

    public static void weld(ServerLevel level, ThermitePanelBE any) {
        List<ThermitePanelBE> parts = parts(level, any);
        for (ThermitePanelBE part : parts) part.reset();
        set(level, parts, ThermitePhase.INTACT, 0);
    }

    private static void play(ServerLevel level, Vec3 at, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, at.x, at.y, at.z, sound, SoundSource.BLOCKS, volume, pitch);
    }

    public static double progress(ThermitePanelBE controller, long now) {
        return Math.min(1, Math.max(0, (now - controller.burnStart()) / (double) ThermiteBurn.BURN_TICKS));
    }

    public static void tick(ServerLevel level, ThermitePanelBE controller) {
        BlockState state = controller.getBlockState();
        if (!(state.getBlock() instanceof ThermitePanelBlock)) return;
        ThermitePhase phase = state.getValue(ThermitePanelBlock.PHASE);
        long now = level.getGameTime();
        if (phase == ThermitePhase.BURNING) burning(level, controller, now);
        else if (phase == ThermitePhase.OPEN) cooling(level, controller, now);
    }

    private static void burning(ServerLevel level, ThermitePanelBE c, long now) {
        double p = progress(c, now);
        List<ThermitePanelBE> parts = parts(level, c);
        if (p >= 1) {
            for (ThermitePanelBE part : parts) part.open(now);
            set(level, parts, ThermitePhase.OPEN, 2);
            play(level, point(c, c.gw() / 2.0, c.gh() / 2.0, 0.5), ModSounds.THERMITE_HISS.get(), 1.6F, 1.0F);
            return;
        }
        int heat = p < 0.25 ? 1 : p < 0.5 ? 2 : p < 0.75 ? 3 : 4;
        if (c.getBlockState().getValue(ThermitePanelBlock.HEAT) != heat) set(level, parts, ThermitePhase.BURNING, heat);
        double started = p / ThermiteBurn.SPREAD;
        double nearlyThrough = (p - ThermiteBurn.DIG * 0.8) / ThermiteBurn.SPREAD;
        Direction near = c.poured();

        if (now % 2 == 0) {
            for (int i = 0; i < 2; i++) {
                Vec3 at = onHole(c, level, started, -0.05);
                if (at == null) continue;
                level.sendParticles(i == 0 ? ParticleTypes.FLAME : ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 1, 0.06, 0.06, 0.06, 0.012);
            }
            Vec3 smoke = onHole(c, level, started, -0.05);
            if (smoke != null) level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, smoke.x, smoke.y, smoke.z, 0, 0, 0.06, 0, 0.4);
        }
        if (p >= ThermiteBurn.SPARKS_FROM && now % 2 == 0) {
            Vec3 at = onHole(c, level, nearlyThrough, 1.05);
            if (at != null) {
                Direction out = near.getOpposite();
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 0, out.getStepX(), out.getStepY() + 0.25, out.getStepZ(), 0.3);
                if (level.random.nextInt(3) == 0) level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 1, 0.05, 0.05, 0.05, 0.0);
            }
        }
        int crackle = c.crackleTimer() - 1;
        if (crackle <= 0) {
            int i = c.nextCrackle() % ModSounds.THERMITE_CRACKLE.size();
            Vec3 at = point(c, c.gw() / 2.0, c.gh() / 2.0, -0.1);
            play(level, at, ModSounds.THERMITE_CRACKLE.get(i).get(), 1.4F, 1.0F);
            crackle = ModSounds.THERMITE_CRACKLE_TICKS[i];
        }
        c.setCrackleTimer(crackle);
        int spark = c.sparkTimer() - 1;
        if (p >= ThermiteBurn.SPARKS_FROM && spark <= 0) {
            int i = c.nextSpark() % ModSounds.THERMITE_SPARKS.size();
            Vec3 at = point(c, c.gw() / 2.0, c.gh() / 2.0, 1.1);
            play(level, at, ModSounds.THERMITE_SPARKS.get(i).get(), 1.0F, 1.0F);
            spark = ModSounds.THERMITE_SPARKS_TICKS[i];
        }
        c.setSparkTimer(spark);
        if (p > 0.3 && now % 10 == 0) scorch(level, c, 3);
    }

    private static void cooling(ServerLevel level, ThermitePanelBE c, long now) {
        long since = now - c.openedAt();
        int heat = since < ThermiteBurn.COOL_TICKS / 2 ? 2 : since < ThermiteBurn.COOL_TICKS ? 1 : 0;
        List<ThermitePanelBE> parts = parts(level, c);
        if (c.getBlockState().getValue(ThermitePanelBlock.HEAT) != heat) set(level, parts, ThermitePhase.OPEN, heat);
        if (heat >= 2 && now % 10 == 0) scorch(level, c, 2);
    }

    private static void scorch(ServerLevel level, ThermitePanelBE c, int seconds) {
        Vec3 from = point(c, 0, 0, -0.8);
        Vec3 to = point(c, c.gw(), c.gh(), 1.8);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(0.1))) entity.igniteForSeconds(seconds);
    }

    private static Vec3 onHole(ThermitePanelBE c, ServerLevel level, double reach, double depth) {
        int width = c.gw();
        int height = c.gh();
        for (int tries = 0; tries < 8; tries++) {
            int cx = level.random.nextInt(width * ThermiteBurn.CELLS);
            int cy = level.random.nextInt(height * ThermiteBurn.CELLS);
            if (ThermiteBurn.distance(c.seed(), width, height, cx, cy) < reach) {
                double a = (cx + level.random.nextDouble()) / ThermiteBurn.CELLS;
                double y = (cy + level.random.nextDouble()) / ThermiteBurn.CELLS;
                return point(c, a, y, depth);
            }
        }
        return null;
    }
}
