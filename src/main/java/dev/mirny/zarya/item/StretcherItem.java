package dev.mirny.zarya.item;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.entity.StretcherEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class StretcherItem extends Item {
    public StretcherItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK || hit.getDirection() != Direction.UP) return InteractionResultHolder.pass(stack);
        StretcherEntity stretcher = ZaryaMod.STRETCHER.get().create(level);
        if (stretcher == null) return InteractionResultHolder.pass(stack);
        Vec3 at = hit.getLocation();
        stretcher.moveTo(at.x, at.y, at.z, player.getYRot(), 0);
        if (!level.noCollision(stretcher, stretcher.getBoundingBox().deflate(1.0E-3))) return InteractionResultHolder.fail(stack);
        if (!level.isClientSide) {
            level.addFreshEntity(stretcher);
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
