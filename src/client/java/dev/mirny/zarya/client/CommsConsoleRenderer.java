package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.block.CommsConsoleBE;
import dev.mirny.zarya.block.CommsConsoleBlock;
import dev.mirny.zarya.client.comms.CommsPages;
import dev.mirny.zarya.comms.CommsScreenState;
import dev.mirny.zarya.common.Snapshot;
import dev.mirny.zarya.common.chat.IntercomSlide;
import dev.mirny.zarya.item.IdCardItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class CommsConsoleRenderer implements BlockEntityRenderer<CommsConsoleBE> {
    private static final int MIN_BLOCK_LIGHT = 9;
    private static final double SCREEN_RANGE = 40;
    private static final float UNIT = 25.6F / CommsPages.W;
    private static final float SIN = 0.5F;
    private static final float COS = 0.8660254F;
    private static final float TL_X = 28.8F;
    private static final float TL_Y = 28.082F + 0.5F * 0.06F;
    private static final float TL_Z = 12.880F - COS * 0.06F;
    private static final float CARD_SCALE = 0.72F;
    private static final float CARD_HALF = 6F * CARD_SCALE;
    private static final float SLOT_X = 4.6F;
    private static final float SLOT2_X = 11.6F;
    private static final float SLOT_Y = 14.5F;
    private static final float SEATED_CENTRE = 2.3F - CARD_HALF;

    private final Font font;

    public CommsConsoleRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public AABB getRenderBoundingBox(CommsConsoleBE be) {
        return new AABB(be.getBlockPos()).inflate(Math.max(CommsConsoleBlock.WIDTH, CommsConsoleBlock.HEIGHT) + 1);
    }

    @Override
    public boolean shouldRenderOffScreen(CommsConsoleBE be) {
        return true;
    }

    static void place(PoseStack pose, Direction facing) {
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - facing.toYRot()));
        pose.translate(-0.5, -0.5, -0.5);
        pose.translate(1.0 - CommsConsoleBlock.WIDTH, 0, 0);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
    }

    static void model(PanelModel model, String id, PoseStack pose, MultiBufferSource buffers, int light) {
        for (int t = 0; t < model.textures.length; t++) {
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            int quadLight = model.emissive[t] ? LightTexture.FULL_BRIGHT : light;
            for (int p = 0; p < model.partNames.length; p++) {
                PanelRenderer.write(vc, pose.last(), model.parts[p][t], 0, 0, 0, null, 0, 0, quadLight);
            }
        }
        for (String part : model.partNames) Labels.draw(id, part, pose.last(), buffers, light);
    }

    static Matrix4f glass() {
        return new Matrix4f(
                -UNIT, 0, 0, 0,
                0, -COS * UNIT, -SIN * UNIT, 0,
                0, SIN * UNIT, -COS * UNIT, 0,
                TL_X, TL_Y, TL_Z, 1);
    }

    static int light(Level level, BlockEntity be) {
        int packed = LevelRenderer.getLightColor(level, be.getBlockPos().above());
        return LightTexture.pack(Math.max(LightTexture.block(packed), MIN_BLOCK_LIGHT), LightTexture.sky(packed));
    }

    @Override
    public void render(CommsConsoleBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        if (ViewCull.hidden(getRenderBoundingBox(be))) return;
        Level level = be.getLevel();
        if (level == null) return;
        PanelModel model = PanelModel.get(be.kind().modelId());
        if (model == null) return;
        Direction facing = be.getBlockState().getValue(CommsConsoleBlock.FACING);
        int light = light(level, be);

        pose.pushPose();
        place(pose, facing);
        model(model, be.kind().modelId(), pose, buffers, light);

        long now = level.getGameTime();
        CommsScreenState state = be.screen(now);
        if (state != CommsScreenState.OFF && within(be)) drawScreen(be, state, now, partialTick, pose, buffers);
        drawCard(be, partialTick, pose, buffers, light, 0);
        if (be.kind().twoSlots()) drawCard(be, partialTick, pose, buffers, light, 1);
        pose.popPose();
    }

    private void drawScreen(CommsConsoleBE be, CommsScreenState state, long now, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        MonitorRenderer.Painter painter = new MonitorRenderer.Painter(new Matrix4f(pose.last().pose()).mul(glass()), buffers, font);
        CommsClientState.Slot slot = CommsClientState.slot(be.getBlockPos());
        CommsPages.Model m = state == CommsScreenState.ONLINE ? slot.model : new CommsPages.Model();
        if (state != CommsScreenState.ONLINE) CommsClientState.drop(be.getBlockPos());
        m.kind = be.kind();
        ItemStack shown = !be.card().isEmpty() ? be.card() : be.slideOut();
        if (shown.getItem() instanceof IdCardItem) {
            m.holder = IdCardItem.data(shown).name();
            m.job = IdCardItem.data(shown).jobTitle();
        }
        boolean blink = Math.floorMod(now / 10, 2L) == 0;
        switch (state) {
            case BOOTING -> CommsPages.booting(painter, m, be.sinceInsert(now), blink);
            case DENIED -> CommsPages.denied(painter, m, blink);
            case POWERING_DOWN -> CommsPages.powerDown(painter, be.sinceRemoved(now));
            case ONLINE -> {
                if (be.kind().identity()) {
                    boolean trim = be.kind() == dev.mirny.zarya.comms.CommsConsoleKind.TRIM;
                    m.auth = trim ? null : idData(be.card());
                    m.target = idData(trim ? be.card() : be.card2());
                    m.targetTier = IdCardItem.tier(trim ? be.card() : be.card2());
                    if (trim) {
                        m.holder = "";
                        m.job = "";
                    }
                    float[] hover = CommsInteraction.aimedAt(be) ? CommsInteraction.aim(be) : null;
                    slot.ui.mx = hover == null ? -1 : hover[0];
                    slot.ui.my = hover == null ? -1 : hover[1];
                    CommsPages.online(painter, slot.ui, m);
                    break;
                }
                Snapshot snapshot = ClientState.get();
                int alert = snapshot == null ? 0 : snapshot.alertCode().ordinal();
                m.view = CommsClientState.view(be.getBlockPos(), be.kind().ordinal(), alert);
                slot.lastSeen = System.currentTimeMillis();
                float[] at = CommsInteraction.aimedAt(be) ? CommsInteraction.aim(be) : null;
                slot.ui.mx = at == null ? -1 : at[0];
                slot.ui.my = at == null ? -1 : at[1];
                CommsPages.online(painter, slot.ui, m);
            }
            default -> {
            }
        }
        painter.flush();
    }

    private static dev.mirny.zarya.access.IdCardData idData(ItemStack stack) {
        return stack.getItem() instanceof IdCardItem ? IdCardItem.data(stack) : null;
    }

    static boolean within(BlockEntity be) {
        Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double dx = be.getBlockPos().getX() + 0.5 - eye.x;
        double dy = be.getBlockPos().getY() + 1.0 - eye.y;
        double dz = be.getBlockPos().getZ() + 0.5 - eye.z;
        return dx * dx + dy * dy + dz * dz <= SCREEN_RANGE * SCREEN_RANGE;
    }

    private void drawCard(CommsConsoleBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int slotIndex) {
        long start = slotIndex == 0 ? be.slideStart() : be.slideStart2();
        ItemStack held = be.card(slotIndex);
        ItemStack gone = slotIndex == 0 ? be.slideOut() : be.slideOut2();
        float t = be.getLevel().getGameTime() - start + partialTick;
        ItemStack shown;
        float seated;
        if (!held.isEmpty()) {
            shown = held;
            seated = IntercomSlide.seated(t, true);
        } else if (!gone.isEmpty() && !IntercomSlide.done(t)) {
            shown = gone;
            seated = IntercomSlide.seated(t, false);
        } else {
            return;
        }
        float out = IntercomSlide.pulledOut(seated);
        float cx = slotIndex == 0 ? SLOT_X : SLOT2_X;
        float centre = 2.3F - CARD_HALF;
        pose.pushPose();
        pose.translate(cx, SLOT_Y, centre - out);
        pose.mulPose(Axis.YP.rotationDegrees(90F));
        pose.mulPose(Axis.XP.rotationDegrees(90F));
        pose.scale(CARD_SCALE * 16F, CARD_SCALE * 16F, CARD_SCALE * 16F);
        Minecraft.getInstance().getItemRenderer().renderStatic(shown, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY,
                pose, buffers, be.getLevel(), 0);
        pose.popPose();
    }
}
