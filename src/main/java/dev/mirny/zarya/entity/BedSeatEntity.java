package dev.mirny.zarya.entity;

import dev.mirny.zarya.common.Lying;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class BedSeatEntity extends Entity {
    private static final EntityDataAccessor<Boolean> HIDES = SynchedEntityData.defineId(BedSeatEntity.class, EntityDataSerializers.BOOLEAN);

    private BlockPos bed = BlockPos.ZERO;

    public BedSeatEntity(EntityType<? extends BedSeatEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public BlockPos bed() {
        return bed;
    }

    public boolean hides() {
        return entityData.get(HIDES);
    }

    public void setHides(boolean hides) {
        entityData.set(HIDES, hides);
    }

    public static boolean hidden(Entity rider) {
        return rider.getVehicle() instanceof BedSeatEntity seat && seat.hides();
    }

    public void setBed(BlockPos pos) {
        bed = pos.immutable();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(HIDES, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        bed = BlockPos.of(tag.getLong("bed"));
        setHides(tag.getBoolean("hides"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putLong("bed", bed.asLong());
        tag.putBoolean("hides", hides());
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount > 20 && getPassengers().isEmpty()) discard();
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
        Lying.place(rider, getX(), getY(), getZ(), getYRot(), move);
    }
}
