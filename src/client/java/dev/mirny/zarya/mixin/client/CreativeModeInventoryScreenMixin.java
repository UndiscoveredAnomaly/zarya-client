package dev.mirny.zarya.mixin.client;

import dev.mirny.zarya.access.HeadsetSlot;
import dev.mirny.zarya.access.IdCardSlot;
import dev.mirny.zarya.client.IdSlotFrame;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.ModifyArgs;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin {
    @Shadow
    private static CreativeModeTab selectedTab;

    @ModifyArgs(method = "selectTab", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V"))
    private void zarya$placeIdSlot(Args args) {
        Slot slot = args.get(0);
        if (slot instanceof IdCardSlot) {
            args.set(2, IdCardSlot.CREATIVE_X);
            args.set(3, IdCardSlot.CREATIVE_Y);
        } else if (slot instanceof HeadsetSlot) {
            args.set(2, HeadsetSlot.CREATIVE_X);
            args.set(3, HeadsetSlot.CREATIVE_Y);
        }
    }

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void zarya$drawIdSlot(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        if (selectedTab.getType() != CreativeModeTab.Type.INVENTORY) return;
        CreativeModeInventoryScreen self = (CreativeModeInventoryScreen) (Object) this;
        IdSlotFrame.draw(graphics, self.getGuiLeft() + IdCardSlot.CREATIVE_X - 1, self.getGuiTop() + IdCardSlot.CREATIVE_Y - 1);
        IdSlotFrame.draw(graphics, self.getGuiLeft() + HeadsetSlot.CREATIVE_X - 1, self.getGuiTop() + HeadsetSlot.CREATIVE_Y - 1);
    }
}
