package dev.mirny.zarya.entity;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.Lying;
import dev.mirny.zarya.common.ServerLogic;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class StretcherEntity extends Entity {
    private static final double DECK = 12.4 / 16;
    private static final double GRAVITY = 0.06;
    private static final double FOLLOW = 1.7;
    private static final double LOSE = 6;

    private UUID puller;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYaw;

    public StretcherEntity(EntityType<? extends StretcherEntity> type, Level level) {
        super(type, level);
    }

    public UUID puller() {
        return puller;
    }

    public void setPuller(UUID id) {
        puller = id;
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
    public float maxUpStep() {
        return 1;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public float getPickRadius() {
        return 0.3F;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(1);
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(ZaryaMod.STRETCHER_ITEM.get());
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYaw = yaw;
        lerpSteps = steps;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (lerpSteps > 0) {
                lerpPositionAndRotationStep(lerpSteps, lerpX, lerpY, lerpZ, lerpYaw, 0);
                lerpSteps--;
            }
            return;
        }
        Vec3 step = follow();
        double fall = onGround() ? -GRAVITY : getDeltaMovement().y - GRAVITY;
        setDeltaMovement(0, Math.max(-2, fall), 0);
        move(MoverType.SELF, new Vec3(step.x, getDeltaMovement().y, step.z));
        if (onGround()) setDeltaMovement(Vec3.ZERO);
    }

    private Vec3 follow() {
        if (puller == null) return Vec3.ZERO;
        Player player = level().getPlayerByUUID(puller);
        if (player == null || player.isSpectator() || !player.isAlive() || player.distanceTo(this) > LOSE) {
            puller = null;
            return Vec3.ZERO;
        }
        double dx = player.getX() - getX();
        double dz = player.getZ() - getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        if (flat <= FOLLOW) return Vec3.ZERO;
        float towards = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90;
        setYRot(Mth.rotLerp(0.35F, getYRot(), towards));
        double pull = (flat - FOLLOW) / flat;
        return new Vec3(dx * pull, 0, dz * pull);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (!level().isClientSide) ServerLogic.get().stretcherUse(this, player);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && source.getDirectEntity() instanceof Player player && player.isCreative()) {
            ejectPassengers();
            discard();
            return true;
        }
        return false;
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
        Lying.place(rider, getX(), getY() + DECK, getZ(), getYRot(), move);
    }
}
