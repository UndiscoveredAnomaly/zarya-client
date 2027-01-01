package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.block.MonitorBE;
import dev.mirny.zarya.block.MonitorBlock;
import dev.mirny.zarya.block.MonitorKind;
import dev.mirny.zarya.client.monitor.Canvas;
import dev.mirny.zarya.client.monitor.MonitorScreens;
import dev.mirny.zarya.common.Snapshot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public class MonitorRenderer implements BlockEntityRenderer<MonitorBE> {
    private static final float UNIT = 1F / MonitorKind.UNITS_PER_BLOCK;
    private static final float BEZEL = (float) MonitorKind.BEZEL;

    static final int CASING = 0xFF141A20;
    static final int CASING_TOP = 0xFF222B33;
    static final int CASING_SIDE = 0xFF1B232A;
    static final int BEZEL_FACE = 0xFF2A333C;
    static final int GLASS = 0xFF020304;

    private final Font font;

    public MonitorRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public boolean shouldRenderOffScreen(MonitorBE be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(MonitorBE be) {
        return new AABB(be.getBlockPos()).inflate(6);
    }

    @Override
    public int getViewDistance() {
        return 512;
    }

    @Override
    public void render(MonitorBE monitor, float partialTick, PoseStack pose, MultiBufferSource buffers, int light,
                       int overlay) {
        if (ViewCull.hidden(getRenderBoundingBox(monitor))) return;
        Direction facing = monitor.getBlockState().getValue(MonitorBlock.FACING);
        MonitorKind kind = monitor.kind();
        Snapshot raw = ClientState.get();
        Snapshot snapshot = dev.mirny.zarya.client.monitor.Readouts.view(raw);
        long gameTime = monitor.getLevel() == null ? 0 : monitor.getLevel().getGameTime();
        float time = AnimClock.screenSeconds(gameTime, partialTick);

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        Matrix4f cell = pose.last().pose();

        casing(cell, buffers);

        double tilt = Math.toRadians(MonitorKind.TILT_DEGREES);
        float c = (float) Math.cos(tilt);
        float s = (float) Math.sin(tilt);
        float slope = MonitorKind.ROWS / c;
        float down = slope - BEZEL;
        Matrix4f plane = new Matrix4f(
                UNIT, 0, 0, 0,
                0, -c * UNIT, -s * UNIT, 0,
                0, -s * UNIT, c * UNIT, 0,
                -0.5F + BEZEL, -0.5F + down * c, -0.25F + down * s, 1);
        ScreenCache.draw(monitor, cell, plane, buffers, font, painter -> {
            if (NukeClient.takesOver(raw)) {
                NukeClient.takeOver(painter, MonitorScreens.W, MonitorScreens.H);
            } else if (kind.admin()) {
                dev.mirny.zarya.client.monitor.AdminScreens.draw(painter, kind, raw, AdminState.get(), ShiftHud.elapsed(), time);
            } else {
                MonitorScreens.draw(dev.mirny.zarya.client.monitor.Readouts.canvas(painter, raw), kind, snapshot, time, ClientState.bootAge(),
                        ClientState.bsodAge(), ClientState.countdown(), ClientState.purgeAge());
                dev.mirny.zarya.client.monitor.Readouts.glitch(painter, raw, MonitorScreens.W, MonitorScreens.H);
            }
        });

        pose.popPose();
    }

    private void casing(Matrix4f m, MultiBufferSource buffers) {
        float x0 = -0.5F;
        float x1 = -0.5F + MonitorKind.COLS;
        float y0 = -0.5F;
        float y1 = -0.5F + MonitorKind.ROWS;
        float zWall = -0.5F;
        float zBottom = -0.25F;
        float zTop = zBottom + MonitorKind.ROWS * (float) Math.tan(Math.toRadians(MonitorKind.TILT_DEGREES));

        bezel(m, buffers, BEZEL_FACE, x0, y0, zBottom, x1, y0, zBottom, x1, y1, zTop, x0, y1, zTop);
        quad(m, buffers, CASING_SIDE, x0, y0, zWall, x0, y0, zBottom, x0, y1, zTop, x0, y1, zWall);
        quad(m, buffers, CASING_SIDE, x1, y0, zWall, x1, y0, zBottom, x1, y1, zTop, x1, y1, zWall);
        quad(m, buffers, CASING_TOP, x0, y1, zWall, x1, y1, zWall, x1, y1, zTop, x0, y1, zTop);
        quad(m, buffers, CASING, x0, y0, zWall, x1, y0, zWall, x1, y0, zBottom, x0, y0, zBottom);
        quad(m, buffers, CASING, x0, y0, zWall, x1, y0, zWall, x1, y1, zWall, x0, y1, zWall);
    }

    static void quad(Matrix4f m, MultiBufferSource buffers, int argb, float x0, float y0, float z0,
                             float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3) {
        VertexConsumer vc = buffers.getBuffer(ZaryaRenderTypes.casing());
        vertex(vc, m, argb, x0, y0, z0);
        vertex(vc, m, argb, x1, y1, z1);
        vertex(vc, m, argb, x2, y2, z2);
        vertex(vc, m, argb, x3, y3, z3);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, int argb, float x, float y, float z) {
        vc.addVertex(m, x, y, z).setColor(argb).setUv(0.5F, 0.5F).setLight(LightTexture.FULL_BRIGHT);
    }

    private static final float FRAME_OVERLAP = 0.0015F;

    static void bezel(Matrix4f m, MultiBufferSource buffers, int argb, float x0, float y0, float z0,
                      float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3) {
        float[][] p = {{x0, y0, z0}, {x1, y1, z1}, {x2, y2, z2}, {x3, y3, z3}};
        float mu = (BEZEL - FRAME_OVERLAP) / distance(p[0], p[1]);
        float mv = (BEZEL - FRAME_OVERLAP) / distance(p[0], p[3]);
        patch(m, buffers, argb, p, 0, 1, 0, mv);
        patch(m, buffers, argb, p, 0, 1, 1 - mv, 1);
        patch(m, buffers, argb, p, 0, mu, mv, 1 - mv);
        patch(m, buffers, argb, p, 1 - mu, 1, mv, 1 - mv);
    }

    private static float distance(float[] a, float[] b) {
        return (float) Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }

    private static void patch(Matrix4f m, MultiBufferSource buffers, int argb, float[][] p, float u0, float u1, float v0, float v1) {
        float[] a = at(p, u0, v0);
        float[] b = at(p, u1, v0);
        float[] c = at(p, u1, v1);
        float[] d = at(p, u0, v1);
        quad(m, buffers, argb, a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2], d[0], d[1], d[2]);
    }

    private static float[] at(float[][] p, float u, float v) {
        float[] out = new float[3];
        for (int i = 0; i < 3; i++) {
            float bottom = p[0][i] + (p[1][i] - p[0][i]) * u;
            float top = p[3][i] + (p[2][i] - p[3][i]) * u;
            out[i] = bottom + (top - bottom) * v;
        }
        return out;
    }

    static final class Painter implements Canvas {
        private static final float RECT = 0;
        private static final float TRI = 1;

        private final Matrix4f m;
        private final MultiBufferSource buffers;
        private final Font font;
        private record Text(String text, float x, float y, float scale, int argb) {
        }

        record Content(float[] shapes, List<?> texts) {
        }

        private final List<Text> texts = new ArrayList<>();
        private float[] shapes = new float[16384];
        private int size;
        private float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;

        Painter(Matrix4f m, MultiBufferSource buffers, Font font) {
            this.m = m;
            this.buffers = buffers;
            this.font = font;
        }

        @Override
        public void layer(int layer) {
        }

        private void cover(float x, float y) {
            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
        }

        private void room(int count) {
            if (size + count > shapes.length) shapes = java.util.Arrays.copyOf(shapes, shapes.length * 2);
        }

        @Override
        public void rect(float x, float y, float w, float h, int argb) {
            cover(x, y);
            cover(x + w, y + h);
            room(6);
            shapes[size] = RECT;
            shapes[size + 1] = x;
            shapes[size + 2] = y;
            shapes[size + 3] = x + w;
            shapes[size + 4] = y + h;
            shapes[size + 5] = argb & 0xFFFFFF;
            size += 6;
        }

        @Override
        public void tri(float x0, float y0, float x1, float y1, float x2, float y2, int argb) {
            cover(x0, y0);
            cover(x1, y1);
            cover(x2, y2);
            room(8);
            shapes[size] = TRI;
            shapes[size + 1] = x0;
            shapes[size + 2] = y0;
            shapes[size + 3] = x1;
            shapes[size + 4] = y1;
            shapes[size + 5] = x2;
            shapes[size + 6] = y2;
            shapes[size + 7] = argb & 0xFFFFFF;
            size += 8;
        }

        @Override
        public void text(String text, float x, float y, float scale, int argb) {
            texts.add(new Text(Dyslexia.screen(text), x, y, scale, argb));
        }

        @Override
        public float textWidth(String text, float scale) {
            return font.width(Dyslexia.screen(text)) * scale;
        }

        boolean matches(Content other) {
            return other != null && java.util.Arrays.equals(shapes, 0, size, other.shapes(), 0, other.shapes().length)
                    && texts.equals(other.texts());
        }

        Content content() {
            return new Content(java.util.Arrays.copyOf(shapes, size), List.copyOf(texts));
        }

        void flush() {
            if (size > 0) {
                quad(buffers.getBuffer(ZaryaRenderTypes.glass()), GLASS, minX, maxY, maxX, maxY, maxX, minY, minX, minY);
                VertexConsumer vc = buffers.getBuffer(ZaryaRenderTypes.face());
                for (int i = 0; i < size; ) {
                    if (shapes[i] == RECT) {
                        int color = 0xFF000000 | (int) shapes[i + 5];
                        quad(vc, color, shapes[i + 1], shapes[i + 4], shapes[i + 3], shapes[i + 4], shapes[i + 3],
                                shapes[i + 2], shapes[i + 1], shapes[i + 2]);
                        i += 6;
                    } else {
                        int color = 0xFF000000 | (int) shapes[i + 7];
                        quad(vc, color, shapes[i + 1], shapes[i + 2], shapes[i + 3], shapes[i + 4], shapes[i + 5],
                                shapes[i + 6], shapes[i + 5], shapes[i + 6]);
                        i += 8;
                    }
                }
                size = 0;
            }
            for (Text text : texts) {
                Matrix4f t = new Matrix4f(m).translate(text.x(), text.y(), 0).scale(text.scale(), text.scale(), 1F);
                font.drawInBatch(text.text(), 0, 0, text.argb(), false, t, buffers, Font.DisplayMode.POLYGON_OFFSET, 0,
                        LightTexture.FULL_BRIGHT);
            }
            texts.clear();
        }

        private void quad(VertexConsumer vc, int argb, float x0, float y0, float x1, float y1, float x2, float y2,
                          float x3, float y3) {
            vertex(vc, m, argb, x0, y0, 0);
            vertex(vc, m, argb, x1, y1, 0);
            vertex(vc, m, argb, x2, y2, 0);
            vertex(vc, m, argb, x3, y3, 0);
        }
    }
}
