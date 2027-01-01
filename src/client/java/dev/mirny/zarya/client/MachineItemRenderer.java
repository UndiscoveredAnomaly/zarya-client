package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.block.CommsServerBlock;
import dev.mirny.zarya.block.CyclotronRepairBlock;
import dev.mirny.zarya.block.MachineBlock;
import dev.mirny.zarya.common.CyclotronParts;
import dev.mirny.zarya.common.RepairPart;
import dev.mirny.zarya.item.RepairPartItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class MachineItemRenderer extends BlockEntityWithoutLevelRenderer {
    private record Look(String model, List<String> parts, String channel) {
    }

    private final Map<Look, float[]> bounds = new HashMap<>();

    public MachineItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    private static boolean broken(String part) {
        return part.endsWith("_cut") || part.endsWith("_stub") || part.endsWith("_burnt") || part.equals("bearing_seized")
                || part.equals("casing_cracked") || part.equals("pipe_cracked") || part.equals("maintenance_panel_on_floor") || part.equals("service_bay") || part.equals("body_bag")
                || part.equals("scorch_marks") || part.equals("plate_hot") || part.startsWith("beaker_") && !part.equals("beaker_vat") || part.startsWith("light_") || part.startsWith("vial") || part.startsWith("tray_");
    }

    private static Look look(ItemStack stack) {
        if (stack.getItem() instanceof dev.mirny.zarya.item.NukeDiskItem) return new Look("nuke_disk", null, null);
        dev.mirny.zarya.common.MedicalSupply supply = dev.mirny.zarya.item.MedicalItem.of(stack);
        if (supply != null) return new Look(OrganModels.MODEL, List.of(supply.id()), null);
        if (stack.is(ZaryaMod.STRETCHER_ITEM.get())) return new Look("stretcher", null, null);
        for (var spare : List.of(ZaryaMod.FUEL_LINE_SECTION.get(), ZaryaMod.CYCLOTRON_PART_ITEMS.get(CyclotronParts.Kind.PIPE).get(),
                ZaryaMod.CYCLOTRON_PART_ITEMS.get(CyclotronParts.Kind.JUNCTION).get())) {
            if (stack.is(spare)) return new Look("spare_parts", List.of(BuiltInRegistries.ITEM.getKey(spare).getPath()), null);
        }
        if (stack.getItem() instanceof RepairPartItem item) {
            RepairPart part = item.part();
            return switch (part) {
                case AIR_FILTER -> new Look("generator", List.of("air_filter"), null);
                case OIL_FILTER -> new Look("generator", List.of("oil_filter_1"), null);
                case STARTER_MOTOR -> new Look("generator", List.of("starter_motor"), null);
                case TURBOCHARGER -> new Look("generator", List.of("turbocharger"), null);
                case CONTACT_MODULE -> new Look("transformer", List.of("contact_module"), null);
                case FUSE -> new Look("comms_server", List.of("fuses"), null);
            };
        }
        if (stack.is(ZaryaMod.CYCLOTRON_PART_ITEMS.get(CyclotronParts.Kind.RF_DRIVE).get())) return new Look("cyclotron_rf_drive", List.of("module"), null);
        if (stack.is(ZaryaMod.SPENT_TRANSFORMER_PART.get())) return new Look("transformer", List.of("contact_module_burnt"), null);
        if (stack.is(ZaryaMod.HOT_PLATE_BOARD.get())) return new Look("hot_plate", List.of("control_board"), null);
        if (stack.is(ZaryaMod.BURNT_HOT_PLATE_BOARD.get())) return new Look("hot_plate", List.of("control_board_burnt"), null);
        if (stack.is(ZaryaMod.SPENT_RF_DRIVE.get())) return new Look("cyclotron_rf_drive", List.of("module_burnt"), null);
        if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof CyclotronRepairBlock block) return new Look(block.model(), null, null);
        if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof MachineBlock block) {
            String channel = block instanceof CommsServerBlock c ? c.channel().name().toLowerCase(Locale.ROOT) : null;
            return new Look(block.kind().model, null, channel);
        }
        return new Look("comms_server", List.of("hard_disk"), null);
    }

    private static List<Integer> parts(PanelModel model, Look look) {
        List<Integer> out = new ArrayList<>();
        for (int p = 0; p < model.partNames.length; p++) {
            String name = model.partNames[p];
            if (look.parts == null ? !broken(name) && !name.equals("nuke_disk_inserted") : look.parts.contains(name)) out.add(p);
        }
        return out;
    }

    static float[] measure(PanelModel model, List<Integer> parts) {
        float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        for (int p : parts) {
            for (float[] data : model.parts[p]) {
                for (int q = 0; q + PanelModel.QUAD <= data.length; q += PanelModel.QUAD) {
                    for (int v = 0; v < 4; v++) {
                        for (int a = 0; a < 3; a++) {
                            box[a] = Math.min(box[a], data[q + v * 5 + a]);
                            box[a + 3] = Math.max(box[a + 3], data[q + v * 5 + a]);
                        }
                    }
                }
            }
        }
        return box;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay) {
        Look look = look(stack);
        PanelModel model = PanelModel.get(look.model);
        if (model == null) return;
        List<Integer> parts = parts(model, look);
        if (parts.isEmpty()) return;
        float[] box = bounds.computeIfAbsent(look, k -> measure(model, parts));
        float largest = Math.max(box[3] - box[0], Math.max(box[4] - box[1], box[5] - box[2]));
        float scale = 0.95F / largest;
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.scale(scale, scale, scale);
        pose.translate(-(box[0] + box[3]) / 2, -(box[1] + box[4]) / 2, -(box[2] + box[5]) / 2);
        for (int p : parts) {
            for (int t = 0; t < model.textures.length; t++) {
                float[] data = model.parts[p][t];
                if (data.length == 0) continue;
                ResourceLocation texture = MachineRenderer.texture(model, t, look.channel);
                VertexConsumer vc = buffers.getBuffer(model.textureNames[t].equals("glass_cryo") ? RenderType.entityTranslucent(texture) : RenderType.entityCutoutNoCull(texture));
                PanelRenderer.write(vc, pose.last(), data, 0, 0, 0, null, 0, 0, light);
            }
            String name = model.partNames[p];
            Labels.item(look.model, name, pose.last(), buffers, light);
            if (look.channel != null && name.equals("channel")) Labels.item(look.model, "name_" + look.channel, pose.last(), buffers, light);
        }
        pose.popPose();
    }
}
