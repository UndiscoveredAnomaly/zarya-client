package dev.mirny.zarya.client;

import dev.mirny.zarya.block.ConsoleBlock;
import dev.mirny.zarya.panel.Station;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

final class ConsoleBakedModel implements IDynamicBakedModel {
    static final ModelProperty<byte[]> POSITIONS = new ModelProperty<>();

    private final float[][] perTexture;
    private final TextureAtlasSprite[] sprites;
    private final float[][] crops;
    private final boolean[] emissive;
    private final TextureAtlasSprite particle;
    private final PanelModel panel;
    private final ConcurrentHashMap<BlockState, List<BakedQuad>> cache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Resting, List<BakedQuad>> resting = new ConcurrentHashMap<>();

    private record Resting(BlockState state, int spot, byte position) {
    }

    ConsoleBakedModel(float[][] perTexture, TextureAtlasSprite[] sprites, float[][] crops, boolean[] emissive, TextureAtlasSprite particle, PanelModel panel) {
        this.perTexture = perTexture;
        this.sprites = sprites;
        this.crops = crops;
        this.emissive = emissive;
        this.particle = particle;
        this.panel = panel;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data,
                                    @Nullable RenderType renderType) {
        if (state == null || side != null || !(state.getBlock() instanceof ConsoleBlock)) return List.of();
        List<BakedQuad> still = cache.computeIfAbsent(state, s -> build(s, perTexture));
        byte[] positions = data.get(POSITIONS);
        Station station = ((ConsoleBlock) state.getBlock()).def().station();
        if (station == null || positions == null) return still;
        List<BakedQuad> out = new java.util.ArrayList<>(still);
        for (int i = 0; i < positions.length; i++) {
            if (positions[i] != StationMotion.ABSENT) out.addAll(resting.computeIfAbsent(new Resting(state, i, positions[i]), r -> rest(r, station)));
        }
        return out;
    }

    private List<BakedQuad> rest(Resting r, Station station) {
        Station.Spot spot = station.spots().get(r.spot);
        List<BakedQuad> out = new java.util.ArrayList<>();
        int sheet = perTexture.length - 1;
        for (Station.Part part : spot.parts()) {
            int index = panel.part(part.name());
            if (index < 0) continue;
            float[][] only = new float[perTexture.length][0];
            only[sheet] = StationPose.move(station, spot, part, part.at(r.position), panel.parts[index][sheet]);
            out.addAll(build(r.state, only));
        }
        return List.copyOf(out);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        if (!(state.getBlock() instanceof ConsoleBlock block) || block.def().station() == null) return data;
        BlockPos origin = pos.relative(ConsoleBlock.rightOf(state.getValue(ConsoleBlock.FACING)), -state.getValue(ConsoleBlock.COL)).below(state.getValue(ConsoleBlock.ROW));
        return data.derive().with(POSITIONS, StationMotion.of(block.def(), origin).baked()).build();
    }

    private List<BakedQuad> build(BlockState state, float[][] from) {
        ConsoleBlock block = (ConsoleBlock) state.getBlock();
        int width = block.def().width();
        int col = state.getValue(ConsoleBlock.COL);
        int row = state.getValue(ConsoleBlock.ROW);
        if (col >= width || row >= block.def().height()) return List.of();
        List<MachineBake.Piece> pieces = ConsoleBake.cell(from, width, block.def().height(), col, row);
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
