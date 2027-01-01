package dev.mirny.zarya.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.mirny.zarya.block.CoreColumns;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class EntityCollideMixin {
    @ModifyExpressionValue(method = "collide(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getEntityCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private List<VoxelShape> zarya$coreColumns(List<VoxelShape> original, Vec3 movement) {
        return CoreColumns.collisions((Entity) (Object) this, movement, original);
    }
}
