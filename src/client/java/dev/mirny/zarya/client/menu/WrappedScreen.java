package dev.mirny.zarya.client.menu;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class WrappedScreen extends Screen {
    protected final Screen inner;
    private final String heading;
    private final String sub;

    protected WrappedScreen(Screen inner, Component title, String heading, String sub) {
        super(title);
        this.inner = inner;
        this.heading = heading;
        this.sub = sub;
    }

    protected abstract void layout(List<AbstractWidget> widgets, float s);

    @Override
    protected void init() {
        inner.init(minecraft, width, height);
        List<AbstractWidget> widgets = new ArrayList<>();
        for (GuiEventListener child : inner.children()) {
            if (child instanceof AbstractWidget widget && widget.visible) widgets.add(widget);
        }
        layout(widgets, Theme.scale(height));
        for (AbstractWidget widget : widgets) {
            if (widget.visible) addRenderableWidget(widget);
        }
    }

    @Override
    public void tick() {
        inner.tick();
    }

    @Override
    public void removed() {
        inner.removed();
    }

    @Override
    public void onClose() {
        inner.onClose();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return inner.shouldCloseOnEsc();
    }

    @Override
    public boolean isPauseScreen() {
        return inner.isPauseScreen();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Theme.drawBackground(g, width, height);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        Theme.heading(g, height, heading, sub);
    }

    static void place(AbstractWidget widget, float x, float y, float w, float h) {
        widget.setX(Math.round(x));
        widget.setY(Math.round(y));
        widget.setWidth(Math.max(40, Math.round(w)));
        widget.setHeight(Math.max(14, Math.round(h)));
    }
}
