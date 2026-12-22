package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.mirny.zarya.block.CyclotronMountBE;
import dev.mirny.zarya.block.CyclotronMountBlock;
import dev.mirny.zarya.block.CyclotronMountLook;
import dev.mirny.zarya.block.MountMotion;
import dev.mirny.zarya.common.CyclotronView;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class CyclotronMountRenderer implements BlockEntityRenderer<CyclotronMountBE> {
    static final float HINGE_Y = 4.5F;
    static final float HINGE_Z = -0.4F;
    private static final float STEPS_PER_TICK = 0.1F;
    private static final float FOLD_PER_TICK = 0.1F;

    public CyclotronMountRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public AABB getRenderBoundingBox(CyclotronMountBE be) {
        return new AABB(be.getBlockPos()).inflate(1);
    }

    @Override
    public void render(CyclotronMountBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        Level level = be.getLevel();
        BlockState state = be.getBlockState();
        if (level == null || !(state.getBlock() instanceof CyclotronMountBlock block)) return;
        PanelModel model = PanelModel.get("cyclotron_mount");
        if (model == null) return;
        Direction facing = state.getValue(CyclotronMountBlock.FACING);
        CyclotronView view = CyclotronState.get();
        int index = block.index();
        int cell = view.mount(index);
        double now = AnimClock.ticks(level.getGameTime(), partialTick);
        if (be.shownCell == -2) be.shownCell = cell;
        if (cell != be.shownCell) {
            if (be.shownCell < 0 && cell >= 0) be.slideStart = now;
            be.shownCell = cell;
        }
        float pull = MountMotion.pull(be.pullStart, now);
        float slideIn = MountMotion.slideIn(be.slideStart, now);
        float dt = MountDraw.step(now, be.animTime);
        be.animTime = now;
        float shut = CyclotronMountLook.shut(view) ? CyclotronMountLook.STEPS : 0;
        if (be.progress < 0) be.progress = shut;
        be.progress = shut > be.progress ? Math.min(shut, be.progress + STEPS_PER_TICK * dt) : Math.max(shut, be.progress - STEPS_PER_TICK * dt);
        float foldTarget = view.mountLocked(index) ? 1 : 0;
        if (be.fold < 0) be.fold = foldTarget;
        be.fold = foldTarget > be.fold ? Math.min(foldTarget, be.fold + FOLD_PER_TICK * dt) : Math.max(foldTarget, be.fold - FOLD_PER_TICK * dt);
        float deeper = CyclotronMountLook.SLIDE * MountDraw.smooth(CyclotronMountLook.slide(be.progress));
        float door = MountDraw.smooth(CyclotronMountLook.door(be.progress));
        int light = LevelRenderer.getLightColor(level, be.getBlockPos().relative(facing));

        pose.pushPose();
        MountDraw.face(pose, facing);
        MountDraw.part(model, "static", pose, buffers, light);
        pose.pushPose();
        pose.translate(0, CyclotronMountLook.DOOR_LIFT * (1 - door), 0);
        MountDraw.part(model, "door", pose, buffers, light);
        pose.popPose();
        String part = CyclotronMountLook.cellPart(view, index);
        if (part != null && pull < 1) {
            pose.translate(0, 0, deeper + MountMotion.offset(pull, slideIn));
            MountDraw.part(model, part, pose, buffers, light);
            MountDraw.hinged(model, pose, buffers, light, HINGE_Y, HINGE_Z, 90 * MountDraw.smooth(be.fold));
        }
        pose.popPose();
    }
}
