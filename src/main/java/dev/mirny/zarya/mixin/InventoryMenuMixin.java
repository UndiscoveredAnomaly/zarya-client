package dev.mirny.zarya.mixin;

import dev.mirny.zarya.access.IdCardSlot;
import dev.mirny.zarya.item.IdCardItem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin extends AbstractContainerMenu {
    protected InventoryMenuMixin(MenuType<?> type, int id) {
        super(type, id);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void zarya$addIdSlot(Inventory inventory, boolean active, Player owner, CallbackInfo ci) {
        addSlot(new IdCardSlot(owner));
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void zarya$quickMoveCard(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        if (index < 9 || index >= 45) return;
        Slot from = slots.get(index);
        Slot idSlot = slots.get(slots.size() - 1);
        if (!(idSlot instanceof IdCardSlot) || idSlot.hasItem() || !from.hasItem()) return;
        ItemStack stack = from.getItem();
        if (!(stack.getItem() instanceof IdCardItem)) return;
        ItemStack moved = stack.copy();
        if (moveItemStackTo(stack, idSlot.index, idSlot.index + 1, false)) {
            if (stack.isEmpty()) from.setByPlayer(ItemStack.EMPTY, moved);
            else from.setChanged();
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }
}
