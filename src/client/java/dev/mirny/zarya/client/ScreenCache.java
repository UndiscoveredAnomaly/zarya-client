package dev.mirny.zarya.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.joml.Matrix4f;

final class ScreenCache {
    private static final long CHECK_NANOS = 1_000_000_000L / 30;
    private static final Map<BlockEntity, Screen> SCREENS = new HashMap<>();
    private static final ByteBufferBuilder SCRATCH = new ByteBufferBuilder(1 << 16);

    private record Mesh(RenderType type, VertexBuffer buffer) {
    }

    private static final class Screen {
        private final List<Mesh> meshes = new ArrayList<>();
        private MonitorRenderer.Painter.Content content;
        private long checked;

        private void close() {
            meshes.forEach(mesh -> mesh.buffer().close());
            meshes.clear();
        }
    }

    private static final class Recorder implements MultiBufferSource {
        private final Map<RenderType, List<float[]>> vertices = new LinkedHashMap<>();

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            return new Sink(vertices.computeIfAbsent(type, t -> new ArrayList<>()));
        }
    }

    private static final class Sink implements VertexConsumer {
        private final List<float[]> out;
        private float[] vertex;

        private Sink(List<float[]> out) {
            this.out = out;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            vertex = new float[]{x, y, z, 0, 0, 0, 0};
            out.add(vertex);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            vertex[3] = Float.intBitsToFloat(alpha << 24 | red << 16 | green << 8 | blue);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            vertex[4] = u;
            vertex[5] = v;
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            vertex[6] = Float.intBitsToFloat(u & 0xFFFF | v << 16);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }
    }

    private ScreenCache() {
    }

    static void draw(BlockEntity be, Matrix4f cell, Matrix4f plane, MultiBufferSource buffers, Font font,
                     Consumer<MonitorRenderer.Painter> content) {
        if (ShaderPacks.inUse()) {
            MonitorRenderer.Painter painter = new MonitorRenderer.Painter(new Matrix4f(cell).mul(plane), buffers, font);
            content.accept(painter);
            painter.flush();
            return;
        }
        Screen screen = SCREENS.computeIfAbsent(be, b -> new Screen());
        long now = System.nanoTime();
        if (screen.content == null || now - screen.checked >= CHECK_NANOS) {
            screen.checked = now;
            Recorder recorder = new Recorder();
            MonitorRenderer.Painter painter = new MonitorRenderer.Painter(plane, recorder, font);
            content.accept(painter);
            if (!painter.matches(screen.content)) {
                screen.content = painter.content();
                painter.flush();
                upload(screen, recorder);
            }
        }
        Matrix4f modelView = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(cell);
        for (Mesh mesh : screen.meshes) {
            mesh.type().setupRenderState();
            mesh.buffer().bind();
            mesh.buffer().drawWithShader(modelView, RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
            mesh.type().clearRenderState();
        }
        VertexBuffer.unbind();
    }

    private static void upload(Screen screen, Recorder recorder) {
        screen.close();
        recorder.vertices.forEach((type, vertices) -> {
            BufferBuilder builder = new BufferBuilder(SCRATCH, type.mode(), type.format());
            for (float[] v : vertices) {
                builder.addVertex(v[0], v[1], v[2])
                        .setColor(Float.floatToRawIntBits(v[3]))
                        .setUv(v[4], v[5])
                        .setLight(Float.floatToRawIntBits(v[6]));
            }
            MeshData data = builder.build();
            if (data == null) return;
            VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
            buffer.bind();
            buffer.upload(data);
            screen.meshes.add(new Mesh(type, buffer));
        });
        VertexBuffer.unbind();
    }

    static void sweep() {
        for (Iterator<Map.Entry<BlockEntity, Screen>> it = SCREENS.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<BlockEntity, Screen> entry = it.next();
            if (!entry.getKey().isRemoved() && entry.getKey().getLevel() == Minecraft.getInstance().level) continue;
            entry.getValue().close();
            it.remove();
        }
    }

    static void clear() {
        SCREENS.values().forEach(Screen::close);
        SCREENS.clear();
    }
}
