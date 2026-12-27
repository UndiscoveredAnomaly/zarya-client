package dev.mirny.zarya.common;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public final class BodyShapes {
    private static final int FORGET_TICKS = 100;

    private record Known(BodyShape shape, int tick) {
    }

    private static final Map<Entity, Known> KNOWN = Collections.synchronizedMap(new WeakHashMap<>());

    private BodyShapes() {
    }

    public static void put(Player player, BodyShape shape) {
        if (shape == null || shape.eyes() <= 0) KNOWN.remove(player);
        else KNOWN.put(player, new Known(shape, player.tickCount));
    }

    public static BodyShape of(Entity entity) {
        if (!(entity instanceof Player player) || KNOWN.isEmpty()) return null;
        Known known = KNOWN.get(player);
        if (known == null || player.tickCount - known.tick > FORGET_TICKS) return null;
        Pose pose = player.getPose();
        return pose == Pose.STANDING || pose == Pose.CROUCHING ? known.shape : null;
    }

    public static AABB box(Entity entity, AABB plain) {
        BodyShape shape = of(entity);
        if (shape == null) return plain;
        double yaw = Math.toRadians(((Player) entity).yBodyRot);
        double half = shape.halfWidth();
        double forward = shape.headForward();
        return new AABB(entity.getX() - half, entity.getY(), entity.getZ() - half, entity.getX() + half, entity.getY() + shape.top(), entity.getZ() + half)
                .expandTowards(-Math.sin(yaw) * forward, 0, Math.cos(yaw) * forward);
    }
}
