package dev.mirny.zarya.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class BeaconVisibility {
    static final double SPREAD = 0.3;
    private static final long SAME_FRAME_NANOS = 2_000_000L;

    private static final class State {
        float value = -1;
        long at;
    }

    private static final Map<Long, State> STATES = new HashMap<>();
    private static Level owner;

    private BeaconVisibility() {
    }

    static float visible(Level level, BlockPos pos, Vec3 lamp, Vec3 u, Vec3 v) {
        Entity viewer = Minecraft.getInstance().getCameraEntity();
        if (viewer == null) return 1F;
        if (owner != level) {
            STATES.clear();
            owner = level;
        }
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        int seen = 0;
        if (clear(level, viewer, camera, lamp, pos)) seen++;
        if (clear(level, viewer, camera, lamp.add(u.scale(SPREAD)), pos)) seen++;
        if (clear(level, viewer, camera, lamp.subtract(u.scale(SPREAD)), pos)) seen++;
        if (clear(level, viewer, camera, lamp.add(v.scale(SPREAD)), pos)) seen++;
        if (clear(level, viewer, camera, lamp.subtract(v.scale(SPREAD)), pos)) seen++;
        float target = seen / 5F;

        State state = STATES.computeIfAbsent(pos.asLong(), k -> new State());
        long now = System.nanoTime();
        if (state.value < 0) {
            state.value = target;
            state.at = now;
        } else if (now - state.at > SAME_FRAME_NANOS) {
            state.value = BeaconLightMath.ease(state.value, target, (now - state.at) / 1e9);
            state.at = now;
        }
        return state.value;
    }

    static void reset() {
        STATES.clear();
        owner = null;
    }

    private static boolean clear(Level level, Entity viewer, Vec3 from, Vec3 to, BlockPos own) {
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, viewer));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(own);
    }
}
