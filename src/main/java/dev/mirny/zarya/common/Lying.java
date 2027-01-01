package dev.mirny.zarya.common;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class Lying {
    public static final double LENGTH = 1.8;

    private Lying() {
    }

    public static float yawForHead(float headYaw) {
        return 90 - headYaw;
    }

    public static void place(Entity body, double x, double y, double z, float headYaw, Entity.MoveFunction move) {
        float yaw = yawForHead(headYaw);
        if (body instanceof LivingEntity living) {
            living.yBodyRot = yaw;
            living.yBodyRotO = yaw;
        }
        if (!(body instanceof net.minecraft.world.entity.player.Player)) {
            body.setYRot(yaw);
            body.yRotO = yaw;
            body.setYHeadRot(yaw);
        }
        double rad = Math.toRadians(headYaw);
        move.accept(body, x + Math.sin(rad) * LENGTH / 2, y, z - Math.cos(rad) * LENGTH / 2);
    }
}
