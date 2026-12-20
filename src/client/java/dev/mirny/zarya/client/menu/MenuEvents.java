package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.mixin.client.DisconnectedScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.sounds.Music;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class MenuEvents {
    private MenuEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onOpening(ScreenEvent.Opening event) {
        Screen next = event.getNewScreen();
        if (next instanceof DisconnectedScreen disconnected && LoginFlow.active()) {
            DisconnectedScreenAccessor accessor = (DisconnectedScreenAccessor) (Object) disconnected;
            LoginFlow.noteDisconnect(accessor.zarya$details().reason().getString());
            Screen parent = accessor.zarya$parent();
            event.setNewScreen(parent instanceof ZaryaTitleScreen ? parent : new ZaryaTitleScreen());
            return;
        }
        if (next instanceof TitleScreen || next instanceof JoinMultiplayerScreen) {
            event.setNewScreen(new ZaryaTitleScreen());
        } else if (next instanceof OptionsScreen options) {
            event.setNewScreen(new ZaryaOptionsScreen(options));
        } else if (next instanceof PauseScreen pause && pause.showsPauseMenu()) {
            event.setNewScreen(new ZaryaPauseScreen(pause));
        } else if (next instanceof DisconnectedScreen disconnected) {
            event.setNewScreen(new ZaryaDisconnectedScreen(disconnected));
        }
    }

    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Pre event) {
        if (event.getScreen() instanceof ConnectScreen && LoginFlow.active() && ZaryaTitleScreen.current != null) {
            event.setCanceled(true);
            ZaryaTitleScreen.current.renderWhileConnecting(event.getGuiGraphics(), event.getScreen().width,
                    event.getScreen().height, event.getPartialTick());
        }
    }

    @SubscribeEvent
    public static void onTerrain(ScreenEvent.Render.Pre event) {
        if (event.getScreen() instanceof net.minecraft.client.gui.screens.ReceivingLevelScreen) {
            event.setCanceled(true);
            ZaryaTerrainScreen.draw(event.getGuiGraphics(), event.getScreen().width, event.getScreen().height);
        }
    }

    @SubscribeEvent
    public static void onKey(ScreenEvent.KeyPressed.Pre event) {
        if (event.getKeyCode() != GLFW.GLFW_KEY_ESCAPE || !(event.getScreen() instanceof ConnectScreen) || !LoginFlow.active()) {
            return;
        }
        for (GuiEventListener child : event.getScreen().children()) {
            if (child instanceof Button cancel) {
                cancel.onPress();
                event.setCanceled(true);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onJoined(ClientPlayerNetworkEvent.LoggingIn event) {
        LoginFlow.joined();
    }

    @SubscribeEvent
    public static void onSelectMusic(SelectMusicEvent event) {
        Minecraft mc = Minecraft.getInstance();
        boolean lobby = mc.screen instanceof IntermissionScreen || mc.screen instanceof JobPreferencesScreen || mc.screen instanceof JobSelectorScreen;
        if (mc.level == null || lobby) {
            event.overrideMusic(new Music(ModSounds.MENU_MUSIC, 0, 0, true));
        }
    }
}
