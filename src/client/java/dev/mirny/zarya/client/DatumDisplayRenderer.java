package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.block.DatumDisplayBE;
import dev.mirny.zarya.block.DatumDisplayBlock;
import dev.mirny.zarya.block.DatumDisplayVariant;
import dev.mirny.zarya.block.MonitorKind;
import dev.mirny.zarya.client.monitor.DatumScreens;
import dev.mirny.zarya.client.monitor.RackScreen;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.Snapshot;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public class DatumDisplayRenderer implements BlockEntityRenderer<DatumDisplayBE> {
    private static final float UNIT = 1F / MonitorKind.UNITS_PER_BLOCK;
    private static final float BEZEL = (float) MonitorKind.BEZEL;
    private static final float WALL = -0.5F;
    private static final float SLAB = (float) DatumDisplayVariant.SLAB;
    private static final int DARK = 0xFF020304;

    private final Font font;

    public DatumDisplayRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public boolean shouldRenderOffScreen(DatumDisplayBE be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(DatumDisplayBE be) {
        int reach = Math.max(be.variant().cols(), be.variant().rows()) + 1;
        return new AABB(be.getBlockPos()).inflate(reach);
    }

    @Override
    public int getViewDistance() {
        return 512;
    }

    @Override
    public void render(DatumDisplayBE display, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        if (ViewCull.hidden(getRenderBoundingBox(display))) return;
        Direction facing = display.getBlockState().getValue(DatumDisplayBlock.FACING);
        DatumDisplayVariant variant = display.variant();
        Snapshot snapshot = ClientState.get();
        long gameTime = display.getLevel() == null ? 0 : display.getLevel().getGameTime();
        float time = AnimClock.screenSeconds(gameTime, partialTick);

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        Matrix4f cell = pose.last().pose();

        Matrix4f plane = variant.tilted() ? tiltedCasing(cell, buffers, variant) : panelCasing(cell, buffers, variant);
        Matrix4f face = new Matrix4f(cell).mul(plane);
        int w = variant.faceWidth();
        int h = variant.faceHeight();
        double bsodAge = ClientState.bsodAge();
        long pos = display.getBlockPos().asLong();

        if (snapshot.outcome() == Outcome.KABOOM.ordinal()) {
            dark(face, buffers, w, h);
        } else if (NukeClient.takesOver(snapshot)) {
            MonitorRenderer.Painter painter = new MonitorRenderer.Painter(face, buffers, font);
            NukeClient.takeOver(painter, w, h);
            painter.flush();
        } else if (snapshot.meltdown() == Meltdown.P4.ordinal() && DatumScreens.crashed(pos, bsodAge)) {
            MonitorRenderer.Painter painter = new MonitorRenderer.Painter(face, buffers, font);
            DatumScreens.drawBsod(painter, pos, w, h, bsodAge, Math.max(0.55F, w / (float) RackScreen.W));
            painter.flush();
        } else {
            screensaver(face, buffers, variant, time);
        }

        pose.popPose();
    }

    private static void dark(Matrix4f plane, MultiBufferSource buffers, int w, int h) {
        MonitorRenderer.Painter painter = new MonitorRenderer.Painter(plane, buffers, null);
        painter.rect(0, 0, w, h, DARK);
        painter.flush();
    }

    private static void screensaver(Matrix4f m, MultiBufferSource buffers, DatumDisplayVariant variant, float time) {
        int w = variant.faceWidth();
        int h = variant.faceHeight();
        int frame = DatumScreens.frameAt(time);
        float strip = DatumScreens.FRAMES * (float) DatumScreens.FRAME_PIXELS;
        float v0 = (frame * (float) DatumScreens.FRAME_PIXELS + 0.5F) / strip;
        float v1 = ((frame + 1) * (float) DatumScreens.FRAME_PIXELS - 0.5F) / strip;
        float tileW = w / (float) variant.cols();
        float tileH = h / (float) variant.rows();

        VertexConsumer vc = buffers.getBuffer(ZaryaRenderTypes.datumScreen());
        for (int row = 0; row < variant.rows(); row++) {
            for (int col = 0; col < variant.cols(); col++) {
                float x0 = col * tileW;
                float x1 = x0 + tileW;
                float y0 = row * tileH;
                float y1 = y0 + tileH;
                vertex(vc, m, x0, y0, 0F, v0);
                vertex(vc, m, x1, y0, 1F, v0);
                vertex(vc, m, x1, y1, 1F, v1);
                vertex(vc, m, x0, y1, 0F, v1);
            }
        }
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, float x, float y, float u, float v) {
        vc.addVertex(m, x, y, 0F)
                .setColor(0xFFFFFFFF)
                .setUv(u, v)
                .setLight(LightTexture.FULL_BRIGHT);
    }

    private static Matrix4f panelCasing(Matrix4f m, MultiBufferSource buffers, DatumDisplayVariant variant) {
        float x0 = variant.centered() ? -variant.cols() / 2F : -0.5F;
        float x1 = x0 + variant.cols();
        float y0 = variant.centered() ? -variant.rows() / 2F : -0.5F;
        float y1 = y0 + variant.rows();
        float zBack = variant.offset() ? WALL + 1 - SLAB : WALL;
        float zFront = zBack + SLAB;

        MonitorRenderer.bezel(m, buffers, MonitorRenderer.BEZEL_FACE, x0, y0, zFront, x1, y0, zFront, x1, y1, zFront, x0, y1, zFront);
        MonitorRenderer.quad(m, buffers, MonitorRenderer.CASING_SIDE, x0, y0, zBack, x0, y0, zFront, x0, y1, zFront, x0, y1, zBack);
        MonitorRenderer.quad(m, buffers, MonitorRenderer.CASING_SIDE, x1, y0, zBack, x1, y0, zFront, x1, y1, zFront, x1, y1, zBack);
        MonitorRenderer.quad(m, buffers, MonitorRenderer.CASING_TOP, x0, y1, zBack, x1, y1, zBack, x1, y1, zFront, x0, y1, zFront);
        MonitorRenderer.quad(m, buffers, MonitorRenderer.CASING, x0, y0, zBack, x1, y0, zBack, x1, y0, zFront, x0, y0, zFront);
        MonitorRenderer.quad(m, buffers, MonitorRenderer.CASING, x0, y0, zBack, x1, y0, zBack, x1, y1, zBack, x0, y1, zBack);

        return new Matrix4f(
                UNIT, 0, 0, 0,
                0, -UNIT, 0, 0,
                0, 0, UNIT, 0,
                x0 + BEZEL, y1 - BEZEL, zFront, 1);
    }

    private static Matrix4f tiltedCasing(Matrix4f m, MultiBufferSource buffers, DatumDisplayVariant variant) {
        float x0 = variant.centered() ? -variant.cols() / 2F : -0.5F;
        float x1 = x0 + variant.cols();
        float y0 = variant.centered() ? -variant.rows() / 2F : -0.5F;
        float y1 = y0 + variant.rows();
        float zBottom = -0.25F;
        double tilt = Math.toRadians(DatumDisplayVariant.TILT_DEGREES);
        float zTop = zBottom + variant.rows() * (float) Math.tan(tilt);

        MonitorRenderer.bezel(m, buffers, MonitorRenderer.BEZEL_FACE, x0, y0, zBottom, x1, y0, zBottom, x1, y1, zTop, x0, y1, zTop);
        MonitorRenderer.quad(m, buffers, MonitorRenderer.CASING_SIDE, x0, y0, WALL, x0, y0, zBottom, x0, y1, zTop, x0, y1, WALL);
        MonitorRenderer.quad(m, buffers, MonitorRenderer.CASING_SIDE, x1, y0, WALL, x1, y0, zBottom, x1, y1, zTop, x1, y1, WALL);
        MonitorRenderer.quad(m, buffers, MonitorRenderer.CASING_TOP, x0, y1, WALL, x1, y1, WALL, x1, y1, zTop, x0, y1, zTop);
        MonitorRenderer.quad(m, buffers, MonitorRenderer.CASING, x0, y0, WALL, x1, y0, WALL, x1, y0, zBottom, x0, y0, zBottom);
        MonitorRenderer.quad(m, buffers, MonitorRenderer.CASING, x0, y0, WALL, x1, y0, WALL, x1, y1, WALL, x0, y1, WALL);

        float c = (float) Math.cos(tilt);
        float s = (float) Math.sin(tilt);
        float down = (float) variant.slope() - BEZEL;
        return new Matrix4f(
                UNIT, 0, 0, 0,
                0, -c * UNIT, -s * UNIT, 0,
                0, -s * UNIT, c * UNIT, 0,
                x0 + BEZEL, y0 + down * c, zBottom + down * s, 1);
    }
}
