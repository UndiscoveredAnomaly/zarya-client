package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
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

public record ConsoleGeometry(String model) implements IUnbakedGeometry<ConsoleGeometry> {
    public static final IGeometryLoader<ConsoleGeometry> LOADER = (json, context) ->
            new ConsoleGeometry(GsonHelper.getAsString(json, "model"));

    @Override
    public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter,
                           ModelState modelState, ItemOverrides overrides) {
        PanelModel panel = PanelModel.load(model);
        Map<String, RackBake.Sprite> atlas = readAtlas(model);
        int textures = panel.textures.length;
        int fixed = panel.part("static");
        float[][] perTexture = new float[textures][];
        TextureAtlasSprite[] sprites = new TextureAtlasSprite[textures];
        float[][] crops = new float[textures][];
        TextureAtlasSprite particle = null;
        for (int t = 0; t < textures; t++) {
            RackBake.Sprite sprite = atlas.get(panel.textureNames[t]);
            perTexture[t] = sprite == null || fixed < 0 ? new float[0] : panel.parts[fixed][t];
            if (sprite == null) continue;
            sprites[t] = spriteGetter.apply(new Material(InventoryMenu.BLOCK_ATLAS, ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, sprite.sprite())));
            crops[t] = sprite.crop();
            if (particle == null || panel.textureNames[t].equals("steel")) particle = sprites[t];
        }
        return new ConsoleBakedModel(perTexture, sprites, crops, panel.emissive, particle, panel);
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
