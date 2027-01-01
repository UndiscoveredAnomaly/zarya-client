package dev.mirny.zarya.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.entity.SleeperEntity;
import dev.mirny.zarya.net.LeaveCorpsePayload;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class CorpseViewClient {
    private static final ResourceLocation HOTBAR = ResourceLocation.withDefaultNamespace("hud/hotbar");
    private static final ResourceLocation SELECTION = ResourceLocation.withDefaultNamespace("hud/hotbar_selection");

    private static List<ItemStack> items = List.of();
    private static boolean armed;
    private static boolean swallowCrouch;

    private CorpseViewClient() {
    }

    static void hotbar(List<ItemStack> now) {
        items = now;
    }

    private static boolean inside() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.player.isSpectator() && mc.getCameraEntity() instanceof SleeperEntity body
                && body.owner().filter(mc.player.getUUID()::equals).isPresent();
    }

    @SubscribeEvent
    public static void onMove(MovementInputUpdateEvent event) {
        Input input = event.getInput();
        if (!inside()) {
            armed = false;
            if (swallowCrouch && !input.shiftKeyDown) swallowCrouch = false;
            if (swallowCrouch) input.shiftKeyDown = false;
            return;
        }
        boolean pressed = input.up || input.down || input.left || input.right || input.jumping || input.shiftKeyDown;
        if (!pressed) {
            armed = true;
        } else if (armed) {
            armed = false;
            swallowCrouch = input.shiftKeyDown;
            PacketDistributor.sendToServer(new LeaveCorpsePayload());
        }
        input.shiftKeyDown = false;
    }

    public static void hud(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui || !inside()) return;
        int left = g.guiWidth() / 2 - 91;
        int top = g.guiHeight() - 22;
        RenderSystem.enableBlend();
        g.blitSprite(HOTBAR, left, top, 182, 22);
        g.blitSprite(SELECTION, left - 1 + player.getInventory().selected * 20, top - 1, 24, 23);
        RenderSystem.disableBlend();
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;
            int x = left + 3 + i * 20;
            g.renderItem(stack, x, top + 3);
            g.renderItemDecorations(mc.font, stack, x, top + 3);
        }
        HealthMeter.corpse(g, player);
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        items = List.of();
        armed = false;
        swallowCrouch = false;
    }
}
