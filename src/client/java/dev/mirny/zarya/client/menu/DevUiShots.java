package dev.mirny.zarya.client.menu;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import dev.mirny.zarya.ZaryaMod;
import java.io.IOException;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.slf4j.Logger;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
final class DevUiShots {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PREFIX = System.getProperty("zarya.dev.ui");
    private static int frames;

    private DevUiShots() {
    }

    private static void shot(Minecraft mc, String name) {
        try (NativeImage image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            image.writeToFile(Path.of(PREFIX + "_" + name + ".png"));
        } catch (IOException e) {
            LOGGER.error("Could not save a picture", e);
        }
    }

    @SubscribeEvent
    public static void onFrame(RenderFrameEvent.Post event) {
        if (PREFIX == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            if (frames > 0) frames++;
            return;
        }
        frames++;
        switch (frames) {
            case 200 -> mc.setScreen(new PauseScreen(true));
            case 240 -> {
                shot(mc, "pause");
                mc.setScreen(new OptionsScreen(null, mc.options));
            }
            case 280 -> {
                shot(mc, "options");
                mc.setScreen(new VideoSettingsScreen(null, mc, mc.options));
            }
            case 320 -> {
                shot(mc, "video");
                mc.setScreen(null);
                mc.reloadResourcePacks();
            }
            case 332 -> shot(mc, "loading");
            case 600 -> mc.setScreen(new DisconnectedScreen(null, Component.literal("Disconnected"),
                    Component.literal("You are banned from this server. To appeal, join the Discord: discord.gg/example Reason: griefing. Ends 2026-12-13 08:00 UTC.")));
            case 640 -> {
                shot(mc, "disconnected");
                mc.stop();
            }
            default -> { }
        }
    }
}
