package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.block.StatusScreenBE;
import dev.mirny.zarya.block.StatusScreenBlock;
import dev.mirny.zarya.common.FanState;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.ReactorTemps;
import dev.mirny.zarya.common.Phase;
import dev.mirny.zarya.client.monitor.OutputBand;
import dev.mirny.zarya.common.Snapshot;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import java.util.ArrayList;
import java.util.List;
import org.joml.Matrix4f;

public class StatusScreenRenderer implements BlockEntityRenderer<StatusScreenBE> {
    private static final int W = 384;
    private static final int H = 256;
    private static final float FRONT = -0.25F + 0.002F;

    private static final int BG = 0xFF081017;
    private static final int TRACK = 0xFF16222C;
    private static final int CYAN = 0xFF55E0FF;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GREY = 0xFF8A98A6;
    private static final int GREEN = 0xFF55FF55;
    private static final int AMBER = 0xFFFFC040;
    private static final int YELLOW = 0xFFFFCC00;
    private static final int RED = 0xFFFF5555;

    private final Font font;

    public StatusScreenRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public boolean shouldRenderOffScreen(StatusScreenBE be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(StatusScreenBE be) {
        return new AABB(be.getBlockPos()).inflate(Math.max(StatusScreenBlock.COLS, StatusScreenBlock.ROWS) + 1);
    }

    @Override
    public int getViewDistance() {
        return 512;
    }

    @Override
    public void render(StatusScreenBE screen, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        if (ViewCull.hidden(getRenderBoundingBox(screen))) return;
        Direction facing = screen.getBlockState().getValue(StatusScreenBlock.FACING);
        Snapshot s = ClientState.get();

        float margin = (float) ZaryaMod.SCREEN_MARGIN;
        float scale = (StatusScreenBlock.ROWS - 2 * margin) / H;
        float usedWidth = W * scale;
        float xOffset = (StatusScreenBlock.COLS - 2 * margin - usedWidth) / 2;

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        pose.translate(-0.5F + margin + xOffset, StatusScreenBlock.ROWS - 0.5F - margin, FRONT);
        pose.scale(scale, -scale, scale);

        if (NukeClient.takesOver(s)) {
            MonitorRenderer.Painter takeover = new MonitorRenderer.Painter(pose.last().pose(), buffers, font);
            NukeClient.takeOver(takeover, W, H);
            takeover.flush();
            pose.popPose();
            return;
        }
        Painter p = new Painter(pose.last().pose(), buffers);

        p.rect(0, 0, W, H, 0F, BG);
        header(p, s);
        rows(p, s);
        footer(p, s);
        p.flushText();
        pose.popPose();
    }

    private void header(Painter p, Snapshot s) {
        Phase phase = Phase.values()[s.phase()];
        p.text(font, "PROJECT ZARYA", 8, 6, 2F, CYAN);
        String name = phase.display;
        p.text(font, name, W - 8 - font.width(name) * 2F, 6, 2F, phaseColor(phase));
        p.rect(8, 24, W - 16, 1, 0.4F, 0xFF1F3342);
    }

    private void rows(Painter p, Snapshot s) {
        int y = 32;
        int step = 26;
        double internalTemp = ReactorTemps.fromKelvin(s.temp());
        ReactorTemps.Text tempText = ReactorTemps.format(s.temp(),
                (v, u) -> font.width(v + " " + u) * 1.5F <= 156);
        bar(p, y, "TEMP", tempText.label(), internalTemp / 12000, tempColor(s.temp()),
                new double[]{3000 / 12000.0, 4500 / 12000.0, 6500 / 12000.0, 8000 / 12000.0, 9500 / 12000.0}, GREY);
        y += step;
        boolean badPressure = s.pressure() < ReactorConstants.STALL_PRESSURE || s.pressure() > 10000;
        bar(p, y, "PRESSURE", String.format("%,.0f KPA", s.pressure()), s.pressure() / 16000,
                badPressure ? RED : GREEN, new double[]{1500 / 16000.0, 10000 / 16000.0}, RED);
        y += step;
        bar(p, y, "MRSA STRESS", s.stressErr() ? "ERR" : String.format("%.0f%%", s.stress()), s.stress() / 100,
                s.stress() >= 75 ? RED : s.stress() > 50 ? AMBER : GREEN, new double[]{0.75}, RED);
        y += step;
        if (s.auxiliaryShielding()) {
            auxiliaryBar(p, y);
        } else {
            bar(p, y, "MRSA INTEGRITY", String.format("%.0f%%", s.integrity()), s.integrity() / 100,
                    s.integrity() <= 40 ? RED : s.integrity() < 100 ? AMBER : GREEN, new double[]{0.2, 0.6}, RED);
        }
        y += step;
        bar(p, y, "FUEL", Double.isNaN(s.fuel()) ? "ERR" : String.format("%.0f%%", s.fuel()), Double.isNaN(s.fuel()) ? 0 : s.fuel() / 100,
                s.fuel() < 20 ? AMBER : GREEN,
                new double[]{0.2}, AMBER);
        y += step;
        int power = OutputBand.colour(s, CYAN, GREEN);
        bar(p, y, "POWER", OutputBand.value(s), OutputBand.fraction(s), power, new double[0], GREY);
        double[] range = OutputBand.range(s);
        if (range != null) {
            float x = 168;
            float w = W - 8 - x;
            float x0 = x + w * (float) range[0];
            float x1 = x + w * (float) range[1];
            float fillEnd = x + w * (float) OutputBand.fraction(s);
            float split = Math.max(x0, Math.min(x1, fillEnd));
            if (split > x0) p.rect(x0, y + 2, split - x0, 16, 1.0F, OutputBand.mix(power, 0xFFFFFFFF, 0.45F));
            if (x1 > split) p.rect(split, y + 2, x1 - split, 16, 1.0F, OutputBand.mix(TRACK, OutputBand.BAND_TRACK, 0.42F));
            p.rect(x0 - 0.5F, y, 1.2F, 20, 1.4F, OutputBand.BAND_EDGE);
            p.rect(x1 - 0.5F, y, 1.2F, 20, 1.4F, OutputBand.BAND_EDGE);
        }
    }

    private void auxiliaryBar(Painter p, int y) {
        p.text(font, "MRSA INTEGRITY", 8, y, 1F, GREY);
        float x = 168;
        float w = W - 8 - x;
        p.rect(x, y + 2, w, 16, 0.4F, YELLOW);
        p.text(font, "AUXILIARY", x + (w - font.width("AUXILIARY")) / 2, y + 6, 1F, 0xFF000000);
    }

    private void bar(Painter p, int y, String name, String value, double fraction, int color, double[] marks,
                     int markColor) {
        p.text(font, name, 8, y, 1F, GREY);
        p.text(font, value, 8, y + 9, 1.5F, WHITE);
        float x = 168;
        float w = W - 8 - x;
        p.rect(x, y + 2, w, 16, 0.4F, TRACK);
        float f = (float) Math.max(0, Math.min(1, fraction));
        p.rect(x, y + 2, w * f, 16, 0.8F, color);
        for (double mark : marks) p.rect(x + (float) (w * mark) - 0.5F, y, 1.2F, 20, 1.2F, markColor);
    }

    private void footer(Painter p, Snapshot s) {
        Meltdown meltdown = Meltdown.values()[s.meltdown()];
        Outcome outcome = Outcome.values()[s.outcome()];
        String banner = null;
        int bannerColor = RED;
        if (outcome != Outcome.NONE) {
            banner = "ROUND OVER: " + outcome;
        } else if (meltdown != Meltdown.NONE) {
            int t = (int) Math.ceil(s.stageTimer());
            banner = String.format("MELTDOWN %s   %d:%02d%s", meltdown, t / 60, t % 60, s.evacOpen() && !s.evacTransfer() ? "   EVACUATE" : "");
        } else if (s.codeYellow()) {
            banner = "MRSA DEGRADING";
            bannerColor = AMBER;
        }
        if (banner != null) {
            p.rect(8, 192, W - 16, 16, 0.4F, bannerColor);
            p.text(font, banner, 14, 196, 1F, 0xFF000000);
        }

        p.text(font, "CBL", 8, 214, 1F, GREY);
        for (int i = 0; i < ReactorConstants.CBLS; i++) {
            float x = 8 + i * 22;
            double v = Math.min(1, s.cbl()[i] / 100);
            int c = s.tripped(i) ? RED : v >= 0.8 ? AMBER : GREEN;
            p.rect(x, 224, 16, 28, 0.4F, TRACK);
            p.rect(x, 224 + 28 * (float) (1 - v), 16, 28 * (float) v, 0.8F, c);
            p.text(font, String.valueOf(i + 1), x + 5, 244, 1F, WHITE);
        }

        p.text(font, "[LEGACY]", 332, 214, 1F, AMBER);
        p.text(font, "VENTS", 196, 214, 1F, GREY);
        for (int i = 0; i < ReactorConstants.VENTS; i++) {
            float x = 196 + i * 20;
            FanState state = s.fan(i);
            p.rect(x, 224, 16, 12, 0.4F, state == FanState.ON ? GREEN : state == FanState.OFF ? RED : AMBER);
        }

        p.text(font, "GRID " + (s.powerOn() ? "OK" : "FAIL"), 196, 242, 1F, s.powerOn() ? GREEN : RED);
        p.text(font, "GEN " + (s.gensOn() ? "ON" : "OFF"), 262, 242, 1F, s.gensOn() ? AMBER : GREY);
        String purge = s.purgeCooldown() > 0 ? "PURGE " + (int) Math.ceil(s.purgeCooldown()) + "s" : "PURGE READY";
        p.text(font, purge, 316, 242, 1F, s.purgeCooldown() > 0 ? AMBER : GREEN);
    }

    private static int phaseColor(Phase p) {
        return switch (p) {
            case STABLE -> GREEN;
            case HIGH_POWER, LOW_POWER, STALL, STARTUP -> AMBER;
            case OVERHEAT, CRITICAL -> RED;
            default -> WHITE;
        };
    }

    private static int tempColor(double t) {
        return t >= ReactorTemps.CRITICAL_K ? RED : t >= ReactorTemps.HIGH_K ? AMBER : t >= ReactorTemps.LOW_K ? GREEN
                : t >= ReactorTemps.STALL_K ? AMBER : GREY;
    }

    private static final class Painter {
        private final Matrix4f m;
        private final MultiBufferSource buffers;
        private final List<Runnable> texts = new ArrayList<>();

        Painter(Matrix4f m, MultiBufferSource buffers) {
            this.m = m;
            this.buffers = buffers;
        }

        void rect(float x, float y, float w, float h, float z, int argb) {
            VertexConsumer vc = buffers.getBuffer(RenderType.gui());
            float x1 = x + w;
            float y1 = y + h;
            vc.addVertex(m, x, y1, z).setColor(argb);
            vc.addVertex(m, x1, y1, z).setColor(argb);
            vc.addVertex(m, x1, y, z).setColor(argb);
            vc.addVertex(m, x, y, z).setColor(argb);
            vc.addVertex(m, x, y, z).setColor(argb);
            vc.addVertex(m, x1, y, z).setColor(argb);
            vc.addVertex(m, x1, y1, z).setColor(argb);
            vc.addVertex(m, x, y1, z).setColor(argb);
        }

        void text(Font font, String text, float x, float y, float scale, int color) {
            Matrix4f t = new Matrix4f(m).translate(x, y, 1.6F).scale(scale, scale, 1F);
            texts.add(() -> font.drawInBatch(text, 0, 0, color, false, t, buffers, Font.DisplayMode.NORMAL, 0,
                    LightTexture.FULL_BRIGHT));
        }

        void flushText() {
            texts.forEach(Runnable::run);
            texts.clear();
        }
    }
}
