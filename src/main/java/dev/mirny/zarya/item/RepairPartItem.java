package dev.mirny.zarya.item;

import dev.mirny.zarya.common.RepairPart;
import net.minecraft.world.item.Item;

public class RepairPartItem extends Item {
    private final RepairPart part;

    public RepairPartItem(Properties properties, RepairPart part) {
        super(properties);
        this.part = part;
    }

    public RepairPart part() {
        return part;
    }
}
