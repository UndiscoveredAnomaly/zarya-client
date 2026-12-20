package dev.mirny.zarya.item;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.Department;
import dev.mirny.zarya.access.RemoteMode;
import dev.mirny.zarya.block.KeycardReaderBlock;
import dev.mirny.zarya.common.ServerLogic;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class DoorRemoteItem extends Item {
    private final Department department;

    public DoorRemoteItem(Properties properties, Department department) {
        super(properties);
        this.department = department;
    }

    public Department department() {
        return department;
    }

    public static RemoteMode mode(ItemStack stack) {
        return stack.getOrDefault(ZaryaMod.REMOTE_MODE.get(), RemoteMode.OPEN);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        act(level, player, stack, null);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        boolean reader = context.getLevel().getBlockState(context.getClickedPos()).getBlock() instanceof KeycardReaderBlock;
        if (!reader && !player.isShiftKeyDown()) return InteractionResult.PASS;
        act(context.getLevel(), player, context.getItemInHand(), reader ? context.getClickedPos() : null);
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    private void act(Level level, Player player, ItemStack stack, BlockPos clicked) {
        if (level.isClientSide) return;
        if (player.isShiftKeyDown()) {
            RemoteMode next = mode(stack).next();
            stack.set(ZaryaMod.REMOTE_MODE.get(), next);
            player.displayClientMessage(Component.literal("Mode: " + next.label()), true);
            return;
        }
        ServerLogic.get().doorRemote(level, player, department, mode(stack), clicked);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.literal("Mode: " + mode(stack).label()).withStyle(ChatFormatting.GRAY));
        lines.add(Component.literal("Shift + right-click to change mode").withStyle(ChatFormatting.DARK_GRAY));
    }
}
