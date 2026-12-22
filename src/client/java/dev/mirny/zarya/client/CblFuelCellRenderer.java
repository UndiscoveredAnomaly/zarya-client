package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.block.CblFuelCellBE;
import dev.mirny.zarya.block.CblFuelCellBlock;
import dev.mirny.zarya.block.MountMotion;
import dev.mirny.zarya.common.CellType;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class CblFuelCellRenderer implements BlockEntityRenderer<CblFuelCellBE> {
    static final float HINGE_Y = 8.0F;
    static final float HINGE_Z = -0.4F;
    private static final float FOLD_PER_TICK = 0.1F;

    public CblFuelCellRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public AABB getRenderBoundingBox(CblFuelCellBE be) {
        return new AABB(be.getBlockPos()).inflate(1);
    }

    @Override
    public void render(CblFuelCellBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        Level level = be.getLevel();
        BlockState state = be.getBlockState();
        if (level == null || !(state.getBlock() instanceof CblFuelCellBlock block)) return;
        PanelModel model = PanelModel.get("fuel_port");
        if (model == null) return;
        Direction facing = state.getValue(CblFuelCellBlock.FACING);
        Snapshot snapshot = ClientState.get();
        int port = block.port();
        int cell = snapshot.portCell(port);
        double now = AnimClock.ticks(level.getGameTime(), partialTick);
        if (be.shownCell == -2) be.shownCell = cell;
        if (cell != be.shownCell) {
            if (be.shownCell < 0 && cell >= 0) be.slideStart = now;
            be.shownCell = cell;
        }
        float pull = MountMotion.pull(be.pullStart, now);
        float slide = MountMotion.slideIn(be.slideStart, now);
        float target = snapshot.portOpen(port) ? 0 : 1;
        if (be.fold < 0) be.fold = target;
        float dt = MountDraw.step(now, be.animTime);
        be.animTime = now;
        be.fold = target > be.fold ? Math.min(target, be.fold + FOLD_PER_TICK * dt) : Math.max(target, be.fold - FOLD_PER_TICK * dt);
        int light = LevelRenderer.getLightColor(level, be.getBlockPos().relative(facing));

        pose.pushPose();
        MountDraw.face(pose, facing);
        MountDraw.part(model, "static", pose, buffers, light);
        if (cell >= 0 && cell < CellType.values().length && pull < 1) {
            pose.translate(0, 0, MountMotion.offset(pull, slide));
            MountDraw.part(model, "cell_" + CellType.values()[cell].name().toLowerCase(Locale.ROOT), pose, buffers, light);
            MountDraw.hinged(model, pose, buffers, light, HINGE_Y, HINGE_Z, 90 * MountDraw.smooth(be.fold));
        }
        pose.popPose();
    }
}
