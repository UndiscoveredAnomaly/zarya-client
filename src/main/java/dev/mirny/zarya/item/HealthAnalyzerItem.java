package dev.mirny.zarya.item;

import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.entity.SleeperEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class HealthAnalyzerItem extends Item {
    private static final int COOLDOWN_TICKS = 10;

    public HealthAnalyzerItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (entity instanceof Player || entity instanceof SleeperEntity) scan(player, entity, false);
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        scan(player, player, player.isSecondaryUseActive());
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Player) && !(target instanceof SleeperEntity)) return InteractionResult.PASS;
        scan(player, target, true);
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    private void scan(Player medic, Entity patient, boolean chemicals) {
        if (medic.level().isClientSide || medic.getCooldowns().isOnCooldown(this)) return;
        medic.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        ServerLogic.get().analyze(medic, patient, chemicals);
    }
}
