package dev.mirny.zarya.client.menu;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.LockIconButton;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

final class ZaryaOptionsScreen extends WrappedScreen {
    ZaryaOptionsScreen(OptionsScreen vanilla) {
        super(vanilla, Component.translatable("options.title"), "OPTIONS", "SETTINGS");
    }

    @Override
    protected void layout(List<AbstractWidget> widgets, float s) {
        List<AbstractWidget> sliders = new ArrayList<>();
        List<AbstractWidget> buttons = new ArrayList<>();
        AbstractWidget done = null;
        for (AbstractWidget w : widgets) {
            if (w instanceof LockIconButton) {
                w.visible = false;
            } else if (w instanceof AbstractSliderButton) {
                sliders.add(w);
            } else if (w instanceof AbstractButton) {
                if (w.getMessage().equals(CommonComponents.GUI_DONE)) done = w;
                else buttons.add(w);
            } else {
                w.visible = false;
            }
        }
        float y = 214;
        for (AbstractWidget slider : sliders) {
            place(slider, 32 * s, y * s, 1100 * s, 56 * s);
            y += 62;
        }
        int rows = Math.max(1, (buttons.size() + 1) / 2);
        float top = y + 44;
        float step = Math.min(98f, (800f - top) / rows);
        for (int i = 0; i < buttons.size(); i++) {
            float x = i % 2 == 0 ? 32 : 592;
            place(buttons.get(i), x * s, (top + (i / 2) * step) * s, 540 * s, step * 0.8f * s);
        }
        if (done != null) place(done, 32 * s, 860 * s, 540 * s, 80 * s);
    }
}
