package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import java.util.Locale;
import net.minecraft.world.item.ItemStack;

public class GeneratorBlock extends MachineBlock {
    private final int index;

    public GeneratorBlock(Properties properties, int index) {
        super(properties, MachineKind.GENERATOR);
        this.index = index;
    }

    public int index() {
        return index;
    }

    @Override
    protected boolean handles(ItemStack stack) {
        return super.handles(stack) || stack.is(ZaryaMod.DIESEL_CAN.get());
    }

    public static String percent(double fuel) {
        return String.format(Locale.ROOT, "%.0f%%", fuel * 100);
    }
}
