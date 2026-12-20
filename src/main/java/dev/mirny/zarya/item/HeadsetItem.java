package dev.mirny.zarya.item;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.HeadsetMenu;
import dev.mirny.zarya.common.chat.HeadsetKind;
import dev.mirny.zarya.common.chat.RadioAccess;
import dev.mirny.zarya.common.chat.RadioKeyType;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;

public class HeadsetItem extends Item {
    private final HeadsetKind kind;

    public HeadsetItem(Properties properties, HeadsetKind kind) {
        super(properties);
        this.kind = kind;
    }

    public HeadsetKind kind() {
        return kind;
    }

    public boolean twoWay() {
        return kind.twoWay();
    }

    public static List<ItemStack> keyStacks(ItemStack headset) {
        List<ItemStack> out = new ArrayList<>();
        headset.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyStream().forEach(out::add);
        return out;
    }

    public static List<RadioKeyType> keys(ItemStack headset) {
        List<RadioKeyType> out = new ArrayList<>();
        for (ItemStack stack : keyStacks(headset)) {
            if (stack.getItem() instanceof RadioKeyItem key && out.size() < RadioAccess.KEY_SLOTS) out.add(key.type());
        }
        return out;
    }

    public static ItemStack create(HeadsetKind kind, List<RadioKeyType> keys) {
        ItemStack stack = new ItemStack(ZaryaMod.HEADSETS.get(kind).get());
        List<ItemStack> held = new ArrayList<>();
        for (RadioKeyType key : keys) held.add(new ItemStack(ZaryaMod.RADIO_KEYS.get(key).get()));
        stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(held));
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            int slot = hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : Inventory.SLOT_OFFHAND;
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new HeadsetMenu(id, inventory, slot),
                    Component.literal("Headset Keys")), buf -> buf.writeVarInt(slot));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(twoWay() ? "Two-way" : "Receive only").withStyle(ChatFormatting.GRAY));
        List<RadioKeyType> keys = keys(stack);
        if (keys.isEmpty()) {
            tooltip.add(Component.literal("Keys: none").withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.add(Component.literal("Keys: " + String.join(", ", keys.stream().map(RadioKeyType::label).toList())).withStyle(ChatFormatting.GRAY));
    }
}
