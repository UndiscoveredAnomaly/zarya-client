package dev.mirny.zarya.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.net.ScreenEffectsPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class ScreenEffects {
    private static final float STRENGTH = 0.7F;
    private static final double FADE_IN_OUT = 3;
    private static final double LID_FADE = 1;
    private static final double LID_RATE = 1.05;
    private static final float LID_DEPTH = 0.42F;
    private static final int SHAKE_EVERY = 52;
    private static final ScreenShake.Spec SHAKE = new ScreenShake.Spec(0.6F, 0.7F, 14F, 1F);

    static ShaderInstance shader;
    private static RenderTarget scene;
    private static ScreenEffectsPayload now = ScreenEffectsPayload.NONE;
    private static double colour;
    private static double lids;
    private static double grey;
    private static double clock;
    private static double drowsyClock;
    private static long last;
    private static int shakeIn;

    private ScreenEffects() {
    }

    static void set(ScreenEffectsPayload effects) {
        now = effects;
    }

    static boolean denial() {
        return now.denial();
    }

    static boolean illiterate() {
        return now.illiterate();
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        if (!now.jitters() || Minecraft.getInstance().isPaused()) {
            shakeIn = 0;
        } else if (--shakeIn <= 0) {
            shakeIn = SHAKE_EVERY;
            ScreenShakes.shake(SHAKE, 1);
        }
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        now = ScreenEffectsPayload.NONE;
        colour = 0;
        lids = 0;
        grey = 0;
    }

    private static double toward(double value, boolean on, double step) {
        return on ? Math.min(1, value + step) : Math.max(0, value - step);
    }

    public static void render() {
        long time = System.nanoTime();
        double seconds = last == 0 ? 0 : Math.min(0.1, (time - last) / 1e9);
        last = time;
        colour = toward(colour, now.rainbow(), seconds / FADE_IN_OUT);
        lids = toward(lids, now.drowsy(), seconds / LID_FADE);
        grey = toward(grey, now.grey(), seconds / FADE_IN_OUT);
        clock = colour > 0 ? clock + seconds : 0;
        drowsyClock = lids > 0 ? drowsyClock + seconds : 0;
        float lid = (float) (Math.pow(Math.max(0, Math.sin(drowsyClock * LID_RATE)), 4) * LID_DEPTH * lids);
        if (shader == null || colour <= 0 && lid <= 0 && grey <= 0) return;
        draw((float) (colour * STRENGTH), lid, (float) grey);
    }

    private static void draw(float high, float lid, float faded) {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        int width = main.width;
        int height = main.height;
        if (width <= 0 || height <= 0) return;
        if (scene == null) {
            scene = new TextureTarget(width, height, false, Minecraft.ON_OSX);
        } else if (scene.width != width || scene.height != height) {
            scene.resize(width, height, Minecraft.ON_OSX);
        }
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, scene.frameBufferId);
        GL30.glBlitFramebuffer(0, 0, width, height, 0, 0, width, height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
        main.bindWrite(true);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.setShaderTexture(0, scene.getColorTextureId());
        Glow.set(shader, "Time", (float) clock);
        Glow.set(shader, "High", high);
        Glow.set(shader, "Lid", lid);
        Glow.set(shader, "Grey", faded);
        RenderSystem.setShader(() -> shader);
        Glow.fullscreen();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
    }
}
