package dev.mirny.zarya.client.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

final class ZaryaPauseScreen extends WrappedScreen {
    private static final Set<String> DROPPED = Set.of("menu.sendFeedback", "menu.reportBugs", "menu.feedback",
            "menu.server_links", "menu.playerReporting", "menu.game");

    private static final String CREATE_MENU_BUTTON = "com.simibubi.create.infrastructure.gui.OpenCreateMenuButton";

    ZaryaPauseScreen(PauseScreen vanilla) {
        super(vanilla, Component.translatable("menu.paused"), "PAUSED", null);
    }

    private static String key(AbstractWidget w) {
        return w.getMessage().getContents() instanceof TranslatableContents t ? t.getKey() : "";
    }

    @Override
    protected void layout(List<AbstractWidget> widgets, float s) {
        AbstractWidget resume = null;
        AbstractWidget options = null;
        AbstractWidget advancements = null;
        AbstractWidget stats = null;
        AbstractWidget disconnect = null;
        List<AbstractWidget> others = new ArrayList<>();
        for (AbstractWidget w : widgets) {
            if (w.getClass().getName().equals(CREATE_MENU_BUTTON)) {
                w.visible = false;
                continue;
            }
            String k = key(w);
            switch (k) {
                case "menu.returnToGame" -> resume = w;
                case "menu.options" -> options = w;
                case "gui.advancements" -> advancements = w;
                case "gui.stats" -> stats = w;
                case "menu.returnToMenu", "menu.disconnect" -> disconnect = w;
                default -> {
                    if (DROPPED.contains(k)) w.visible = false;
                    else others.add(w);
                }
            }
        }
        float y = 294;
        if (resume != null) {
            place(resume, 32 * s, y * s, 573 * s, 133 * s);
            Theme.markPrimary(resume);
            y += 175;
        }
        if (options != null) {
            place(options, 32 * s, y * s, 573 * s, 90 * s);
            y += 132;
        }
        if (advancements != null && stats != null) {
            place(advancements, 32 * s, y * s, 264 * s, 90 * s);
            place(stats, 341 * s, y * s, 264 * s, 90 * s);
            y += 132;
        }
        for (AbstractWidget w : others) {
            place(w, 32 * s, y * s, 573 * s, 90 * s);
            y += 132;
        }
        if (disconnect != null) place(disconnect, 32 * s, y * s, 573 * s, 90 * s);
    }
}
