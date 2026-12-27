package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Pose;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class KnockdownClient {
    private static final ScreenShake.Spec HIT = new ScreenShake.Spec(7F, 0.7F, 9F, 4F);
    private static int left;

    private KnockdownClient() {
    }

    static void start(int ticks) {
        if (ticks <= 0) {
            left = Math.min(left, 1);
            return;
        }
        if (ticks > left) left = ticks;
        ScreenShakes.shake(HIT, 1.0);
    }

    private static boolean helpless() {
        return left > 0 || GrabClient.held() || LimpClient.dying();
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Pre event) {
        if (left <= 0) return;
        LocalPlayer player = Minecraft.getInstance().player;
        left = player == null || !player.isAlive() ? 0 : left - 1;
        if (player == null) return;
        player.setForcedPose(left > 0 ? Pose.SWIMMING : null);
        if (left > 0) player.setSprinting(false);
    }

    @SubscribeEvent
    public static void onMove(MovementInputUpdateEvent event) {
        if (!helpless() && !LimpClient.rooted()) return;
        Input input = event.getInput();
        input.forwardImpulse = 0F;
        input.leftImpulse = 0F;
        input.jumping = false;
        if (LimpClient.rooted()) input.shiftKeyDown = false;
    }

    @SubscribeEvent
    public static void onMouse(InputEvent.MouseButton.Pre event) {
        if (event.getAction() == GLFW.GLFW_PRESS && Minecraft.getInstance().screen == null && helpless()) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
        if (!helpless()) return;
        event.setCanceled(true);
        event.setSwingHand(false);
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        left = 0;
    }
}
