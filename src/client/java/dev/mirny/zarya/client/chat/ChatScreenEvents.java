package dev.mirny.zarya.client.chat;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.mixin.client.ChatScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class ChatScreenEvents {
    private static final float HOTBAR_DIM = 0.38F;

    private ChatScreenEvents() {
    }

    @SubscribeEvent
    public static void onOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() != null && event.getNewScreen().getClass() == ChatScreen.class) {
            event.setNewScreen(new ZaryaChatScreen(((ChatScreenAccessor) event.getNewScreen()).zarya$initial()));
        }
    }

    @SubscribeEvent
    public static void dimHotbar(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(VanillaGuiLayers.HOTBAR) && Minecraft.getInstance().screen instanceof ChatScreen) {
            event.getGuiGraphics().setColor(1F, 1F, 1F, HOTBAR_DIM);
        }
    }

    @SubscribeEvent
    public static void restoreHotbar(RenderGuiLayerEvent.Post event) {
        if (event.getName().equals(VanillaGuiLayers.HOTBAR)) event.getGuiGraphics().setColor(1F, 1F, 1F, 1F);
    }
}
