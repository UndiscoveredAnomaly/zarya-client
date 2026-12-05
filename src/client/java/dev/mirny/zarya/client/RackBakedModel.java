package dev.mirny.zarya.client;

import dev.mirny.zarya.block.RackBlock;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

final class RackBakedModel implements IDynamicBakedModel {
    private final float[][] perTexture;
    private final TextureAtlasSprite[] sprites;
    private final float[][] crops;
    private final boolean[] emissive;
    private final TextureAtlasSprite particle;
    private final ConcurrentHashMap<Integer, List<BakedQuad>> cache = new ConcurrentHashMap<>();

    RackBakedModel(float[][] perTexture, TextureAtlasSprite[] sprites, float[][] crops, boolean[] emissive, TextureAtlasSprite particle) {
        this.perTexture = perTexture;
        this.sprites = sprites;
        this.crops = crops;
        this.emissive = emissive;
        this.particle = particle;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType) {
        if (state == null || side != null) return List.of();
        if (!state.hasProperty(RackBlock.FACING) || !state.hasProperty(RackBlock.HALF)) return List.of();
        int turns = RackBake.turns(state.getValue(RackBlock.FACING).toYRot());
        boolean upper = state.getValue(RackBlock.HALF) == DoubleBlockHalf.UPPER;
        return cache.computeIfAbsent(turns * 2 + (upper ? 1 : 0), key -> build(key / 2, key % 2 == 1));
    }

    private List<BakedQuad> build(int turns, boolean upper) {
        List<RackBake.Quad> raw = RackBake.quads(perTexture, turns, upper);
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
        return ChunkRenderTypeSet.of(RenderType.solid());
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
