package dev.mirny.zarya.mixin.client;

import dev.mirny.zarya.access.HeadsetSlot;
import dev.mirny.zarya.access.IdCardSlot;
import dev.mirny.zarya.client.IdSlotFrame;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends EffectRenderingInventoryScreen<InventoryMenu> {
    protected InventoryScreenMixin(InventoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void zarya$drawIdSlot(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        IdSlotFrame.draw(graphics, leftPos + IdCardSlot.X - 1, topPos + IdCardSlot.Y - 1);
        IdSlotFrame.draw(graphics, leftPos + HeadsetSlot.X - 1, topPos + HeadsetSlot.Y - 1);
    }
}
