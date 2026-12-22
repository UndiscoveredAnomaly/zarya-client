package dev.mirny.zarya.entity;

import dev.mirny.zarya.common.ShiftStamped;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SleeperEntity extends LivingEntity implements ShiftStamped {
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<String> OWNER_NAME = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Byte> MODEL_KIND = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<String> MODEL_HASH = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.STRING);

    private int shiftStamp;

    public SleeperEntity(EntityType<? extends SleeperEntity> type, Level level) {
        super(type, level);
        setInvulnerable(true);
        setPose(Pose.SLEEPING);
    }

    public static AttributeSupplier.Builder attributes() {
        return LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH, 20.0);
    }

    public void setOwner(UUID id, String name) {
        entityData.set(OWNER, Optional.of(id));
        entityData.set(OWNER_NAME, name);
    }

    public Optional<UUID> owner() {
        return entityData.get(OWNER);
    }

    public String ownerName() {
        return entityData.get(OWNER_NAME);
    }

    @Override
    public int shiftStamp() {
        return shiftStamp;
    }

    @Override
    public void setShiftStamp(int shift) {
        shiftStamp = shift;
    }

    @Override
    public boolean expire() {
        discard();
        return true;
    }

    public void setModel(byte kind, String hash) {
        entityData.set(MODEL_KIND, kind);
        entityData.set(MODEL_HASH, hash);
    }

    public byte modelKind() {
        return entityData.get(MODEL_KIND);
    }

    public String modelHash() {
        return entityData.get(MODEL_HASH);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER, Optional.empty());
        builder.define(OWNER_NAME, "");
        builder.define(MODEL_KIND, (byte) 0);
        builder.define(MODEL_HASH, "");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        owner().ifPresent(id -> tag.putUUID("owner", id));
        tag.putString("owner_name", ownerName());
        tag.putByte("model_kind", modelKind());
        tag.putString("model_hash", modelHash());
        tag.putInt(KEY, shiftStamp);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("owner")) entityData.set(OWNER, Optional.of(tag.getUUID("owner")));
        entityData.set(OWNER_NAME, tag.getString("owner_name"));
        entityData.set(MODEL_KIND, tag.getByte("model_kind"));
        entityData.set(MODEL_HASH, tag.getString("model_hash"));
        shiftStamp = tag.getInt(KEY);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return java.util.List.of();
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }
}
