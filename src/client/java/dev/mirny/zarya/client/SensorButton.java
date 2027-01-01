package dev.mirny.zarya.client;

import dev.mirny.zarya.common.SuitSensors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public final class SensorButton extends AbstractWidget {
    public static final int AREA_X = 96;
    public static final int AREA_Y = 7;
    public static final int AREA_WIDTH = 76;
    public static final int AREA_HEIGHT = 72;
    public static final int AREA = 0xFFC6C6C6;
    public static final int LEFT = 97;
    private static final int TOP = 18;
    private static final int WIDTH = 72;
    private static final int HEIGHT = 13;
    private static final int STEP = 15;

    private final SuitSensors mode;

    public SensorButton(int guiLeft, int guiTop, SuitSensors mode) {
        super(guiLeft + LEFT, guiTop + TOP + mode.ordinal() * STEP, WIDTH, HEIGHT, Component.literal(mode.label()));
        this.mode = mode;
        setTooltip(Tooltip.create(Component.literal(mode.tooltip())));
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        boolean on = CrewSensorsClient.mode() == mode;
        boolean over = isHovered();
        int x = getX();
        int y = getY();
        g.fill(x, y, x + WIDTH, y + HEIGHT, 0xFF000000);
        g.fill(x + 1, y + 1, x + WIDTH - 1, y + HEIGHT - 1, on ? 0xFF4A4A4A : over ? 0xFF8E97B5 : 0xFF6F6F6F);
        if (on) {
            g.fill(x + 1, y + 1, x + WIDTH - 1, y + 2, 0xFF2E2E2E);
        } else {
            int light = over ? 0xFFC9D2F2 : 0xFFAAAAAA;
            g.fill(x + 1, y + 1, x + WIDTH - 1, y + 2, light);
            g.fill(x + 1, y + 1, x + 2, y + HEIGHT - 1, light);
            g.fill(x + 1, y + HEIGHT - 2, x + WIDTH - 1, y + HEIGHT - 1, 0xFF565656);
        }
        g.fill(x + 3, y + 4, x + 8, y + 9, 0xFF1B1B1B);
        g.fill(x + 4, y + 5, x + 7, y + 8, !on ? 0xFF3A3A3A : mode == SuitSensors.OFF ? 0xFFFF3333 : 0xFF35D84A);
        g.drawString(Minecraft.getInstance().font, getMessage(), x + 10, y + 3, on ? 0xFFFFFFFF : 0xFFE0E0E0, true);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        CrewSensorsClient.ask(mode);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
