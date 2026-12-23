package dev.mirny.zarya.item;

import dev.mirny.zarya.common.ServerLogic;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public class NukeDiskItem extends Item {
    private static final String SERIAL = "nuke_disk";

    public NukeDiskItem(Properties properties) {
        super(properties);
    }

    public static int serial(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? 0 : data.copyTag().getInt(SERIAL);
    }

    public static ItemStack stamp(ItemStack stack, int serial) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = data == null ? new CompoundTag() : data.copyTag();
        tag.putInt(SERIAL, serial);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || level.getGameTime() % 20 != 0) return;
        int current = ServerLogic.get().nukeDiskSerial(level);
        if (serial(stack) == 0) stamp(stack, current);
        else if (serial(stack) != current) stack.setCount(0);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        Level level = entity.level();
        if (level.isClientSide) return false;
        entity.setUnlimitedLifetime();
        entity.setInvulnerable(true);
        if (serial(stack) != 0 && serial(stack) != ServerLogic.get().nukeDiskSerial(level)) entity.discard();
        else if (entity.getY() < level.getMinBuildHeight() - 16) ServerLogic.get().nukeDiskLost(entity);
        return false;
    }
}
