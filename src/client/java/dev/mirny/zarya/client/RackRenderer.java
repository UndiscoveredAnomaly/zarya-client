package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.block.RackBE;
import dev.mirny.zarya.block.RackBlock;
import dev.mirny.zarya.block.RackKind;
import dev.mirny.zarya.client.monitor.RackScreen;
import dev.mirny.zarya.panel.PanelLive;
import dev.mirny.zarya.common.Snapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class RackRenderer implements BlockEntityRenderer<RackBE> {
    private static final int MIN_BLOCK_LIGHT = 9;
    private static final double LAMP_RANGE = 48;

    private static final float GLASS_LEFT = 14.1F;
    private static final float GLASS_TOP = 23.45F;
    private static final float GLASS_Z = 0.22F;
    private static final float GLASS_WIDTH = 12.2F;
    private static final float UNIT = GLASS_WIDTH / RackScreen.W;

    private final Font font;

    public RackRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public AABB getRenderBoundingBox(RackBE be) {
        BlockPos pos = be.getBlockPos();
        return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 2, pos.getZ() + 1);
    }

    private static int light(Level level, BlockPos pos) {
        int packed = LevelRenderer.getLightColor(level, pos.above());
        return LightTexture.pack(Math.max(LightTexture.block(packed), MIN_BLOCK_LIGHT), LightTexture.sky(packed));
    }

    private static void work(RackBE rack, RackOverlay overlay, Snapshot snapshot, double seconds, long pos) {
        long tick = rack.getLevel().getGameTime();
        if (rack.litTick == tick) return;
        rack.litTick = tick;
        int lamps = overlay.lampId.length;
        if (rack.lit.length < lamps) rack.lit = new int[lamps];
        double elapsed = ClientState.sinceSnapshot();
        double beat = seconds + RackFire.unit(pos, 30) * 97;
        int count = 0;
        for (int i = 0; i < lamps; i++) {
            if (PanelLive.lamp(overlay.lampId[i], snapshot, elapsed, beat)) rack.lit[count++] = i;
        }
        rack.litCount = count;
    }

    @Override
    public void render(RackBE rack, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlayLight) {
        Level level = rack.getLevel();
        if (level == null) return;
        RackKind kind = rack.kind();
        RackOverlay overlay = RackOverlay.of(kind.model());
        if (overlay == null) return;
        BlockPos blockPos = rack.getBlockPos();
        long pos = blockPos.asLong();
        Snapshot snapshot = ClientState.get();
        double seconds = AnimClock.seconds(level.getGameTime(), partialTick);
        boolean working = !kind.burning() || RackFire.lightsOn(pos, RackFire.sinceP3(snapshot, ClientState.p4Clock()), seconds);
        boolean lamps = working && withinRange(blockPos);
        boolean covers = !working && overlay.coverPart.length > 0;
        boolean labels = Labels.has(kind.model()) && !ViewCull.hidden(getRenderBoundingBox(rack));
        if (!lamps && !covers && !labels && !kind.screen()) return;
        if (lamps) work(rack, overlay, snapshot, seconds, pos);

        Direction facing = rack.getBlockState().getValue(RackBlock.FACING);
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - facing.toYRot()));
        pose.translate(-0.5, -0.5, -0.5);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        PanelModel model = overlay.model;

        if (lamps && rack.litCount > 0) {
            VertexConsumer vc = buffers.getBuffer(ZaryaRenderTypes.rackLamps(model.textures[overlay.lampsTexture]));
            for (int n = 0; n < rack.litCount; n++) {
                int i = rack.lit[n];
                PanelRenderer.write(vc, pose.last(), model.parts[overlay.lampPart[i]][overlay.lampsTexture], 0, 0, 0, null,
                        overlay.du[i], overlay.dv[i], LightTexture.FULL_BRIGHT);
            }
        }

        if (covers) {
            int light = light(level, blockPos);
            for (int t = 0; t < model.textures.length; t++) {
                VertexConsumer vc = null;
                for (int part : overlay.coverPart) {
                    float[] quads = model.parts[part][t];
                    if (quads.length == 0) continue;
                    if (vc == null) vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
                    PanelRenderer.write(vc, pose.last(), quads, 0, 0, 0, null, 0, 0, model.emissive[t] ? LightTexture.FULL_BRIGHT : light);
                }
            }
        }

        if (labels) Labels.draw(kind.model(), "static", pose.last(), buffers, light(level, blockPos));

        if (kind.screen()) {
            Matrix4f plane = new Matrix4f(
                    -UNIT, 0, 0, 0,
                    0, -UNIT, 0, 0,
                    0, 0, -UNIT, 0,
                    GLASS_LEFT, GLASS_TOP, GLASS_Z, 1);
            MonitorRenderer.Painter painter = new MonitorRenderer.Painter(new Matrix4f(pose.last().pose()).mul(plane), buffers, font);
            if (NukeClient.takesOver(snapshot)) NukeClient.takeOver(painter, RackScreen.W, RackScreen.H);
            else RackScreen.draw(painter, snapshot, AnimClock.screenSeconds(level.getGameTime(), partialTick), ClientState.bootAge(), ClientState.bsodAge(), pos);
            painter.flush();
        }
        pose.popPose();
    }

    private static boolean withinRange(BlockPos pos) {
        Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double dx = pos.getX() + 0.5 - eye.x;
        double dy = pos.getY() + 1.0 - eye.y;
        double dz = pos.getZ() + 0.5 - eye.z;
        return dx * dx + dy * dy + dz * dz <= LAMP_RANGE * LAMP_RANGE;
    }
}
