package dev.mirny.zarya.common;

import dev.mirny.zarya.entity.SleeperEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;

public final class Holding {
    private static final double PULL_IN = 0.23;
    private static final double PULL_DOWN = 0.22;

    private Holding() {
    }

    public static boolean canHold(Entity target) {
        return target instanceof LivingEntity living && living.isAlive() && !living.isSpectator() && !(target instanceof ArmorStand) && !(target instanceof SleeperEntity)
                && target.getBbHeight() < 2.4F && target.getBbWidth() < 1.2F && target.getPassengers().isEmpty();
    }

    public static boolean byNeck(Entity rider) {
        return rider instanceof LivingEntity && !(rider instanceof SleeperEntity) && rider.getPose() != Pose.SLEEPING && rider.getPose() != Pose.SWIMMING;
    }

    public static Vec3 at(Entity holder, Entity held, int ticks, int breakTicks) {
        double yaw = Math.toRadians(holder.getYRot() + NeckBreak.swing(breakTicks));
        double pull = NeckBreak.pull(breakTicks);
        double forward = HeldPose.FORWARD - PULL_IN * pull;
        double up = Math.max(0.0, HeldPose.feet(held.getEyeHeight(), ticks) - PULL_DOWN * pull);
        return new Vec3(holder.getX() - Math.sin(yaw) * forward, holder.getY() + up, holder.getZ() + Math.cos(yaw) * forward);
    }
}
