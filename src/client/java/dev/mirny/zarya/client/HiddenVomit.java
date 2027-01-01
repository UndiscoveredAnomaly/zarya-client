package dev.mirny.zarya.client;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.ZaryaMod;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class HiddenVomit {
    private HiddenVomit() {
    }

    public static void set(boolean hidden) {
        ZaryaClientConfig.setHideVomit(hidden);
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) mc.levelRenderer.allChanged();
    }

    static BakedModel wrap(ResourceLocation id, String variant, BakedModel model) {
        if (!id.equals(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "spill")) || !variant.contains("kind=vomit")) return model;
        return new BakedModelWrapper<>(model) {
            @Override
            public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
                return ZaryaClientConfig.hideVomit() ? List.of() : super.getQuads(state, side, random);
            }

            @Override
            public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType type) {
                return ZaryaClientConfig.hideVomit() ? List.of() : super.getQuads(state, side, random, data, type);
            }
        };
    }

    @SubscribeEvent
    public static void onSound(PlaySoundEvent event) {
        if (ZaryaClientConfig.hideVomit() && event.getSound() != null
                && event.getSound().getLocation().equals(ModSounds.SPLAT.get().getLocation())) event.setSound(null);
    }
}
