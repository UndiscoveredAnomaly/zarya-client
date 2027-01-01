package dev.mirny.zarya.mixin;

import dev.mirny.zarya.common.Holding;
import dev.mirny.zarya.common.Lying;
import dev.mirny.zarya.common.NeckBreak;
import dev.mirny.zarya.common.NeckHolder;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Player.class)
public abstract class PlayerHoldMixin extends LivingEntity implements NeckHolder {
    @Unique
    private static final double SHOULDER = 1.35;
    @Unique
    private static final double BEHIND = 0.15;
    @Unique
    private int zarya$heldId = -1;
    @Unique
    private int zarya$heldFrom;
    @Unique
    private int zarya$heldLast;
    @Unique
    private float zarya$heldYaw;
    @Unique
    private int zarya$breakFrom = -1;

    private PlayerHoldMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void zarya$breakNeck() {
        zarya$breakFrom = tickCount;
    }

    @Override
    public int zarya$breakTicks() {
        return zarya$breakFrom < 0 ? -1 : tickCount - zarya$breakFrom;
    }

    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) {
        if (!Holding.byNeck(rider)) {
            double rad = Math.toRadians(yBodyRot);
            Lying.place(rider, getX() + Math.sin(rad) * BEHIND, getY() + SHOULDER, getZ() - Math.cos(rad) * BEHIND, yBodyRot + 90, move);
            return;
        }
        float yaw = getYRot();
        if (zarya$heldId != rider.getId() || tickCount - zarya$heldLast > 2) {
            zarya$heldId = rider.getId();
            zarya$heldFrom = tickCount;
            zarya$heldYaw = yaw;
            zarya$breakFrom = -1;
        }
        zarya$heldLast = tickCount;
        int breaking = zarya$breakTicks();
        float facing = yaw + NeckBreak.swing(breaking);
        float turned = Mth.wrapDegrees(facing - zarya$heldYaw);
        zarya$heldYaw = facing;
        setYBodyRot(yaw);
        if (rider instanceof Player) {
            rider.setYRot(rider.getYRot() + turned);
            rider.setYHeadRot(rider.getYHeadRot() + turned);
        } else {
            rider.setYRot(facing + 180F);
            rider.setYHeadRot(facing + 180F);
        }
        rider.setYBodyRot(facing + 180F);
        Vec3 at = Holding.at(this, rider, tickCount - zarya$heldFrom, breaking);
        move.accept(rider, at.x, at.y, at.z);
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public Direction getBedOrientation() {
        return getSleepingPos().isPresent() ? super.getBedOrientation() : null;
    }
}
