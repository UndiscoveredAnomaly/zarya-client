package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.block.MiniMonitorBE;
import dev.mirny.zarya.block.MiniMonitorBlock;
import dev.mirny.zarya.block.MiniMonitorVariant;
import dev.mirny.zarya.block.MonitorKind;
import dev.mirny.zarya.client.monitor.MainframeScreens;
import dev.mirny.zarya.client.monitor.MiniScreens;
import dev.mirny.zarya.common.Snapshot;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public class MiniMonitorRenderer implements BlockEntityRenderer<MiniMonitorBE> {
    private static final float UNIT = 1F / MonitorKind.UNITS_PER_BLOCK;
    private static final float BEZEL = (float) MonitorKind.BEZEL;
    private static final float WALL = -0.5F;

    private final Font font;

    public MiniMonitorRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public boolean shouldRenderOffScreen(MiniMonitorBE be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(MiniMonitorBE be) {
        int reach = Math.max(be.variant().cols(), be.variant().rows()) + 1;
        return new AABB(be.getBlockPos()).inflate(reach);
    }

    @Override
    public int getViewDistance() {
        return 512;
    }

    @Override
    public void render(MiniMonitorBE screen, float partialTick, PoseStack pose, MultiBufferSource buffers, int light,
                       int overlay) {
        if (ViewCull.hidden(getRenderBoundingBox(screen))) return;
        Direction facing = screen.getBlockState().getValue(MiniMonitorBlock.FACING);
        MiniMonitorVariant variant = screen.variant();
        Snapshot raw = ClientState.get();
        boolean readout = !variant.content().mainframe() && !variant.content().dressing() && !variant.content().ownScreen();
        Snapshot snapshot = readout ? dev.mirny.zarya.client.monitor.Readouts.view(raw) : raw;
        long gameTime = screen.getLevel() == null ? 0 : screen.getLevel().getGameTime();
        float time = AnimClock.screenSeconds(gameTime, partialTick);

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        Matrix4f cell = pose.last().pose();

        Matrix4f plane = variant.tilted() ? tiltedCasing(cell, buffers, variant) : panelCasing(cell, buffers, variant);
        ScreenCache.draw(screen, cell, plane, buffers, font, painter -> {
            if (NukeClient.takesOver(raw)) {
                NukeClient.takeOver(painter, variant.faceWidth(), variant.faceHeight());
            } else if (variant.content().mainframe()) {
                MainframeScreens.draw(painter, variant, snapshot, time, ClientState.bootAge(), ClientState.bsodAge(),
                        ClientState.sinceSnapshot(), screen.getBlockPos().asLong());
            } else {
                MiniScreens.draw(readout ? dev.mirny.zarya.client.monitor.Readouts.canvas(painter, raw) : painter, variant, snapshot, time, ClientState.bootAge(), ClientState.bsodAge(),
                        ClientState.countdown(), ClientState.purgeAge(), screen.getBlockPos().asLong());
                if (readout) dev.mirny.zarya.client.monitor.Readouts.glitch(painter, raw, variant.faceWidth(), variant.faceHeight());
            }
        });

        pose.popPose();
    }

    private static Matrix4f panelCasing(Matrix4f m, MultiBufferSource buffers, MiniMonitorVariant variant) {
        float x0 = -0.5F;
        float x1 = -0.5F + variant.cols();
        float y0 = -0.5F;
        float y1 = -0.5F + variant.rows();
        float zBack = variant.offset() ? WALL + 1 - (float) MiniMonitorVariant.SLAB : WALL;
        float zFront = zBack + (float) MiniMonitorVariant.SLAB;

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

    private static Matrix4f tiltedCasing(Matrix4f m, MultiBufferSource buffers, MiniMonitorVariant variant) {
        float x0 = -0.5F;
        float x1 = -0.5F + variant.cols();
        float y0 = -0.5F;
        float y1 = -0.5F + variant.rows();
        float zBottom = -0.25F;
        double tilt = Math.toRadians(MiniMonitorVariant.TILT_DEGREES);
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
