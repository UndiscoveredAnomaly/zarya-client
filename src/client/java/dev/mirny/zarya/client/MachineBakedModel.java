package dev.mirny.zarya.client;

import dev.mirny.zarya.block.CyclotronRepairBlock;
import dev.mirny.zarya.block.MachineBlock;
import dev.mirny.zarya.block.MachineShape;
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

final class MachineBakedModel implements IDynamicBakedModel {
    private final String model;
    private final MachineShape shape;
    private final List<List<MachineBake.Piece>> cells;
    private final TextureAtlasSprite[] sprites;
    private final float[][] crops;
    private final boolean[] emissive;
    private final TextureAtlasSprite particle;
    private final ConcurrentHashMap<Integer, List<BakedQuad>> cache = new ConcurrentHashMap<>();

    MachineBakedModel(String model, MachineShape shape, List<List<MachineBake.Piece>> cells, TextureAtlasSprite[] sprites, float[][] crops,
                      boolean[] emissive, TextureAtlasSprite particle) {
        this.model = model;
        this.shape = shape;
        this.cells = cells;
        this.sprites = sprites;
        this.crops = crops;
        this.emissive = emissive;
        this.particle = particle;
    }

    private int cell(BlockState state) {
        if (state.getBlock() instanceof MachineBlock block && block.kind().model.equals(model)) return block.cell(state);
        if (state.getBlock() instanceof CyclotronRepairBlock block && block.model().equals(model)) {
            int part = state.getValue(CyclotronRepairBlock.PART);
            if (part < block.kind().cells()) return shape.index(block.kind().partX(part), block.kind().partY(part), block.kind().partZ(part));
        }
        return -1;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data,
                                    @Nullable RenderType renderType) {
        if (state == null || side != null) return List.of();
        int cell = cell(state);
        if (cell < 0 || cell >= cells.size() || cells.get(cell).isEmpty()) return List.of();
        int turns = RackBake.turns(state.getValue(MachineBlock.FACING).toYRot());
        return cache.computeIfAbsent(cell * 4 + turns, key -> build(key / 4, key % 4));
    }

    private List<BakedQuad> build(int cell, int turns) {
        List<RackBake.Quad> raw = MachineBake.quads(cells.get(cell), shape.i(cell), shape.j(cell), shape.k(cell), turns);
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
        return ChunkRenderTypeSet.of(RenderType.cutoutMipped());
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
