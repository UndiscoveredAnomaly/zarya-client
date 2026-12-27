package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.client.model.FiguraBridge;
import dev.mirny.zarya.client.model.FiguraSupport;
import dev.mirny.zarya.common.BodyShape;
import dev.mirny.zarya.common.BodyShapes;
import dev.mirny.zarya.net.BodyShapePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class ShapeClient {
    private static final String[] KEYS = {"shape_eyes", "shape_lean", "shape_scale"};
    private static final int REPEAT_TICKS = 40;
    private static final float EYES_STEP = 0.02F;
    private static final float LEAN_STEP = 2F;

    private static float[] sent;
    private static int since;

    private ShapeClient() {
    }

    static void received(BodyShapePayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getEntity(payload.playerId()) instanceof Player player) {
            BodyShapes.put(player, new BodyShape(payload.eyes(), payload.lean(), payload.scale()));
        }
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null || !FiguraSupport.present()) {
            sent = null;
            return;
        }
        float[] now = FiguraBridge.storedNumbers(mc.player.getUUID(), KEYS);
        if (now == null) return;
        boolean moved = sent == null || Math.abs(now[0] - sent[0]) > EYES_STEP || Math.abs(now[1] - sent[1]) > LEAN_STEP || now[2] != sent[2];
        if (!moved && ++since < REPEAT_TICKS) return;
        since = 0;
        sent = now;
        PacketDistributor.sendToServer(new BodyShapePayload(mc.player.getId(), now[0], now[1], now[2]));
    }
}
