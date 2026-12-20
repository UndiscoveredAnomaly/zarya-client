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
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Pose;

public final class SleeperRenderer extends LivingEntityRenderer<SleeperEntity, PlayerModel<SleeperEntity>> {
    private static final Map<SleeperEntity, SleeperDouble> DOUBLES = new WeakHashMap<>();

    public SleeperRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.4F);
    }

    @Override
    public void render(SleeperEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int light) {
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
            stand.setXRot(0F);
            stand.xRotO = 0F;
            stand.yBodyRot = entity.yBodyRot;
            stand.yBodyRotO = entity.yBodyRotO;
            stand.yHeadRot = entity.yHeadRot;
            stand.yHeadRotO = entity.yHeadRotO;
            stand.tickCount = entity.tickCount;
            stand.setPose(Pose.SLEEPING);
            Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(stand).render(stand, yaw, partialTick, poseStack, buffer, light);
            return;
        }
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
    protected boolean shouldShowName(SleeperEntity entity) {
        return false;
    }
}
