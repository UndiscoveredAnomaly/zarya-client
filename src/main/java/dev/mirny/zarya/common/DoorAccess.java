package dev.mirny.zarya.common;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class DoorAccess {
    private DoorAccess() {
    }

    public static boolean restricted(BlockEntity door) {
        if (door == null) return false;
        try {
            Object level = door.getClass().getMethod("getAccessLevel").invoke(door);
            return level instanceof Enum<?> value && !value.name().equals("DEFAULT");
        } catch (ReflectiveOperationException e) {
            LogUtils.getLogger().warn("Cannot read the access level of {}", door.getClass().getName(), e);
            return false;
        }
    }
}
