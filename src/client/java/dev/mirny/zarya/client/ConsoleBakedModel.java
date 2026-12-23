package dev.mirny.zarya.client;

import dev.mirny.zarya.block.ConsoleBlock;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

final class ConsoleBakedModel implements IDynamicBakedModel {
    private final float[][] perTexture;
    private final TextureAtlasSprite[] sprites;
    private final float[][] crops;
    private final boolean[] emissive;
    private final TextureAtlasSprite particle;
    private final ConcurrentHashMap<BlockState, List<BakedQuad>> cache = new ConcurrentHashMap<>();

    ConsoleBakedModel(float[][] perTexture, TextureAtlasSprite[] sprites, float[][] crops, boolean[] emissive, TextureAtlasSprite particle) {
        this.perTexture = perTexture;
        this.sprites = sprites;
        this.crops = crops;
        this.emissive = emissive;
        this.particle = particle;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data,
                                    @Nullable RenderType renderType) {
        if (state == null || side != null || !(state.getBlock() instanceof ConsoleBlock)) return List.of();
        return cache.computeIfAbsent(state, this::build);
    }

    private List<BakedQuad> build(BlockState state) {
        ConsoleBlock block = (ConsoleBlock) state.getBlock();
        int width = block.def().width();
        int col = state.getValue(ConsoleBlock.COL);
        int row = state.getValue(ConsoleBlock.ROW);
        if (col >= width || row >= block.def().height()) return List.of();
        List<MachineBake.Piece> pieces = ConsoleBake.cell(perTexture, width, block.def().height(), col, row);
        int turns = RackBake.turns(state.getValue(ConsoleBlock.FACING).toYRot());
        List<RackBake.Quad> raw = MachineBake.quads(pieces, width - 1 - col, row, 0, turns);
        BakedQuad[] out = new BakedQuad[raw.size()];
        for (int n = 0; n < out.length; n++) {
            RackBake.Quad q = raw.get(n);
            TextureAtlasSprite sprite = sprites[q.texture];
            float[] bounds = {sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1()};
            boolean glow = emissive[q.texture];
            int[] vertices = RackBake.vertices(q, crops[q.texture], bounds, glow ? RackBake.LIGHT_FULL : RackBake.LIGHT_FLOOR);
            out[n] = new BakedQuad(vertices, -1, Direction.from3DDataValue(q.face), sprite, !glow, false);
        }
        return List.of(out);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return ChunkRenderTypeSet.of(RenderType.cutout());
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean usesBlockLight() {
        return true;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return particle;
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }
}
