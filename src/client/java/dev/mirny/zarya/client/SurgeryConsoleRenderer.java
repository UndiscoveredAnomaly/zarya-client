package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.mirny.zarya.block.DeskBlock;
import dev.mirny.zarya.block.SurgeryConsoleBE;
import dev.mirny.zarya.client.comms.SurgeryPages;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class SurgeryConsoleRenderer implements BlockEntityRenderer<SurgeryConsoleBE> {
    private static final String MODEL = "console_surgery";

    private final Font font;

    public SurgeryConsoleRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public AABB getRenderBoundingBox(SurgeryConsoleBE be) {
        return new AABB(be.getBlockPos()).inflate(Math.max(DeskBlock.WIDTH, DeskBlock.HEIGHT) + 1);
    }

    @Override
    public boolean shouldRenderOffScreen(SurgeryConsoleBE be) {
        return true;
    }

    @Override
    public void render(SurgeryConsoleBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        if (ViewCull.hidden(getRenderBoundingBox(be)) || be.getLevel() == null) return;
        PanelModel model = PanelModel.get(MODEL);
        if (model == null) return;
        int light = CommsConsoleRenderer.light(be.getLevel(), be);
        pose.pushPose();
        CommsConsoleRenderer.place(pose, be.getBlockState().getValue(DeskBlock.FACING));
        CommsConsoleRenderer.model(model, MODEL, pose, buffers, light);
        if (CommsConsoleRenderer.within(be)) {
            Matrix4f glass = new Matrix4f(pose.last().pose()).mul(CommsConsoleRenderer.glass());
            MonitorRenderer.Painter painter = new MonitorRenderer.Painter(glass, buffers, font);
            SurgeryPages.draw(painter, be.view());
            painter.flush();
        }
        pose.popPose();
    }
}
