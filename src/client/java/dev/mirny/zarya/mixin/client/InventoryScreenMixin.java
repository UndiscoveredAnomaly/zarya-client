package dev.mirny.zarya.mixin.client;

import dev.mirny.zarya.access.HeadsetSlot;
import dev.mirny.zarya.access.IdCardSlot;
import dev.mirny.zarya.client.IdSlotFrame;
import dev.mirny.zarya.client.SensorButton;
import dev.mirny.zarya.common.SuitSensors;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends EffectRenderingInventoryScreen<InventoryMenu> {
    protected InventoryScreenMixin(InventoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Shadow
    public abstract RecipeBookComponent getRecipeBookComponent();

    @Inject(method = "init", at = @At("TAIL"))
    private void zarya$addSensorButtons(CallbackInfo ci) {
        if (minecraft == null || minecraft.screen != (Object) this) return;
        if (getRecipeBookComponent().isVisible()) getRecipeBookComponent().toggleVisibility();
        leftPos = (width - imageWidth) / 2;
        for (GuiEventListener child : List.copyOf(children())) {
            if (child instanceof ImageButton || child == getRecipeBookComponent()) removeWidget(child);
        }
        for (SuitSensors mode : SuitSensors.values()) addRenderableWidget(new SensorButton(leftPos, topPos, mode));
    }

    @Inject(method = "renderLabels", at = @At("HEAD"), cancellable = true)
    private void zarya$nameTheSensors(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        graphics.drawString(font, "Sensors", SensorButton.LEFT, 8, 0x404040, false);
        ci.cancel();
    }

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void zarya$drawIdSlot(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        int x = leftPos + SensorButton.AREA_X;
        int y = topPos + SensorButton.AREA_Y;
        graphics.fill(x, y, x + SensorButton.AREA_WIDTH, y + SensorButton.AREA_HEIGHT, SensorButton.AREA);
        IdSlotFrame.draw(graphics, leftPos + IdCardSlot.X - 1, topPos + IdCardSlot.Y - 1);
        IdSlotFrame.draw(graphics, leftPos + HeadsetSlot.X - 1, topPos + HeadsetSlot.Y - 1);
    }
}
