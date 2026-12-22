package dev.mirny.zarya.item;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.block.MachineBlock;
import dev.mirny.zarya.common.ToolKind;
import dev.mirny.zarya.common.ToolUse;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;

public class ToolItem extends Item {
    public static final TagKey<Block> PRYABLE_DOORS = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "pryable_doors"));

    private final ToolKind kind;

    public ToolItem(Properties properties, ToolKind kind) {
        super(properties);
        this.kind = kind;
    }

    public ToolKind kind() {
        return kind;
    }

    public static int mode(ItemStack stack) {
        CustomModelData data = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        return data == null ? 0 : data.value();
    }

    public static boolean does(ItemStack stack, ToolUse use) {
        return stack.getItem() instanceof ToolItem tool && tool.kind.does(use, mode(stack));
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return level.getBlockState(pos).getBlock() instanceof MachineBlock
                && (does(stack, ToolUse.SCREW) || does(stack, ToolUse.WRENCH));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        boolean forcing = does(context.getItemInHand(), ToolUse.PRY)
                && context.getLevel().getBlockState(context.getClickedPos()).is(PRYABLE_DOORS);
        return forcing ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!kind.switches() || !player.isSecondaryUseActive()) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide) {
            int mode = mode(stack) == 0 ? 1 : 0;
            stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(mode));
            level.playSound(null, player.blockPosition(), ModSounds.tool(switch (kind.switchSound) {
                case "welder" -> mode == 1 ? "welder_on" : "welder_off";
                case "drill" -> "change_drill";
                default -> "change_jaws";
            }), SoundSource.PLAYERS, 0.8F, 1.0F);
            player.displayClientMessage(Component.translatable("item.zarya." + kind.id + ".mode" + mode), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
