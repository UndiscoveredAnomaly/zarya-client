package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.client.HiddenVomit;
import dev.mirny.zarya.client.ZaryaClientConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.LockIconButton;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

final class ZaryaOptionsScreen extends WrappedScreen {
    ZaryaOptionsScreen(OptionsScreen vanilla) {
        super(vanilla, Component.translatable("options.title"), "OPTIONS", "SETTINGS");
    }

    private static final Component TELEMETRY = Component.translatable("options.telemetry");

    @Override
    protected void layout(List<AbstractWidget> widgets, float s) {
        List<AbstractWidget> sliders = new ArrayList<>();
        List<AbstractWidget> buttons = new ArrayList<>();
        AbstractWidget done = null;
        AbstractWidget tooltips = CycleButton.onOffBuilder(ZaryaClientConfig.panelTooltips())
                .create(0, 0, 150, 20, Component.literal("Panel Tooltips"), (button, on) -> ZaryaClientConfig.setPanelTooltips(on));
        for (AbstractWidget w : widgets) {
            if (w instanceof LockIconButton) {
                w.visible = false;
            } else if (w instanceof AbstractSliderButton) {
                sliders.add(w);
            } else if (w instanceof AbstractButton) {
                if (w.getMessage().equals(CommonComponents.GUI_DONE)) done = w;
                else if (w.getMessage().equals(TELEMETRY)) {
                    w.visible = false;
                    buttons.add(tooltips);
                }
                else buttons.add(w);
            } else {
                w.visible = false;
            }
        }
        AbstractWidget hideVomit = CycleButton.onOffBuilder(ZaryaClientConfig.hideVomit())
                .create(0, 0, 150, 20, Component.literal("Hide Vomit"), (button, hidden) -> HiddenVomit.set(hidden));
        if (!buttons.contains(tooltips)) buttons.add(tooltips);
        widgets.add(tooltips);
        buttons.add(hideVomit);
        widgets.add(hideVomit);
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
