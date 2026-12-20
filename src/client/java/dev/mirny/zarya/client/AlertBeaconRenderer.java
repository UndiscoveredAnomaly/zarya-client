package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.block.AlertBeaconBE;
import dev.mirny.zarya.block.AlertBeaconBlock;
import dev.mirny.zarya.common.AlertCode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class AlertBeaconRenderer implements BlockEntityRenderer<AlertBeaconBE> {
    private static final String MODEL = "alert_beacon";
    private static final int MIN_BLOCK_LIGHT = 9;
    private static final int LENS_OFF = 0xC8D0D8;
    private static final float LENS_OFF_ALPHA = 0.5F;
    private static final float LENS_LIT_ALPHA = 0.9F;
    private static final float BLOOM_LENS = 0.5F;
    private static final float BLOOM_LAMP = 0.7F;
    private static final float CENTER = 8F;

    public AlertBeaconRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public AABB getRenderBoundingBox(AlertBeaconBE be) {
        return new AABB(be.getBlockPos()).inflate(BeaconLightMath.RADIUS + 1);
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public void render(AlertBeaconBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int packedLight, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        PanelModel model = PanelModel.get(MODEL);
        if (model == null) return;
        Direction facing = be.getBlockState().getValue(AlertBeaconBlock.FACING);
        AlertCode code = ClientState.get().alertCode();
        if (be.getBlockState().getBlock() instanceof dev.mirny.zarya.block.CyclotronBeaconBlock) code = CyclotronLook.beacon(code, CyclotronState.get());
        double time = (level.getGameTime() + partialTick) / 20.0;
        double phase = BeaconLook.unit(be.getBlockPos().asLong()) * 360;
        Quaternionf turn = rotation(facing);
        BeaconLook.Frame frame = BeaconLook.frame(code, time, phase, viewAngle(be, turn));
        int light = LightTexture.pack(Math.max(LightTexture.block(packedLight), MIN_BLOCK_LIGHT), LightTexture.sky(packedLight));
        int rgb = code.beaconRgb(time);
        double outset = be.getBlockState().getBlock() instanceof AlertBeaconBlock block ? block.outset() : 0;
        BeaconLights.submit(be.getBlockPos(), turn, outset, frame, rgb);
        float seen = seenFromCamera(be, turn, outset);

        int statics = model.part("static");
        int rotor = model.part("rotor");
        int lamp = model.part("lamp");
        int lens = model.part("lens");
        int lensTexture = BeaconLook.textureIndex(model.textureNames, "lens");

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(turn);
        pose.translate(0, outset, 0);
        pose.translate(-0.5, -0.5, -0.5);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        PoseStack.Pose base = pose.last();

        pose.pushPose();
        pose.translate(CENTER, 0, CENTER);
        pose.mulPose(Axis.YP.rotationDegrees(frame.angle()));
        pose.translate(-CENTER, 0, -CENTER);
        PoseStack.Pose spun = pose.last();
        pose.popPose();

        int lampTint = argb(rgb, 1F, frame.level());
        for (int t = 0; t < model.textures.length; t++) {
            if (t == lensTexture) continue;
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            int quadLight = model.emissive[t] ? LightTexture.FULL_BRIGHT : light;
            PanelRenderer.write(vc, base, model.parts[statics][t], 0, 0, 0, null, 0, 0, quadLight);
            PanelRenderer.write(vc, spun, model.parts[rotor][t], 0, 0, 0, null, 0, 0, quadLight);
            PanelRenderer.write(vc, spun, model.parts[lamp][t], 0, 0, 0, null, 0, 0, quadLight, lampTint);
        }

        if (lensTexture >= 0) {
            float lit = frame.lens();
            int color = blend(LENS_OFF, rgb, lit);
            float alpha = LENS_OFF_ALPHA + (LENS_LIT_ALPHA - LENS_OFF_ALPHA) * lit;
            int quadLight = lit > 0.05F ? LightTexture.FULL_BRIGHT : light;
            VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(model.textures[lensTexture]));
            PanelRenderer.write(vc, base, model.parts[lens][lensTexture], 0, 0, 0, null, 0, 0, quadLight, argb(color, alpha, 1F));
            if (lit * seen > 0.01F) Glow.submit(base.pose(), model.parts[lens][lensTexture], argb(rgb, BLOOM_LENS * lit * seen, 1F));
        }
        if (frame.level() * seen > 0.01F) {
            for (int t = 0; t < model.textures.length; t++) {
                Glow.submit(spun.pose(), model.parts[lamp][t], argb(rgb, BLOOM_LAMP * frame.level() * seen, 1F));
            }
        }
        pose.popPose();
    }

    private static float seenFromCamera(AlertBeaconBE be, Quaternionf turn, double outset) {
        Vector3f axis = turn.transform(new Vector3f(0, 1, 0));
        Vector3f u = turn.transform(new Vector3f(1, 0, 0));
        Vector3f v = turn.transform(new Vector3f(0, 0, 1));
        double reach = BeaconLights.LAMP_OFFSET + outset;
        Vec3 lamp = new Vec3(be.getBlockPos().getX() + 0.5 + axis.x * reach, be.getBlockPos().getY() + 0.5 + axis.y * reach,
                be.getBlockPos().getZ() + 0.5 + axis.z * reach);
        return BeaconVisibility.visible(be.getLevel(), be.getBlockPos(), lamp, new Vec3(u.x, u.y, u.z), new Vec3(v.x, v.y, v.z));
    }

    private static double viewAngle(AlertBeaconBE be, Quaternionf turn) {
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vector3f rel = new Vector3f(
                (float) (camera.x - (be.getBlockPos().getX() + 0.5)),
                (float) (camera.y - (be.getBlockPos().getY() + 0.5)),
                (float) (camera.z - (be.getBlockPos().getZ() + 0.5)));
        new Quaternionf(turn).conjugate().transform(rel);
        return BeaconLook.viewAngle(rel.x, rel.z);
    }

    private static Quaternionf rotation(Direction facing) {
        return switch (facing) {
            case DOWN -> Axis.XP.rotationDegrees(180);
            case NORTH -> Axis.XP.rotationDegrees(-90);
            case SOUTH -> Axis.XP.rotationDegrees(90);
            case EAST -> Axis.ZP.rotationDegrees(-90);
            case WEST -> Axis.ZP.rotationDegrees(90);
            default -> new Quaternionf();
        };
    }

    private static int blend(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return r << 16 | g << 8 | bl;
    }

    private static int argb(int rgb, float alpha, float scale) {
        int a = Math.round(Math.max(0, Math.min(1, alpha)) * 255);
        int r = Math.round(Math.min(255, ((rgb >> 16) & 0xFF) * scale));
        int g = Math.round(Math.min(255, ((rgb >> 8) & 0xFF) * scale));
        int b = Math.round(Math.min(255, (rgb & 0xFF) * scale));
        return a << 24 | r << 16 | g << 8 | b;
    }
}
