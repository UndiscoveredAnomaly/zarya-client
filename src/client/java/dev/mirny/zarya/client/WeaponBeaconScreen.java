package dev.mirny.zarya.client;

import dev.mirny.zarya.access.WeaponBeaconMenu;
import dev.mirny.zarya.item.WeaponBeaconChoice;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class WeaponBeaconScreen extends AbstractContainerScreen<WeaponBeaconMenu> {
    private static final int PANEL = 0xD1030509;
    private static final int BORDER = 0x38FFFFFF;
    private static final int CREAM = 0xFFF1EDE6;
    private static final int DIM = 0xFF9A958D;
    private static final int FIRST_Y = 20;
    private static final int ROW = 36;

    public WeaponBeaconScreen(WeaponBeaconMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = WeaponBeaconMenu.WIDTH;
        imageHeight = WeaponBeaconMenu.HEIGHT;
        titleLabelX = 8;
        titleLabelY = 6;
    }

    @Override
    protected void init() {
        super.init();
        WeaponBeaconChoice[] choices = WeaponBeaconChoice.values();
        for (int i = 0; i < choices.length; i++) {
            int index = i;
            addRenderableWidget(Button.builder(Component.literal(choices[i].label()), b -> {
                if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
            }).bounds(leftPos + 8, topPos + FIRST_Y + i * ROW, imageWidth - 16, 20).build());
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, PANEL);
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + 1, BORDER);
        g.fill(leftPos, topPos + imageHeight - 1, leftPos + imageWidth, topPos + imageHeight, BORDER);
        g.fill(leftPos, topPos, leftPos + 1, topPos + imageHeight, BORDER);
        g.fill(leftPos + imageWidth - 1, topPos, leftPos + imageWidth, topPos + imageHeight, BORDER);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, CREAM, false);
        WeaponBeaconChoice[] choices = WeaponBeaconChoice.values();
        for (int i = 0; i < choices.length; i++) {
            g.drawString(font, choices[i].ammoLine(), 8, FIRST_Y + i * ROW + 24, DIM, false);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
