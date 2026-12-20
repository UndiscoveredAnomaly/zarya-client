package dev.mirny.zarya.item;

import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.tablet.TabletKind;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionHand;

public class TabletItem extends Item {
    private final TabletKind kind;

    public TabletItem(Properties properties, TabletKind kind) {
        super(properties);
        this.kind = kind;
    }

    public TabletKind kind() {
        return kind;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) ClientLogic.get().openTablet(kind);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
