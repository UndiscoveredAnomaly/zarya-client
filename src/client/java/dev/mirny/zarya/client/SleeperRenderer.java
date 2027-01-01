package dev.mirny.zarya.client;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.mirny.zarya.client.model.CpmBridge;
import dev.mirny.zarya.client.model.FiguraBridge;
import dev.mirny.zarya.client.model.FiguraSupport;
import dev.mirny.zarya.common.ModelKind;
import dev.mirny.zarya.entity.SleeperEntity;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;

public final class SleeperRenderer extends LivingEntityRenderer<SleeperEntity, PlayerModel<SleeperEntity>> {
    private static final double BACK = 0.06;
    private static final float POD_HEAD = 18;
    private static final float PLAYER_SCALE = 0.9375F;
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
    private static final Map<SleeperEntity, SleeperDouble> DOUBLES = new WeakHashMap<>();

    public SleeperRenderer(EntityRendererProvider.Context context) {
        super(context, new SleeperModel(context.bakeLayer(ModelLayers.PLAYER)), 0.4F);
        addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
    }

    @Override
    public void render(SleeperEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int light) {
        if (dev.mirny.zarya.entity.BedSeatEntity.hidden(entity)) return;
        boolean slumped = entity.slumped() && !entity.inPod();
        float down = entity.inPod() ? POD_HEAD : slumped ? SleeperModel.HEAD_DOWN + SleeperModel.breath(entity, partialTick) : 0;
        poseStack.pushPose();
        if (slumped) {
            double rad = Math.toRadians(entity.yBodyRot);
            poseStack.translate(Math.sin(rad) * BACK, 0, -Math.cos(rad) * BACK);
        }
        body(entity, down, yaw, partialTick, poseStack, buffer, light);
        poseStack.popPose();
        if (!entity.dead() && !entity.inPod()) SleepZs.draw(entity, partialTick, poseStack, buffer);
    }

    private void body(SleeperEntity entity, float down, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int light) {
        UUID owner = entity.owner().orElse(null);
        String hash = entity.modelHash();
        if (owner != null && !hash.isEmpty() && Minecraft.getInstance().level != null && modelReady(entity, owner, hash)) {
            SleeperDouble stand = DOUBLES.computeIfAbsent(entity, e -> new SleeperDouble(Minecraft.getInstance().level, new GameProfile(owner, entity.ownerName())));
            stand.setPos(entity.getX(), entity.getY(), entity.getZ());
            stand.xo = entity.xo;
            stand.yo = entity.yo;
            stand.zo = entity.zo;
            stand.setYRot(entity.getYRot());
            stand.yRotO = entity.yRotO;
            stand.setXRot(down);
            stand.xRotO = down;
            stand.yBodyRot = entity.yBodyRot;
            stand.yBodyRotO = entity.yBodyRotO;
            stand.yHeadRot = entity.yHeadRot;
            stand.yHeadRotO = entity.yHeadRotO;
            stand.tickCount = entity.tickCount;
            stand.setPose(entity.inPod() ? Pose.STANDING : entity.getPose());
            for (EquipmentSlot slot : ARMOR) stand.setItemSlot(slot, entity.getItemBySlot(slot));
            Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(stand).render(stand, yaw, partialTick, poseStack, buffer, light);
            return;
        }
        entity.setXRot(down);
        entity.xRotO = down;
        super.render(entity, yaw, partialTick, poseStack, buffer, light);
    }

    private static boolean modelReady(SleeperEntity entity, UUID owner, String hash) {
        ModelKind kind = ModelKind.fromId(entity.modelKind());
        if (kind == ModelKind.CPM) return CpmBridge.sleeperReady(owner, entity.ownerName(), hash);
        if (kind == ModelKind.FIGURA && FiguraSupport.present()) return FiguraBridge.sleeperReady(owner, hash);
        return false;
    }

    @Override
    public ResourceLocation getTextureLocation(SleeperEntity entity) {
        UUID id = entity.owner().orElse(UUID.randomUUID());
        return Minecraft.getInstance().getSkinManager().getInsecureSkin(new GameProfile(id, entity.ownerName())).texture();
    }

    @Override
    protected void scale(SleeperEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(PLAYER_SCALE, PLAYER_SCALE, PLAYER_SCALE);
    }

    @Override
    protected boolean shouldShowName(SleeperEntity entity) {
        return false;
    }
}
