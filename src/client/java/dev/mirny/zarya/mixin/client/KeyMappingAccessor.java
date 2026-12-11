package dev.mirny.zarya.mixin.client;

import java.util.Map;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMapping.class)
public interface KeyMappingAccessor {
    @Accessor("category")
    @Mutable
    void zarya$setCategory(String category);

    @Accessor("CATEGORY_SORT_ORDER")
    static Map<String, Integer> zarya$sortOrder() {
        throw new AssertionError();
    }
}
