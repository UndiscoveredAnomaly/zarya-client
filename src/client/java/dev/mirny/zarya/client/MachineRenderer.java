package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.block.CommsServerBlock;
import dev.mirny.zarya.block.MachineBE;
import dev.mirny.zarya.block.MachineBlock;
import dev.mirny.zarya.block.MachineKind;
import dev.mirny.zarya.block.MachineShape;
import dev.mirny.zarya.common.Slide;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MachineRenderer implements BlockEntityRenderer<MachineBE> {
    private static final int MIN_BLOCK_LIGHT = 9;
    private static final double DETAIL_RANGE = 40;
    private static final double LATCH_TRAVEL = 1.2;
    private static final double DOOR_SPEED = 0.18;
    private static final double FAN_SPEED = 37;
    private static final float MODULE_SLIDE = 8;

    public MachineRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public AABB getRenderBoundingBox(MachineBE be) {
        MachineShape shape = be.kind().shape();
        return new AABB(be.getBlockPos()).inflate(Math.max(shape.width, shape.depth), shape.height, Math.max(shape.width, shape.depth));
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    private static boolean door(String part) {
        return part.startsWith("door_") || part.startsWith("cabinet_door") || part.equals("maintenance_panel")
                || part.equals("pipe_good") || part.equals("pipe_cracked") || part.startsWith("casing_");
    }

    @Override
    public void render(MachineBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        MachineKind kind = be.kind();
        PanelModel model = PanelModel.get(kind.model);
        if (model == null) return;
        MachineShape shape = kind.shape();
        int quarter = MachineBlock.quarter(be.getBlockState());
        BlockPos anchor = be.getBlockPos();
        double now = AnimClock.ticks(level.getGameTime(), partialTick);
        double step = Double.isNaN(be.spinAt) ? 0 : Math.max(0, Math.min(now - be.spinAt, 10));
        boolean first = Double.isNaN(be.spinAt);
        be.spinAt = now;
        if (be.running()) be.spin = (be.spin + step * FAN_SPEED) % 360;
        String[] doors = kind == MachineKind.TRANSFORMER ? new String[]{"cabinet_door"} : new String[]{"door_controls", "door_engine"};
        for (int i = 0; i < doors.length; i++) {
            double target = be.open(doors[i]) ? 1 : 0;
            be.shownDoor[i] = first ? target : be.shownDoor[i] + (target - be.shownDoor[i]) * (1 - Math.exp(-step * DOOR_SPEED));
        }

        Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double[] middle = shape.toWorld(shape.width * 8, shape.height * 8, shape.depth * 8, quarter);
        double distance = eye.distanceTo(new Vec3(anchor.getX() + middle[0], anchor.getY() + middle[1], anchor.getZ() + middle[2]));
        boolean detail = distance <= DETAIL_RANGE;

        String channel = be.getBlockState().getBlock() instanceof CommsServerBlock c ? c.channel().name().toLowerCase(Locale.ROOT) : null;

        float eased = be.slide() == 0 ? 0 : Slide.eased(now - be.slideStart());
        float module = be.slide() == 0 ? 0 : -MODULE_SLIDE * (be.slide() > 0 ? eased : 1 - eased);
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(quarter * 90F));
        pose.translate(-(shape.anchorI * 16 + 8) / 16F, 0, -(shape.anchorK * 16 + 8) / 16F);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        int glass = model.part("cabinet_door_glass");
        Labels.draw(kind.model, "static", pose.last(), buffers, light(level, anchor, shape, quarter, "static"));
        boolean nuke = kind == MachineKind.SELF_DESTRUCT;
        for (int p = 0; p < model.partNames.length; p++) {
            String part = model.partNames[p];
            if (p == glass || part.equals("static") || be.hidden(part) || !detail && !door(part) && !part.equals("status_light")
                    || covered(be, kind, part) || nuke && NukeRender.hidden(part)) continue;
            draw(be, model, p, pose, buffers, light(level, anchor, shape, quarter, part), channel, module);
        }
        if (nuke && detail) NukeRender.screen(pose, buffers);
        if (glass >= 0 && !be.hidden("cabinet_door_glass")) {
            draw(be, model, glass, pose, buffers, light(level, anchor, shape, quarter, "cabinet_door_glass"), channel, module);
        }
        pose.popPose();
    }

    private static boolean covered(MachineBE be, MachineKind kind, String part) {
        String cover = MachineCovers.over(kind.model, part);
        if (cover == null) return false;
        if (cover.equals(MachineCovers.PANEL)) return !be.hidden(cover);
        int door = cover.equals(MachineCovers.CONTROLS_DOOR) ? 0 : 1;
        return !be.open(cover) && be.shownDoor[door] < 0.001;
    }

    private static int light(Level level, BlockPos anchor, MachineShape shape, int quarter, String part) {
        double[] box = shape.part(part);
        BlockPos at = anchor;
        if (box != null) {
            double[] w = shape.toWorld((box[0] + box[3]) / 2, (box[1] + box[4]) / 2, (box[2] + box[5]) / 2, quarter);
            at = BlockPos.containing(anchor.getX() + w[0], anchor.getY() + w[1], anchor.getZ() + w[2]);
        }
        int packed = LevelRenderer.getLightColor(level, at);
        return LightTexture.pack(Math.max(LightTexture.block(packed), MIN_BLOCK_LIGHT), LightTexture.sky(packed));
    }

    private static void draw(MachineBE be, PanelModel model, int p, PoseStack pose, MultiBufferSource buffers, int light, String channel, float module) {
        String part = model.partNames[p];
        double[] pivot = be.kind().shape().pivot(part);
        boolean nuke = be.kind() == MachineKind.SELF_DESTRUCT;
        int glow = nuke ? NukeRender.glow(part) : 0;
        pose.pushPose();
        if (nuke) NukeRender.move(pose, pivot, part);
        else if (part.equals("door_controls")) swing(pose, pivot, -115 * be.shownDoor[0]);
        else if (part.equals("door_engine")) swing(pose, pivot, -115 * be.shownDoor[1]);
        else if (part.startsWith("cabinet_door")) swing(pose, be.kind().shape().pivot("cabinet_door"), 115 * be.shownDoor[0]);
        else if (part.startsWith("contact_module")) pose.translate(0, 0, module);
        else if (part.startsWith("fan_")) swing(pose, pivot, be.spin);
        else if (part.equals("disk_latch_left") && be.open(part)) pose.translate(LATCH_TRAVEL, 0, 0);
        else if (part.equals("disk_latch_right") && be.open(part)) pose.translate(-LATCH_TRAVEL, 0, 0);
        boolean translucent = part.equals("cabinet_door_glass");
        for (int t = 0; t < model.textures.length; t++) {
            float[] quads = model.parts[p][t];
            if (quads.length == 0) continue;
            if (glow != 0 && model.textureNames[t].equals("lamps")) {
                PanelRenderer.write(buffers.getBuffer(ZaryaRenderTypes.glass()), pose.last(), quads, 0, 0, 0, null, 0, 0, LightTexture.FULL_BRIGHT, glow);
                if (NukeRender.shines(glow)) Glow.submit(pose.last().pose(), quads, glow);
                continue;
            }
            ResourceLocation texture = texture(model, t, channel);
            VertexConsumer vc = buffers.getBuffer(translucent ? RenderType.entityTranslucent(texture) : RenderType.entityCutoutNoCull(texture));
            boolean lit = model.emissive[t] || part.equals("channel") && be.running();
            PanelRenderer.write(vc, pose.last(), quads, 0, 0, 0, null, 0, 0, lit ? LightTexture.FULL_BRIGHT : light);
        }
        Labels.draw(be.kind().model, part, pose.last(), buffers, light);
        if (channel != null && part.equals("channel")) {
            Labels.draw(be.kind().model, "name_" + channel, pose.last(), buffers, be.running() ? LightTexture.FULL_BRIGHT : light);
        }
        pose.popPose();
    }

    static ResourceLocation texture(PanelModel model, int t, String channel) {
        String name = model.textureNames[t];
        if (channel != null && (name.startsWith("channel_") || name.startsWith("name_"))) {
            String stem = name.startsWith("channel_") ? "channel_" : "name_";
            return ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "textures/panel/comms_server/" + stem + channel + ".png");
        }
        return model.textures[t];
    }

    private static void swing(PoseStack pose, double[] pivot, double degrees) {
        if (pivot == null) return;
        pose.translate(pivot[0], pivot[1], pivot[2]);
        pose.mulPose(Axis.YP.rotationDegrees((float) degrees));
        pose.translate(-pivot[0], -pivot[1], -pivot[2]);
    }
}
