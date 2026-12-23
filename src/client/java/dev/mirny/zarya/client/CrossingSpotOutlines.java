package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.item.CrossingHologramItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class CrossingSpotOutlines {
    private static final int[] COLOURS = {0xFFC83C, 0xFF3830, 0xC8CCD2};
    private static final float THROUGH_WALLS = 0.35F;

    private CrossingSpotOutlines() {
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        ItemStack held = mc.player.getMainHandItem();
        if (!held.is(ZaryaMod.CROSSING_HOLOGRAM_ITEM.get())) held = mc.player.getOffhandItem();
        if (!held.is(ZaryaMod.CROSSING_HOLOGRAM_ITEM.get())) return;
        long[] spots = CrossingHologramItem.spots(held);
        if (spots.length == 0 || !CrossingHologramItem.dimension(held).equals(mc.level.dimension().location().toString())) return;
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        Vec3 cam = event.getCamera().getPosition();
        draw(buffers, ZaryaRenderTypes.zoneLinesThroughWalls(), event.getPoseStack(), cam, spots, THROUGH_WALLS);
        draw(buffers, RenderType.lines(), event.getPoseStack(), cam, spots, 1F);
    }

    private static void draw(MultiBufferSource.BufferSource buffers, RenderType type, PoseStack pose, Vec3 cam, long[] spots, float alpha) {
        VertexConsumer lines = buffers.getBuffer(type);
        for (int i = 0; i < spots.length; i++) {
            int rgb = COLOURS[i % COLOURS.length];
            AABB box = new AABB(BlockPos.of(spots[i])).inflate(0.01).move(-cam.x, -cam.y, -cam.z);
            LevelRenderer.renderLineBox(pose, lines, box, (rgb >> 16 & 0xFF) / 255F, (rgb >> 8 & 0xFF) / 255F, (rgb & 0xFF) / 255F, alpha);
        }
        buffers.endBatch(type);
    }
}
