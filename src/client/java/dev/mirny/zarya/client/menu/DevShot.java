package dev.mirny.zarya.client.menu;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import dev.mirny.zarya.ZaryaMod;
import java.io.IOException;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.slf4j.Logger;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
final class DevShot {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PREFIX = System.getProperty("zarya.dev.shot");
    private static final int FIRST = 120;
    private static final int STEP = 45;
    private static int frames;
    private static int taken;

    private DevShot() {
    }

    @SubscribeEvent
    public static void onFrame(RenderFrameEvent.Post event) {
        if (PREFIX == null || taken >= 3) return;
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.screen instanceof ZaryaTitleScreen screen)) return;
        frames++;
        if (frames < FIRST + taken * STEP) return;
        try (NativeImage image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            image.writeToFile(Path.of(PREFIX + "_" + (taken + 1) + ".png"));
        } catch (IOException e) {
            LOGGER.error("Could not save a menu picture", e);
        }
        taken++;
        String user = System.getProperty("zarya.auth.user", "TestPlayer");
        if (taken == 1) screen.devPanel().devShow(true, false, user, "", "");
        if (taken == 2) screen.devPanel().devShow(false, true, user, "ABCD-2345", "newpass9876");
        if (taken == 3) mc.stop();
    }
}
