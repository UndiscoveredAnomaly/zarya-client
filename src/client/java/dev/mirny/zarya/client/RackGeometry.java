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

public record RackGeometry(String model) implements IUnbakedGeometry<RackGeometry> {
    public static final IGeometryLoader<RackGeometry> LOADER = (json, context) -> new RackGeometry(GsonHelper.getAsString(json, "model"));

    @Override
    public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides) {
        PanelModel panel = PanelModel.load(model);
        Map<String, RackBake.Sprite> atlas = readAtlas(model);
        int textures = panel.textures.length;

        float[][] perTexture = new float[textures][];
        for (int t = 0; t < textures; t++) {
            int length = 0;
            for (int p = 0; p < panel.partNames.length; p++) {
                if (!panel.partNames[p].startsWith(RackBake.NOT_BAKED)) length += panel.parts[p][t].length;
            }
            float[] all = new float[length];
            int at = 0;
            for (int p = 0; p < panel.partNames.length; p++) {
                if (panel.partNames[p].startsWith(RackBake.NOT_BAKED)) continue;
                float[] quads = panel.parts[p][t];
                System.arraycopy(quads, 0, all, at, quads.length);
                at += quads.length;
            }
            perTexture[t] = all;
        }

        TextureAtlasSprite[] sprites = new TextureAtlasSprite[textures];
        float[][] crops = new float[textures][];
        for (int t = 0; t < textures; t++) {
            if (perTexture[t].length == 0) continue;
            RackBake.Sprite sprite = atlas.get(panel.textureNames[t]);
            if (sprite == null) throw new IllegalStateException("Rack " + model + " has no sprite for its texture " + panel.textureNames[t] + "; the rack models have to be baked again");
            sprites[t] = spriteGetter.apply(new Material(InventoryMenu.BLOCK_ATLAS, ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, sprite.sprite())));
            crops[t] = sprite.crop();
        }
        TextureAtlasSprite particle = null;
        for (int t = 0; t < textures && particle == null; t++) {
            if (panel.textureNames[t].equals("steel")) particle = sprites[t];
        }
        for (int t = 0; t < textures && particle == null; t++) particle = sprites[t];
        return new RackBakedModel(perTexture, sprites, crops, panel.emissive, particle);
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
