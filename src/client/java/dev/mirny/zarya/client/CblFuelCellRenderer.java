package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.block.CblFuelCellBE;
import dev.mirny.zarya.block.CblFuelCellBlock;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import dev.mirny.zarya.common.CellType;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CblFuelCellRenderer implements BlockEntityRenderer<CblFuelCellBE> {
    public CblFuelCellRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CblFuelCellBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        Level level = be.getLevel();
        BlockState state = be.getBlockState();
        if (level == null || !(state.getBlock() instanceof CblFuelCellBlock)) return;
        PanelModel model = PanelModel.get(state.getValue(CblFuelCellBlock.FALL) ? "cbl_fuel_cell_fall" : "cbl_fuel_cell_rise");
        if (model == null) return;
        Direction facing = state.getValue(CblFuelCellBlock.FACING);
        Snapshot snapshot = ClientState.get();
        int port = ((CblFuelCellBlock) state.getBlock()).port();
        boolean open = snapshot.portOpen(port);
        int cell = snapshot.portCell(port);
        boolean[] show = new boolean[model.partNames.length];
        java.util.Arrays.fill(show, true);
        setShown(model, show, "hatch_panel", !open);
        for (CellType type : CellType.values()) {
            setShown(model, show, "fuel_cell_" + type.name().toLowerCase(Locale.ROOT), open && cell == type.ordinal());
        }
        int light = LevelRenderer.getLightColor(level, be.getBlockPos().relative(facing));

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - facing.toYRot()));
        pose.translate(-0.5, -0.5, -0.5);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        for (int t = 0; t < model.textures.length; t++) {
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            int quadLight = model.emissive[t] ? LightTexture.FULL_BRIGHT : light;
            for (int p = 0; p < model.partNames.length; p++) {
                if (!show[p]) continue;
                PanelRenderer.write(vc, pose.last(), model.parts[p][t], 0, 0, 0, null, 0, 0, quadLight, 0xFFFFFFFF);
            }
        }
        pose.popPose();
    }

    private static void setShown(PanelModel model, boolean[] show, String part, boolean on) {
        int p = model.part(part);
        if (p >= 0) show[p] = on;
    }
}
