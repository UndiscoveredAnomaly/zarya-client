package dev.mirny.zarya.client;

import dev.mirny.zarya.access.HeadsetMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public final class HeadsetScreen extends AbstractContainerScreen<HeadsetMenu> {
    private static final int PANEL = 0xD1030509;
    private static final int BORDER = 0x38FFFFFF;
    private static final int CREAM = 0xFFF1EDE6;

    public HeadsetScreen(HeadsetMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = HeadsetMenu.WIDTH;
        imageHeight = HeadsetMenu.HEIGHT;
        titleLabelX = 8;
        titleLabelY = 6;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, PANEL);
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + 1, BORDER);
        g.fill(leftPos, topPos + imageHeight - 1, leftPos + imageWidth, topPos + imageHeight, BORDER);
        g.fill(leftPos, topPos, leftPos + 1, topPos + imageHeight, BORDER);
        g.fill(leftPos + imageWidth - 1, topPos, leftPos + imageWidth, topPos + imageHeight, BORDER);
        for (Slot slot : menu.slots) IdSlotFrame.draw(g, leftPos + slot.x - 1, topPos + slot.y - 1);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, CREAM, false);
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, CREAM, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
