package dev.mirny.zarya.client;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.block.MachineBE;
import dev.mirny.zarya.block.MachineBlock;
import dev.mirny.zarya.block.MachineKind;
import dev.mirny.zarya.block.MachineShape;
import dev.mirny.zarya.client.monitor.Canvas;
import dev.mirny.zarya.common.ChemScreen;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

final class ChemDisplays {
    static final double RANGE = 16;
    static final int BACK = 0xFF04140A;
    static final int GREEN = 0xFF5BE38A;
    static final int DIM = 0xFF2C7D4A;
    static final int FAINT = 0xFF143D24;
    static final int BRIGHT = 0xFFD9FFE6;
    static final int BAD_BACK = 0xFF4A1710;
    static final int BAD = 0xFFFFB6AA;
    private static final float DISPENSER_W = 190;
    private static final float DISPENSER_H = 100;
    private static final float MASTER_W = 190;
    private static final float MASTER_H = 108;
    private static final float LABEL_Y = 60;
    private static final float ICON_LIFT = 0.6F;
    private static final int KEPT = 16;
    private static final Gson GSON = new Gson();
    private static final Map<String, ChemScreen.State> STATES = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, ChemScreen.State> eldest) {
            return size() > KEPT;
        }
    };
    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();

    private ChemDisplays() {
    }

    static void draw(MachineBE be, PoseStack pose, MultiBufferSource buffers) {
        boolean dispenser = be.kind() == MachineKind.CHEM_DISPENSER;
        if (dispenser) monitor(be, pose, buffers, 7.2F, 20.95F, 2.37F, 5.9F, 3.1F, DISPENSER_W, DISPENSER_H, be.screen(), null, false);
        if (be.kind() != MachineKind.CHEM_MASTER) return;
        ChemScreen.State state = state(be.screen());
        String field = ChemLabelScreen.field(be.getBlockPos());
        String typed = ChemLabelScreen.typing(be.getBlockPos());
        monitor(be, pose, buffers, 29.45F, 20.95F, 5.42F, 8.7F, 4.95F, MASTER_W, MASTER_H, state == null ? "" : state.readout(),
                "name".equals(field) ? typed : null, field != null);
        if (state != null) screen(be, pose, buffers, state, field, typed);
    }

    private static void monitor(MachineBE be, PoseStack pose, MultiBufferSource buffers, float left, float top, float z, float wide, float tall,
                                float width, float height, String text, String typed, boolean typing) {
        pose.pushPose();
        pose.translate(left, top, z);
        pose.scale(-wide / width, -tall / height, -wide / width);
        MonitorRenderer.Painter painter = new MonitorRenderer.Painter(pose.last().pose(), buffers, Minecraft.getInstance().font);
        painter.rect(0, 0, width, height, BACK);
        lines(painter, text.split("\n"), typed, typing, width, height);
        painter.flush();
        pose.popPose();
    }

    private static ChemScreen.State state(String text) {
        if (!text.startsWith("{")) return null;
        ChemScreen.State state = STATES.get(text);
        if (state == null) {
            try {
                state = GSON.fromJson(text, ChemScreen.State.class);
            } catch (JsonParseException e) {
                return null;
            }
            STATES.put(text, state);
        }
        return state;
    }

    private static float[] pointed(MachineBE be) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.screen != null) return null;
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return null;
        if (!mc.level.getBlockState(hit.getBlockPos()).is(be.getBlockState().getBlock()) || hit.getBlockPos().distManhattan(be.getBlockPos()) > 2) return null;
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(true);
        BlockPos anchor = be.getBlockPos();
        int quarter = MachineBlock.quarter(be.getBlockState());
        Vec3 eye = mc.player.getEyePosition(partial);
        Vec3 view = mc.player.getViewVector(partial);
        MachineShape shape = be.kind().shape();
        return ChemScreen.pixel(shape.toModel(eye.x - anchor.getX(), eye.y - anchor.getY(), eye.z - anchor.getZ(), quarter),
                shape.direction(view.x, view.y, view.z, quarter));
    }

    private static void screen(MachineBE be, PoseStack pose, MultiBufferSource buffers, ChemScreen.State state, String field, String typed) {
        float unit = (float) (ChemScreen.WIDE / ChemScreen.WIDTH);
        pose.pushPose();
        pose.translate(ChemScreen.LEFT, ChemScreen.TOP, ChemScreen.PLANE - 0.03);
        pose.scale(-unit, (float) (-ChemScreen.TALL / ChemScreen.HEIGHT), -unit);
        Matrix4f m = pose.last().pose();
        MonitorRenderer.Painter painter = new MonitorRenderer.Painter(m, buffers, Minecraft.getInstance().font);
        painter.rect(0, 0, ChemScreen.WIDTH, ChemScreen.HEIGHT, BACK);
        float[] at = pointed(be);
        List<ChemScreen.Widget> icons = new ArrayList<>();
        for (ChemScreen.Widget widget : ChemScreen.layout(state)) {
            boolean hover = at != null && widget.key() != null && widget.holds(at[0], at[1]);
            boolean entering = typed != null && widget.field() != null && widget.field().equals(field);
            switch (widget.kind()) {
                case BUTTON -> button(painter, widget, entering ? typed + "_" : widget.text(), entering ? ChemScreen.Tone.ON : widget.tone(), hover);
                case LABEL, RIGHT, CENTER -> words(painter, widget);
                case PARAGRAPH -> paragraph(painter, widget);
                case BOX -> painter.rect(widget.x(), widget.y(), widget.w(), widget.h(), widget.color() < 0 ? DIM : 0xFF000000 | widget.color());
                case ICON -> icons.add(widget);
            }
        }
        painter.flush();
        for (ChemScreen.Widget widget : icons) icon(m, buffers, widget);
        pose.popPose();
    }

    private static void button(Canvas c, ChemScreen.Widget widget, String text, ChemScreen.Tone tone, boolean hover) {
        float x = widget.x();
        float y = widget.y();
        float w = widget.w();
        float h = widget.h();
        int fill = tone == ChemScreen.Tone.ON ? GREEN : tone == ChemScreen.Tone.BAD ? BAD_BACK : hover ? FAINT : 0;
        int edge = tone == ChemScreen.Tone.ON ? GREEN : tone == ChemScreen.Tone.BAD ? BAD : tone == ChemScreen.Tone.OFF ? FAINT
                : tone == ChemScreen.Tone.ROW ? (hover ? DIM : FAINT) : hover ? GREEN : DIM;
        int ink = tone == ChemScreen.Tone.ON ? BACK : tone == ChemScreen.Tone.BAD ? BAD : tone == ChemScreen.Tone.OFF ? DIM : BRIGHT;
        if (fill != 0) c.rect(x, y, w, h, fill);
        c.rect(x, y, w, 1, edge);
        c.rect(x, y + h - 1, w, 1, edge);
        c.rect(x, y, 1, h, edge);
        c.rect(x + w - 1, y, 1, h, edge);
        if (text.isEmpty()) return;
        float scale = Math.min(1, (w - 3) / Math.max(1, c.textWidth(text, 1)));
        c.text(text, x + (w - c.textWidth(text, scale)) / 2 + 0.5F, y + (h - 8 * scale) / 2 + 0.5F, scale, ink);
    }

    private static void words(Canvas c, ChemScreen.Widget widget) {
        int ink = widget.tone() == ChemScreen.Tone.BRIGHT ? BRIGHT : widget.tone() == ChemScreen.Tone.DIM ? DIM : GREEN;
        float scale = Math.min(1, widget.w() / Math.max(1, c.textWidth(widget.text(), 1)));
        float room = widget.w() - c.textWidth(widget.text(), scale);
        float shift = widget.kind() == ChemScreen.Kind.RIGHT ? room : widget.kind() == ChemScreen.Kind.CENTER ? room / 2 : 0;
        c.text(widget.text(), widget.x() + shift, widget.y() + (1 - scale) * 4, scale, ink);
    }

    private static void paragraph(Canvas c, ChemScreen.Widget widget) {
        for (float scale = 1; ; scale -= 0.15F) {
            List<String> lines = new ArrayList<>();
            StringBuilder line = new StringBuilder();
            for (String word : widget.text().split(" ")) {
                if (!line.isEmpty() && c.textWidth(line + " " + word, scale) > widget.w()) {
                    lines.add(line.toString());
                    line.setLength(0);
                }
                if (!line.isEmpty()) line.append(' ');
                line.append(word);
            }
            lines.add(line.toString());
            if (lines.size() * 10 * scale <= widget.h() + 2 || scale < 0.6F) {
                for (int i = 0; i < lines.size(); i++) c.text(lines.get(i), widget.x(), widget.y() + i * 10 * scale, scale, GREEN);
                return;
            }
        }
    }

    private static void icon(Matrix4f m, MultiBufferSource buffers, ChemScreen.Widget widget) {
        VertexConsumer vc = buffers.getBuffer(RenderType.text(TEXTURES.computeIfAbsent(widget.icon(),
                name -> ResourceLocation.fromNamespaceAndPath("zarya_ss13", "textures/item/chem/" + name + ".png"))));
        int argb = 0xFF000000 | widget.color();
        float x = widget.x();
        float y = widget.y();
        float size = widget.w();
        corner(vc, m, x, y + size, 0, 1, argb);
        corner(vc, m, x + size, y + size, 1, 1, argb);
        corner(vc, m, x + size, y, 1, 0, argb);
        corner(vc, m, x, y, 0, 0, argb);
    }

    private static void corner(VertexConsumer vc, Matrix4f m, float x, float y, float u, float v, int argb) {
        vc.addVertex(m, x, y, ICON_LIFT).setColor(argb).setUv(u, v).setLight(LightTexture.FULL_BRIGHT);
    }

    private static String[] halves(String line) {
        int tab = line.indexOf('\t');
        return tab < 0 ? new String[]{line, ""} : new String[]{line.substring(0, tab), line.substring(tab + 1)};
    }

    private static void row(Canvas c, String line, float y, float width, int left, int right) {
        String[] half = halves(line);
        float room = width - 16 - c.textWidth(half[1], 1);
        float scale = Math.min(1, room / Math.max(1, c.textWidth(half[0], 1)));
        c.text(half[0], 6, y + (1 - scale) * 4, scale, left);
        c.textRight(half[1], width - 6, y, 1, right);
    }

    private static void lines(Canvas c, String[] lines, String typed, boolean typing, float width, float height) {
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.isEmpty()) continue;
            if (i == 0) {
                row(c, line, 6, width, BRIGHT, BRIGHT);
                c.rect(6, 16, width - 12, 1, DIM);
            } else if (line.charAt(0) == '~' || line.charAt(0) == '*') {
                if (typed != null) c.rect(3, LABEL_Y - 3, width - 6, 13, FAINT);
                row(c, "LABEL\t" + (typed == null ? line.substring(1) : typed + "_"), LABEL_Y, width, typed == null ? DIM : BRIGHT, typed == null && line.charAt(0) == '~' ? GREEN : BRIGHT);
            } else if (line.charAt(0) == '#') {
                c.rect(6, height - 34, width - 12, 1, DIM);
                row(c, line.substring(1), height - 29, width, BRIGHT, BRIGHT);
            } else if (line.charAt(0) == '=' || line.charAt(0) == '!') {
                boolean bad = !typing && line.charAt(0) == '!';
                c.rect(3, height - 17, width - 6, 14, bad ? BAD_BACK : FAINT);
                row(c, !typing ? line.substring(1) : "ENTER  SET\tESC  CANCEL", height - 14, width, bad ? BAD : BRIGHT, bad ? BAD : BRIGHT);
            } else {
                boolean more = line.startsWith("+ ");
                row(c, line, 20 + (i - 1) * 12, width, more ? DIM : GREEN, more ? DIM : GREEN);
            }
        }
    }
}
