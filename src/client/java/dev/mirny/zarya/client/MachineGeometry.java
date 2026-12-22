package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.block.MachineShape;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;

public record MachineGeometry(String model) implements IUnbakedGeometry<MachineGeometry> {
    public static final IGeometryLoader<MachineGeometry> LOADER = (json, context) ->
            new MachineGeometry(GsonHelper.getAsString(json, "model"));

    @Override
    public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter,
                           ModelState modelState, ItemOverrides overrides) {
        PanelModel panel = PanelModel.load(model);
        MachineShape shape = MachineShape.load(model);
        Map<String, RackBake.Sprite> atlas = readAtlas(model);
        int textures = panel.textures.length;
        int fixed = panel.part("static");
        float[][] perTexture = new float[textures][];
        TextureAtlasSprite[] sprites = new TextureAtlasSprite[textures];
        float[][] crops = new float[textures][];
        TextureAtlasSprite particle = null;
        for (int t = 0; t < textures; t++) {
            perTexture[t] = fixed < 0 ? new float[0] : panel.parts[fixed][t];
            if (perTexture[t].length == 0) continue;
            RackBake.Sprite sprite = atlas.get(panel.textureNames[t]);
            if (sprite == null) throw new IllegalStateException("Machine " + model + " has no sprite for its texture "
                    + panel.textureNames[t] + "; the machine models have to be exported again");
            sprites[t] = spriteGetter.apply(new Material(InventoryMenu.BLOCK_ATLAS, ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, sprite.sprite())));
            crops[t] = sprite.crop();
            if (particle == null) particle = sprites[t];
        }
        return new MachineBakedModel(model, shape, MachineBake.bin(perTexture, shape), sprites, crops, panel.emissive, particle);
    }

    private static Map<String, RackBake.Sprite> readAtlas(String model) {
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "panels/" + model + ".atlas");
        try (BufferedReader in = new BufferedReader(new InputStreamReader(Minecraft.getInstance().getResourceManager().open(file), StandardCharsets.UTF_8))) {
            return RackBake.parseAtlas(in.lines().toList());
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + file, e);
        }
    }
}
