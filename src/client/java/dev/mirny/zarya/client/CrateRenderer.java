package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.common.CrateLabel;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.block.CrateBE;
import dev.mirny.zarya.block.CrateBlock;
import dev.mirny.zarya.common.CrateStamp;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class CrateRenderer implements BlockEntityRenderer<CrateBE> {
    static final String MODEL = "crate";
    static final float LID_OPEN = 100;
    static final float LATCH_OPEN = -160;
    static final float OPEN_TICKS = 8;
    static final float HINGE_Y = 6.6F;
    static final float HINGE_Z = 14.1F;
    static final float LATCH_Y = 5.35F;
    static final float LATCH_Z = 1.98F;
    private static final float MARK_X = 10.145F;
    private static final float MARK_Z = 8.548F;
    private static final float MARK_HALF = 0.92F;
    private static final float MARK_Y = 9.336F;
    private static final float TEXT_Y = 9.345F;
    private static final float LABEL_X = 11.3F;
    private static final float LABEL_Z = 10.5F;
    private static final float TEXT_X = 2.45F;
    private static final float TEXT_Z = 1.0F;
    private static final float TEXT_WIDTH = 3.9F;
    private static final float TEXT_SCALE = 0.048F;
    private static final float LINE_PITCH = 0.45F;
    private static final int INK = 0xFF2A2A2D;

    private static final ResourceLocation MARK_GRANTED = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "textures/misc/stamp_mark_granted.png");
    private static final ResourceLocation MARK_DENIED = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "textures/misc/stamp_mark_denied.png");

    public CrateRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public AABB getRenderBoundingBox(CrateBE be) {
        return new AABB(be.getBlockPos()).inflate(1.0).expandTowards(0, 0.8, 0);
    }

    static float ease(float t) {
        return t * t * (3 - 2 * t);
    }

    @Override
    public void render(CrateBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        PanelModel model = PanelModel.get(MODEL);
        if (model == null) return;
        int partStatic = model.part("static");
        int partLid = model.part("lid");
        int partLatch = model.part("latch");
        boolean open = be.getBlockState().getValue(CrateBlock.OPEN);
        Direction facing = be.getBlockState().getValue(CrateBlock.FACING);
        double time = AnimClock.ticks(level.getGameTime(), partialTick);
        float target = open ? 1 : 0;
        if (be.animTime < 0) be.anim = target;
        else be.anim += Math.max(-1, Math.min(1, (target - be.anim) * 1000)) * (float) Math.min(1, (time - be.animTime) / OPEN_TICKS);
        be.animTime = time;
        be.anim = Math.max(0, Math.min(1, be.anim));
        float t = ease(be.anim);
        int light = LevelRenderer.getLightColor(level, be.getBlockPos().above());

        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - facing.toYRot()));
        pose.translate(-0.5, 0, -0.5);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);

        for (int tex = 0; tex < model.textures.length; tex++) {
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[tex]));
            PanelRenderer.write(vc, pose.last(), model.parts[partStatic][tex], 0, 0, 0, null, 0, 0, light);
        }

        pose.pushPose();
        pose.translate(0, HINGE_Y, HINGE_Z);
        pose.mulPose(Axis.XP.rotationDegrees(LID_OPEN * t));
        pose.translate(0, -HINGE_Y, -HINGE_Z);
        for (int tex = 0; tex < model.textures.length; tex++) {
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[tex]));
            PanelRenderer.write(vc, pose.last(), model.parts[partLid][tex], 0, 0, 0, null, 0, 0, light);
        }
        CrateStamp stamp = be.stamp();
        text(be.label(), pose, buffers, light);
        if (stamp != CrateStamp.NONE) mark(buffers, pose.last(), stamp == CrateStamp.GRANTED ? MARK_GRANTED : MARK_DENIED, light);
        pose.popPose();

        pose.pushPose();
        pose.translate(0, LATCH_Y, LATCH_Z);
        pose.mulPose(Axis.XP.rotationDegrees(LATCH_OPEN * t));
        pose.translate(0, -LATCH_Y, -LATCH_Z);
        for (int tex = 0; tex < model.textures.length; tex++) {
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[tex]));
            PanelRenderer.write(vc, pose.last(), model.parts[partLatch][tex], 0, 0, 0, null, 0, 0, light);
        }
        pose.popPose();
        pose.popPose();
    }

    private static List<String> wrap(Font font, String text, float limit) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String next = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && font.width(next) > limit) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(next);
            }
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines;
    }

    private static void text(CrateLabel label, PoseStack pose, MultiBufferSource buffers, int light) {
        if (label.contents().isEmpty()) return;
        Font font = Minecraft.getInstance().font;
        float limit = TEXT_WIDTH / TEXT_SCALE;
        List<String> lines = new ArrayList<>();
        lines.add(label.shiftLine());
        lines.add(label.orderLine());
        lines.addAll(wrap(font, label.contentsLine(), limit));
        pose.pushPose();
        pose.translate(LABEL_X - TEXT_X, TEXT_Y, LABEL_Z - TEXT_Z);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            float scale = Math.min(TEXT_SCALE, TEXT_WIDTH / Math.max(1, font.width(line)));
            pose.pushPose();
            pose.translate(0, -i * LINE_PITCH, 0);
            pose.scale(scale, -scale, scale);
            font.drawInBatch(line, 0, 0, INK, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, light);
            pose.popPose();
        }
        pose.popPose();
    }

    private static void mark(MultiBufferSource buffers, PoseStack.Pose pose, ResourceLocation texture, int light) {
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
        float h = MARK_HALF;
        float[][] corners = {{MARK_X + h, MARK_Z + h, 0, 0}, {MARK_X - h, MARK_Z + h, 1, 0}, {MARK_X - h, MARK_Z - h, 1, 1}, {MARK_X + h, MARK_Z - h, 0, 1}};
        for (float[] c : corners) {
            vc.addVertex(pose, c[0], MARK_Y, c[1]).setColor(0xFFFFFFFF).setUv(c[2], c[3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
        }
    }
}
