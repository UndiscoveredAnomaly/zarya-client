package dev.mirny.zarya.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CryoSeatEntity extends Entity {
    private static final float LOOK = 80;

    private Vec3 exit;

    public CryoSeatEntity(EntityType<? extends CryoSeatEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public void setExit(Vec3 at) {
        exit = at;
    }

    public Vec3 exit() {
        return exit == null ? position() : exit;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount > 1 && getPassengers().isEmpty()) discard();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().isEmpty();
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) {
        if (rider instanceof LivingEntity living) {
            living.yBodyRot = getYRot();
            living.yBodyRotO = getYRot();
        }
        move.accept(rider, getX(), getY(), getZ());
    }

    @Override
    public void onPassengerTurned(Entity rider) {
        float turned = Mth.wrapDegrees(rider.getYRot() - getYRot());
        float allowed = Mth.clamp(turned, -LOOK, LOOK);
        rider.yRotO += allowed - turned;
        rider.setYRot(rider.getYRot() + allowed - turned);
        rider.setYHeadRot(rider.getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity rider) {
        return exit != null && level().noCollision(rider, rider.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(exit)) ? exit : super.getDismountLocationForPassenger(rider);
    }
}
