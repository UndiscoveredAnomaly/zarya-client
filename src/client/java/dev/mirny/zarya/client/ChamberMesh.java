package dev.mirny.zarya.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.mirny.zarya.block.CoreBE;
import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;

final class ChamberMesh implements AutoCloseable {
    static final int RADIUS = 48;
    private static final int GRID = RADIUS * 2 + 1;
    private static final int MAX_BLOCKS = 120_000;
    private static final int NEAR_AIR = 3;
    private static final Direction[] DIRECTIONS = Direction.values();

    private final Level level;
    private final BlockPos core;
    private final BitSet seen = new BitSet(GRID * GRID * GRID);
    private final BitSet open = new BitSet(GRID * GRID * GRID);
    private final IntArrayFIFOQueue queue = new IntArrayFIFOQueue();
    private final IntArrayFIFOQueue behindGlass = new IntArrayFIFOQueue();
    private final RandomSource random = RandomSource.create();
    private final List<BlockEntity> machines = new ArrayList<>();
    private ByteBufferBuilder solidBytes = new ByteBufferBuilder(1 << 21);
    private ByteBufferBuilder clearBytes = new ByteBufferBuilder(1 << 18);
    private BufferBuilder solid = new BufferBuilder(solidBytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
    private BufferBuilder clear = new BufferBuilder(clearBytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
    private VertexBuffer solidBuffer;
    private VertexBuffer clearBuffer;
    private int blocks;
    private boolean done;

    ChamberMesh(Level level, BlockPos core) {
        this.level = level;
        this.core = core.immutable();
        int middle = index(RADIUS, RADIUS, RADIUS);
        seen.set(middle);
        open.set(middle);
        queue.enqueue(middle);
    }

    boolean done() {
        return done;
    }

    int blocks() {
        return blocks;
    }

    List<BlockEntity> machines() {
        return machines;
    }

    private static int index(int x, int y, int z) {
        return (y * GRID + z) * GRID + x;
    }

    void work(long nanos) {
        if (done) return;
        long until = System.nanoTime() + nanos;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        PoseStack pose = new PoseStack();
        ModelBlockRenderer.enableCaching();
        try {
            for (int n = 0; blocks < MAX_BLOCKS; n++) {
                if ((n & 15) == 15 && System.nanoTime() >= until) return;
                if (!queue.isEmpty()) visit(queue.dequeueInt(), true, at, pose);
                else if (!behindGlass.isEmpty()) visit(behindGlass.dequeueInt(), false, at, pose);
                else break;
            }
        } finally {
            ModelBlockRenderer.clearCache();
        }
        finish();
    }

    private void visit(int cell, boolean inside, BlockPos.MutableBlockPos at, PoseStack pose) {
        int cx = cell % GRID;
        int cz = cell / GRID % GRID;
        int cy = cell / (GRID * GRID);
        for (Direction direction : DIRECTIONS) {
            int x = cx + direction.getStepX();
            int y = cy + direction.getStepY();
            int z = cz + direction.getStepZ();
            if (x < 0 || y < 0 || z < 0 || x >= GRID || y >= GRID || z >= GRID) continue;
            int next = index(x, y, z);
            if (seen.get(next)) continue;
            seen.set(next);
            at.set(core.getX() + x - RADIUS, core.getY() + y - RADIUS, core.getZ() + z - RADIUS);
            BlockState state = level.getBlockState(at);
            if (!state.isAir()) add(state, at, pose);
            boolean glass = !state.isAir() && !state.getCollisionShape(level, at).isEmpty() && !BeaconOcclusion.blocks(level, at);
            if (!glass && !state.isAir() && state.isCollisionShapeFullBlock(level, at)) continue;
            if (inside && !glass) {
                open.set(next);
                queue.enqueue(next);
            } else {
                behindGlass.enqueue(next);
            }
        }
    }

    private void add(BlockState state, BlockPos at, PoseStack pose) {
        if (state.getRenderShape() != RenderShape.MODEL) return;
        blocks++;
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        BakedModel model = dispatcher.getBlockModel(state);
        ModelData data = model.getModelData(level, at, state, level.getModelData(at));
        random.setSeed(state.getSeed(at));
        for (RenderType type : model.getRenderTypes(state, random, data)) {
            BufferBuilder into = type == RenderType.translucent() || type == RenderType.tripwire() ? clear : solid;
            pose.pushPose();
            pose.translate(at.getX() - core.getX(), at.getY() - core.getY(), at.getZ() - core.getZ());
            dispatcher.renderBatched(state, at, level, pose, into, true, random, data, type);
            pose.popPose();
        }
    }

    private void finish() {
        done = true;
        solidBuffer = upload(solid);
        clearBuffer = upload(clear);
        solid = null;
        clear = null;
        freeBytes();
        for (int cx = SectionPos.blockToSectionCoord(core.getX() - RADIUS); cx <= SectionPos.blockToSectionCoord(core.getX() + RADIUS); cx++) {
            for (int cz = SectionPos.blockToSectionCoord(core.getZ() - RADIUS); cz <= SectionPos.blockToSectionCoord(core.getZ() + RADIUS); cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity machine : chunk.getBlockEntities().values()) {
                    if (!(machine instanceof CoreBE) && facesTheChamber(machine.getBlockPos())) machines.add(machine);
                }
            }
        }
        queue.clear();
        behindGlass.clear();
    }

    private boolean facesTheChamber(BlockPos at) {
        int x = at.getX() - core.getX() + RADIUS;
        int y = at.getY() - core.getY() + RADIUS;
        int z = at.getZ() - core.getZ() + RADIUS;
        for (int dy = -NEAR_AIR; dy <= NEAR_AIR; dy++) {
            for (int dz = -NEAR_AIR; dz <= NEAR_AIR; dz++) {
                for (int dx = -NEAR_AIR; dx <= NEAR_AIR; dx++) {
                    int nx = x + dx;
                    int ny = y + dy;
                    int nz = z + dz;
                    if (nx < 0 || ny < 0 || nz < 0 || nx >= GRID || ny >= GRID || nz >= GRID) continue;
                    if (open.get(index(nx, ny, nz))) return true;
                }
            }
        }
        return false;
    }

    private static VertexBuffer upload(BufferBuilder builder) {
        MeshData data = builder.build();
        if (data == null) return null;
        VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        buffer.bind();
        buffer.upload(data);
        VertexBuffer.unbind();
        return buffer;
    }

    void drawSolid(Matrix4f view, Matrix4f projection, Runnable bind) {
        draw(RenderType.cutoutMipped(), solidBuffer, view, projection, bind);
    }

    void drawClear(Matrix4f view, Matrix4f projection, Runnable bind) {
        draw(RenderType.translucent(), clearBuffer, view, projection, bind);
    }

    private static void draw(RenderType type, VertexBuffer buffer, Matrix4f view, Matrix4f projection, Runnable bind) {
        if (buffer == null) return;
        type.setupRenderState();
        try {

            bind.run();
            ShaderInstance shader = RenderSystem.getShader();
            if (shader == null) return;
            if (shader.CHUNK_OFFSET != null) shader.CHUNK_OFFSET.set(0F, 0F, 0F);
            buffer.bind();
            buffer.drawWithShader(new Matrix4f(view).translate(-0.5F, -0.5F, -0.5F), projection, shader);
            VertexBuffer.unbind();
        } finally {
            type.clearRenderState();
            bind.run();
        }
    }

    private void freeBytes() {
        if (solidBytes != null) solidBytes.close();
        if (clearBytes != null) clearBytes.close();
        solidBytes = null;
        clearBytes = null;
    }

    @Override
    public void close() {
        done = true;
        solid = null;
        clear = null;
        freeBytes();
        if (solidBuffer != null) solidBuffer.close();
        if (clearBuffer != null) clearBuffer.close();
        solidBuffer = null;
        clearBuffer = null;
        machines.clear();
    }
}
