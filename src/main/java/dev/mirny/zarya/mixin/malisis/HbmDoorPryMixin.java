package dev.mirny.zarya.mixin.malisis;

import dev.mirny.zarya.common.DoorAccess;
import dev.mirny.zarya.common.PryableDoor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = {
        "dev.mostlyharmless.malisisdoorsreborn.hbm.block.HbmSlidingSealDoorBlock",
        "dev.mostlyharmless.malisisdoorsreborn.hbm.block.HbmQeSlidingDoorBlock"
}, remap = false)
public abstract class HbmDoorPryMixin implements PryableDoor {

    @Shadow(remap = false)
    public static BlockPos rootPos(BlockPos pos, BlockState state) {
        throw new AssertionError();
    }

    @Shadow(remap = false)
    private void setDoorOpen(Level level, BlockPos root, boolean open, Player player) {
        throw new AssertionError();
    }

    @Shadow(remap = false)
    private boolean canManualToggle(Level level, BlockPos root) {
        throw new AssertionError();
    }

    @Override
    public BlockPos zarya$root(BlockPos pos, BlockState state) {
        return rootPos(pos, state);
    }

    @Override
    public boolean zarya$handOpens(Level level, BlockPos root) {
        return canManualToggle(level, root) && !DoorAccess.restricted(level.getBlockEntity(root));
    }

    @Override
    public void zarya$force(Level level, BlockPos root, Player player) {
        setDoorOpen(level, root, true, player);
    }

    @Override
    public void zarya$close(Level level, BlockPos root) {
        setDoorOpen(level, root, false, null);
    }
}
