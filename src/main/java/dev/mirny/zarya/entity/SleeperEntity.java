package dev.mirny.zarya.entity;

import dev.mirny.zarya.common.Lying;
import dev.mirny.zarya.common.ShiftStamped;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class SleeperEntity extends LivingEntity implements ShiftStamped {
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<String> OWNER_NAME = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Byte> MODEL_KIND = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<String> MODEL_HASH = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.STRING);

    private static final EntityDataAccessor<Boolean> DEAD = SynchedEntityData.defineId(SleeperEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int BELONGINGS = 45;
    private static final Pose SLUMP = Pose.CROUCHING;
    private static final EntityDimensions SLUMPED = EntityDimensions.scalable(0.7F, 1.5F).withEyeHeight(1.2F);
    private static final int FEET = Inventory.INVENTORY_SIZE;

    private final SimpleContainer belongings = new SimpleContainer(BELONGINGS) {
        @Override
        public boolean stillValid(Player player) {
            return !isRemoved() && player.distanceToSqr(SleeperEntity.this) <= 64;
        }
    };
    private String shownName = "";
    private String gameMode = "";
    private int shiftStamp;
    private final NonNullList<ItemStack> worn = NonNullList.withSize(4, ItemStack.EMPTY);

    public SleeperEntity(EntityType<? extends SleeperEntity> type, Level level) {
        super(type, level);
        setPose(Pose.SLEEPING);
        blocksBuilding = false;
    }

    public SimpleContainer belongings() {
        return belongings;
    }

    public boolean dead() {
        return entityData.get(DEAD);
    }

    public void setDead(boolean dead) {
        entityData.set(DEAD, dead);
        setInvulnerable(false);
        if (dead) setSlumped(false);
    }

    public boolean slumped() {
        return getPose() == SLUMP;
    }

    public boolean inPod() {
        return getVehicle() instanceof CryoSeatEntity;
    }

    public void setSlumped(boolean slumped) {
        setPose(slumped ? SLUMP : Pose.SLEEPING);
    }

    public String shownName() {
        return shownName.isEmpty() ? ownerName() : shownName;
    }

    public void setShownName(String name) {
        shownName = name;
    }

    public String gameMode() {
        return gameMode;
    }

    public void setGameMode(String mode) {
        gameMode = mode;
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
        builder.define(DEAD, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        owner().ifPresent(id -> tag.putUUID("owner", id));
        tag.putString("owner_name", ownerName());
        tag.putByte("model_kind", modelKind());
        tag.putString("model_hash", modelHash());
        tag.putInt(KEY, shiftStamp);
        tag.putBoolean("dead_body", dead());
        tag.putBoolean("slumped", slumped());
        tag.putString("shown_name", shownName);
        tag.putString("game_mode", gameMode);
        tag.put("belongings", ContainerHelper.saveAllItems(new CompoundTag(), belongings.getItems(), registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("owner")) entityData.set(OWNER, Optional.of(tag.getUUID("owner")));
        entityData.set(OWNER_NAME, tag.getString("owner_name"));
        entityData.set(MODEL_KIND, tag.getByte("model_kind"));
        entityData.set(MODEL_HASH, tag.getString("model_hash"));
        shiftStamp = tag.getInt(KEY);
        entityData.set(DEAD, tag.getBoolean("dead_body"));
        if (tag.getBoolean("slumped")) setSlumped(true);
        shownName = tag.getString("shown_name");
        gameMode = tag.getString("game_mode");
        ContainerHelper.loadAllItems(tag.getCompound("belongings"), belongings.getItems(), registryAccess());
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean startRiding(Entity vehicle, boolean force) {
        boolean riding = super.startRiding(vehicle, force);
        setSlumped(!dead() && vehicle instanceof CryoSeatEntity);
        return riding;
    }

    @Override
    public Direction getBedOrientation() {
        return null;
    }

    @Override
    public void setYRot(float yaw) {
        super.setYRot(yaw);
        setBoundingBox(makeBoundingBox());
    }

    @Override
    protected AABB makeBoundingBox() {
        if (slumped()) return SLUMPED.makeBoundingBox(position());
        double rad = Math.toRadians(getYRot());
        double hx = -Math.cos(rad) * Lying.LENGTH;
        double hz = Math.sin(rad) * Lying.LENGTH;
        return new AABB(getX() + Math.min(0, hx), getY(), getZ() + Math.min(0, hz), getX() + Math.max(0, hx), getY() + 0.4, getZ() + Math.max(0, hz)).inflate(0.25, 0, 0.25);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(0.4, 1.2, 0.4);
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean canBeHitByProjectile() {
        return true;
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return pose == SLUMP ? SLUMPED : super.getDefaultDimensions(pose);
    }

    @Override
    public Component getName() {
        return ownerName().isEmpty() ? super.getName() : Component.literal(ownerName());
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return dead() ? null : SoundEvents.PLAYER_HURT;
    }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return worn == null ? java.util.List.of() : java.util.List.of(getItemBySlot(EquipmentSlot.FEET), getItemBySlot(EquipmentSlot.LEGS), getItemBySlot(EquipmentSlot.CHEST), getItemBySlot(EquipmentSlot.HEAD));
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR || worn == null) return ItemStack.EMPTY;
        return level().isClientSide ? worn.get(slot.getIndex()) : belongings.getItem(FEET + slot.getIndex());
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR || worn == null) return;
        if (level().isClientSide) worn.set(slot.getIndex(), stack);
        else belongings.setItem(FEET + slot.getIndex(), stack);
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }
}
