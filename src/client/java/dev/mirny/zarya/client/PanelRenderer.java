package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.client.monitor.OverclockScreen;
import dev.mirny.zarya.block.ConsoleBE;
import dev.mirny.zarya.block.ConsoleBlock;
import dev.mirny.zarya.panel.Control;
import dev.mirny.zarya.panel.Deck;
import dev.mirny.zarya.panel.Dial;
import dev.mirny.zarya.panel.CyclotronLive;
import dev.mirny.zarya.panel.Lamp;
import dev.mirny.zarya.panel.PanelDef;
import dev.mirny.zarya.panel.PanelDefs;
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
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import net.minecraft.world.level.Level;

public class PanelRenderer implements BlockEntityRenderer<ConsoleBE> {
    private static final int MIN_BLOCK_LIGHT = 9;
    private static final float PRESS_DEPTH = 0.12F;

    private static final float SCREEN_LEFT = 12.0F;
    private static final float SCREEN_TOP = 28.4F;
    private static final float SCREEN_Z = 9.2657F - 0.23F;
    private static final float SCREEN_UNIT = 8.0F / OverclockScreen.W;
    private static final double SCREEN_RANGE = 48;

    private final Font font;

    public PanelRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public AABB getRenderBoundingBox(ConsoleBE be) {
        PanelDef def = be.def();
        Direction facing = be.getBlockState().getValue(ConsoleBlock.FACING);
        net.minecraft.core.BlockPos far = be.getBlockPos().relative(ConsoleBlock.rightOf(facing), def.width() - 1).above(def.height() - 1);
        return new AABB(be.getBlockPos()).minmax(new AABB(far)).inflate(1);
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    private static int deckLight(Level level, ConsoleBE console) {
        int packed = LevelRenderer.getLightColor(level, console.getBlockPos().above());
        return LightTexture.pack(Math.max(LightTexture.block(packed), MIN_BLOCK_LIGHT), LightTexture.sky(packed));
    }

    @Override
    public void render(ConsoleBE console, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused,
                       int overlay) {
        Level level = console.getLevel();
        if (level == null) return;
        PanelDef def = console.def();
        PanelModel model = PanelModel.get(def.id());
        if (model == null) return;
        Direction facing = console.getBlockState().getValue(ConsoleBlock.FACING);
        Snapshot snapshot = ClientState.get();
        long now = level.getGameTime();
        int light = deckLight(level, console);

        int parts = model.partNames.length;
        float[][] offsets = new float[parts][];
        for (int i = 0; i < def.controls().size(); i++) {
            Control c = def.controls().get(i);
            int part = model.part(c.id());
            if (part < 0) continue;
            offsets[part] = offset(c, i, console, snapshot, now);
        }
        double elapsed = ClientState.sinceSnapshot();
        double seconds = AnimClock.seconds(now, partialTick);
        float[][] turns = new float[parts][];
        float[][] lit = new float[parts][];
        for (Dial d : def.dials()) {
            int part = model.part(d.id());
            double value = CyclotronLive.owns(d.id()) ? CyclotronLive.dial(d.id(), CyclotronState.get(), seconds)
                    : dev.mirny.zarya.common.SealSequence.owns(d.id()) ? SealState.get().dial(d.id())
                    : dev.mirny.zarya.panel.SynthLive.owns(d.id()) ? dev.mirny.zarya.panel.SynthLive.dial(d.id(), SynthState.get(), seconds)
                    : PanelLive.dial(d.id(), snapshot, elapsed, seconds);
            if (part < 0 || Double.isNaN(value)) continue;
            double radians = Math.toRadians(-(value - d.rest()) * d.sweep());
            turns[part] = new float[]{d.pivot()[0], d.pivot()[1], d.pivot()[2], (float) Math.cos(radians), (float) Math.sin(radians)};
        }
        for (Lamp l : def.lamps()) {
            int part = model.part(l.id());
            boolean on = CyclotronLive.owns(l.id()) ? CyclotronLive.lamp(l.id(), CyclotronState.get(), seconds)
                    : dev.mirny.zarya.common.SealSequence.owns(l.id()) ? SealState.get().lamp(l.id())
                    : dev.mirny.zarya.panel.SynthLive.owns(l.id()) ? dev.mirny.zarya.panel.SynthLive.lamp(l.id(), SynthState.get(), seconds)
                    : PanelLive.lamp(l.id(), snapshot, elapsed, seconds);
            if (part >= 0 && on) lit[part] = new float[]{l.du(), l.dv()};
        }

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180F - facing.toYRot()));
        pose.translate(-0.5, -0.5, -0.5);
        pose.translate(1.0 - def.width(), 0, 0);
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);

        int fixed = model.part("static");
        for (int t = 0; t < model.textures.length; t++) {
            if (!moves(model, fixed, t)) continue;
            VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(model.textures[t]));
            int quadLight = model.emissive[t] ? LightTexture.FULL_BRIGHT : light;
            for (int p = 0; p < parts; p++) {
                if (p == fixed) continue;
                float[] data = model.parts[p][t];
                float[] o = offsets[p];
                write(vc, pose.last(), data, o == null ? 0 : o[0], o == null ? 0 : o[1], o == null ? 0 : o[2], turns[p],
                        lit[p] == null ? 0 : lit[p][0], lit[p] == null ? 0 : lit[p][1], quadLight);
            }
        }
        for (int p = 0; p < parts; p++) {
            float[] o = offsets[p];
            Labels.draw(def.id(), model.partNames[p], pose.last(), buffers, light,
                    o == null ? 0 : o[0], o == null ? 0 : o[1], o == null ? 0 : o[2]);
        }
        if (def == PanelDefs.OVERCLOCK && withinRange(console.getBlockPos())) {
            Matrix4f plane = new Matrix4f(
                    -SCREEN_UNIT, 0, 0, 0,
                    0, -SCREEN_UNIT, 0, 0,
                    0, 0, -SCREEN_UNIT, 0,
                    SCREEN_LEFT, SCREEN_TOP, SCREEN_Z, 1);
            MonitorRenderer.Painter painter = new MonitorRenderer.Painter(new Matrix4f(pose.last().pose()).mul(plane), buffers, font);
            if (NukeClient.takesOver(snapshot)) NukeClient.takeOver(painter, OverclockScreen.W, OverclockScreen.H);
            else OverclockScreen.draw(painter, snapshot, AnimClock.screenSeconds(now, partialTick));
            painter.flush();
        }
        pose.popPose();
    }

    private static boolean moves(PanelModel model, int fixed, int texture) {
        for (int p = 0; p < model.partNames.length; p++) {
            if (p != fixed && model.parts[p][texture].length > 0) return true;
        }
        return false;
    }

    private static boolean withinRange(net.minecraft.core.BlockPos pos) {
        Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double dx = pos.getX() + 0.5 - eye.x;
        double dy = pos.getY() + 1.0 - eye.y;
        double dz = pos.getZ() + 0.5 - eye.z;
        return dx * dx + dy * dy + dz * dz <= SCREEN_RANGE * SCREEN_RANGE;
    }

    private static float[] offset(Control c, int index, ConsoleBE console, Snapshot snapshot, long now) {
        if (c.kind() == Control.Kind.SLIDER) {
            int notch = c.bind() == Control.Bind.SYNTH_POWER ? SynthState.get().power() : PanelDefs.notch(c, snapshot);
            if (notch < 0) notch = console.state(index);
            float db = c.handleB(notch) - c.handleB(c.rest());
            return new float[]{0, Deck.SIN * db, Deck.COS * db};
        }
        boolean down = console.isPressed(index, now)
                || (c.bind() == Control.Bind.MASS_POWER && snapshot.massOn(c.arg()));
        float d = down ? -PRESS_DEPTH : 0;
        return new float[]{0, Deck.COS * d, -Deck.SIN * d};
    }

    static void write(VertexConsumer vc, com.mojang.blaze3d.vertex.PoseStack.Pose pose, float[] data, float dx,
                              float dy, float dz, float[] turn, float du, float dv, int light) {
        write(vc, pose, data, dx, dy, dz, turn, du, dv, light, 0xFFFFFFFF);
    }

    static void write(VertexConsumer vc, com.mojang.blaze3d.vertex.PoseStack.Pose pose, float[] data, float dx,
                              float dy, float dz, float[] turn, float du, float dv, int light, int argb) {
        for (int q = 0; q + PanelModel.QUAD <= data.length; q += PanelModel.QUAD) {
            float nx = data[q + 20];
            float ny = data[q + 21];
            float nz = data[q + 22];
            if (turn != null) {
                float[] n = turn(nx, ny, nz, 0, 0, 0, turn[3], turn[4]);
                nx = n[0];
                ny = n[1];
                nz = n[2];
            }
            for (int v = 0; v < 4; v++) {
                int i = q + v * 5;
                float x = data[i];
                float y = data[i + 1];
                float z = data[i + 2];
                if (turn != null) {
                    float[] p = turn(x, y, z, turn[0], turn[1], turn[2], turn[3], turn[4]);
                    x = p[0];
                    y = p[1];
                    z = p[2];
                }
                vc.addVertex(pose, x + dx, y + dy, z + dz)
                        .setColor(argb)
                        .setUv(data[i + 3] + du, data[i + 4] + dv)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(light)
                        .setNormal(pose, nx, ny, nz);
            }
        }
    }

    private static float[] turn(float x, float y, float z, float px, float py, float pz, float cos, float sin) {
        float vx = x - px;
        float vy = y - py;
        float vz = z - pz;
        float ax = 0;
        float ay = Deck.COS;
        float az = -Deck.SIN;
        float dot = ax * vx + ay * vy + az * vz;
        float cx = ay * vz - az * vy;
        float cy = az * vx - ax * vz;
        float cz = ax * vy - ay * vx;
        float k = dot * (1 - cos);
        return new float[]{px + vx * cos + cx * sin + ax * k, py + vy * cos + cy * sin + ay * k,
                pz + vz * cos + cz * sin + az * k};
    }
}
