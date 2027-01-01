package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class Dyslexia {
    private static final Set<String> DEBUG_LINES = new HashSet<>();
    private static boolean screen;
    private static boolean talking;
    private static int depth;

    private Dyslexia() {
    }

    public static void enter() {
        depth++;
    }

    public static void leave() {
        depth = Math.max(0, depth - 1);
    }

    static String screen(String text) {
        return ScreenEffects.illiterate() ? dev.mirny.zarya.client.monitor.GarbleCanvas.glitch(text) : text;
    }

    private static boolean active() {
        return !talking && (screen || depth > 0) && ScreenEffects.illiterate();
    }

    public static String garble(String text) {
        if (text == null || !active() || DEBUG_LINES.contains(text)) return text;
        return "§k" + text.replaceAll("§(.)", "§$1§k");
    }

    public static FormattedCharSequence garble(FormattedCharSequence text) {
        if (!active() || DEBUG_LINES.contains(plain(text))) return text;
        return sink -> text.accept((at, style, point) -> sink.accept(at, style.withObfuscated(true), point));
    }

    private static String plain(FormattedCharSequence text) {
        StringBuilder out = new StringBuilder();
        text.accept((at, style, point) -> {
            out.appendCodePoint(point);
            return true;
        });
        return out.toString();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void before(ScreenEvent.Render.Pre event) {
        talking = event.getScreen() instanceof ChatScreen;
        String name = event.getScreen().getClass().getName();
        screen = name.startsWith("dev.mirny.zarya.client.") && !name.startsWith("dev.mirny.zarya.client.menu.");
    }

    @SubscribeEvent
    public static void after(ScreenEvent.Render.Post event) {
        screen = false;
        talking = false;
    }

    private static boolean popup(RenderGuiLayerEvent event) {
        return event.getName().equals(VanillaGuiLayers.SELECTED_ITEM_NAME) || event.getName().toString().equals("create:goggle_info");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void beforeLayer(RenderGuiLayerEvent.Pre event) {
        if (popup(event)) enter();
    }

    @SubscribeEvent
    public static void afterLayer(RenderGuiLayerEvent.Post event) {
        if (popup(event)) leave();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTooltip(ItemTooltipEvent event) {
        DEBUG_LINES.clear();
        if (!event.getFlags().isAdvanced()) return;
        String id = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem()).toString();
        for (Component line : event.getToolTip()) {
            boolean counted = line.getContents() instanceof TranslatableContents key
                    && (key.getKey().equals("item.durability") || key.getKey().equals("item.components"));
            if (counted || line.getString().equals(id)) DEBUG_LINES.add(line.getString());
        }
    }
}
