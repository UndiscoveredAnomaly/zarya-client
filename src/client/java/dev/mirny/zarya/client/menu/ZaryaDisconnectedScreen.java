package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.mixin.client.DisconnectedScreenAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class ZaryaDisconnectedScreen extends Screen {
    private final List<String> lines = new ArrayList<>();
    private final String reason;

    ZaryaDisconnectedScreen(DisconnectedScreen vanilla) {
        super(Component.translatable("disconnect.lost"));
        this.reason = ((DisconnectedScreenAccessor) (Object) vanilla).zarya$details().reason().getString();
    }

    @Override
    protected void init() {
        float s = Theme.scale(height);
        float em = 30 * s;
        float room = 1100 * s;
        lines.clear();
        for (String paragraph : reason.split("\\R")) {
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split(" ")) {
                String next = line.isEmpty() ? word : line + " " + word;
                if (!line.isEmpty() && MenuText.width(next, em, 0.04f) > room) {
                    lines.add(line.toString());
                    line = new StringBuilder(word);
                } else {
                    line = new StringBuilder(next);
                }
            }
            lines.add(line.toString());
        }
        Button back = Button.builder(Component.literal("Back to title"), b -> minecraft.setScreen(new ZaryaTitleScreen()))
                .bounds(Math.round(32 * s), Math.round((300 + 46 * lines.size() + 60) * s), Math.round(573 * s), Math.round(90 * s))
                .build();
        Theme.markPrimary(back);
        addRenderableWidget(back);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Theme.drawBackground(g, width, height);
        g.fill(0, 0, width, height, 0x99000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        float s = Theme.scale(height);
        Theme.heading(g, height, "DISCONNECTED", null);
        for (int i = 0; i < lines.size(); i++) {
            MenuText.draw(g, lines.get(i), 36 * s, (270 + 46 * i) * s, 30 * s, 0.04f, 0xFF000000 | (i == 0 ? Theme.CREAM : Theme.BUTTON));
        }
    }
}
