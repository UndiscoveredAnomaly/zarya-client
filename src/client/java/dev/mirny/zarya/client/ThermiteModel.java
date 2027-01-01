package dev.mirny.zarya.client;

import com.simibubi.create.content.decoration.copycat.CopycatModel;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class ThermiteModel extends CopycatModel {
    public ThermiteModel(BakedModel original) {
        super(original);
    }

    @Override
    protected List<BakedQuad> getCroppedQuads(BlockState state, Direction side, RandomSource random, BlockState material, ModelData data, RenderType renderType) {
        return getModelOf(material).getQuads(material, side, random, data, renderType);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        BlockState material = getMaterial(data);
        return material == null ? super.getRenderTypes(state, random, data) : getModelOf(material).getRenderTypes(material, random, ModelData.EMPTY);
    }
}
