package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mirny.zarya.common.NukeScreen;
import dev.mirny.zarya.common.NukeView;
import net.minecraft.Util;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;

final class NukeRender {
    private static final String GLYPHS = "nuke_lcd";
    private static final float LCD_ADVANCE = 0.5005F;
    private static final float LCD_SPACING = 0.02F;
    private static final float TIMER_ADVANCE = 0.8096F;
    private static final float TIMER_SPACING = 0.06F;
    private static final int LCD_BACK = 0xFF000905;
    private static final int LCD_OFF = 0xFF07090A;
    private static final int TIMER_BACK = 0xFF140808;
    private static final int GREEN = 0xFF49FF6A;
    private static final int RED = 0xFFFF3B30;
    private static final int AMBER = 0xFFFFB000;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int RING_DARK = 0xFF2A2B2E;
    private static final int[] SERVICE_LAMPS = {GREEN, RED, RED, GREEN, AMBER, GREEN, AMBER, GREEN};

    private NukeRender() {
    }

    static boolean hidden(String part) {
        NukeView view = NukeClient.view();
        if (part.equals("maintenance_panel")) return view.coverOff();
        if (part.equals("nuke_disk_inserted")) return !view.diskIn();
        return false;
    }

    static void move(PoseStack pose, double[] pivot, String part) {
        if (part.startsWith("key_") || part.equals("arm_button") || part.equals("disarm_button") || part.equals("eject_button")) {
            if (NukeClient.pushed(part)) pose.translate(0, 0, 0.3F);
        } else if (part.startsWith("service_button_") || part.equals("service_mushroom")) {
            if (NukeClient.pushed(part)) pose.translate(0, 0, -0.25F);
        } else if (pivot != null && (part.startsWith("service_switch_") || part.startsWith("service_breaker_handle_"))) {
            if (NukeClient.flipped(part)) {
                pose.translate(0, 2 * pivot[1], 0);
                pose.scale(1, -1, 1);
            }
        } else if (pivot != null && part.startsWith("service_knob_") && NukeClient.flipped(part)) {
            pose.translate(pivot[0], pivot[1], pivot[2]);
            pose.mulPose(Axis.ZP.rotationDegrees(90));
            pose.translate(-pivot[0], -pivot[1], -pivot[2]);
        }
    }

    static int glow(String part) {
        NukeView view = NukeClient.view();
        NukeScreen face = view.face();
        if (face == NukeScreen.DEAD) return part.equals("status_light") ? RING_DARK : 0;
        if (part.equals("lamp_disk")) return view.diskIn() ? GREEN : 0;
        if (part.equals("lamp_code")) return view.codeOk() ? GREEN : 0;
        if (part.equals("lamp_armed")) return view.armed() ? RED : 0;
        if (part.equals("status_light")) {
            if (face == NukeScreen.DEPLOYED) return Util.getMillis() / 160 % 2 == 0 ? RED : 0xFF3A1412;
            if (view.armed()) return RED;
            return face == NukeScreen.READY ? WHITE : 0;
        }
        if (part.startsWith("service_lamp_")) {
            String number = part.substring("service_lamp_".length());
            return NukeClient.flipped("service_switch_" + number) ? SERVICE_LAMPS[Integer.parseInt(number) - 1] : 0;
        }
        return 0;
    }

    static boolean shines(int argb) {
        return argb != 0 && argb != RING_DARK && argb != 0xFF3A1412;
    }

    static void screen(PoseStack pose, MultiBufferSource buffers) {
        NukeView view = NukeClient.view();
        NukeScreen face = view.face();
        boolean dead = face == NukeScreen.DEAD;
        PoseStack.Pose last = pose.last();
        VertexConsumer vc = buffers.getBuffer(ZaryaRenderTypes.glass());
        int back = dead ? LCD_OFF : LCD_BACK;
        quad(vc, last, 29.7F, 18.3F, 32.25F, 30.85F, 1.012F, back);
        quad(vc, last, 29.7F, 20.2F, 30.55F, 29.15F, 1.012F, back);
        quad(vc, last, 18.1F, 23.1F, 32.15F, 30.35F, 43.768F, TIMER_BACK);
        if (dead) return;
        row(pose, buffers, "1", face.top());
        row(pose, buffers, "2", face.bottom(view.digits(), NukeClient.left()));
        if (view.armed()) {
            String time = NukeScreen.clock(NukeClient.left());
            float width = time.length() * TIMER_ADVANCE + (time.length() - 1) * TIMER_SPACING;
            for (int i = 0; i < time.length(); i++) {
                Labels.draw(GLYPHS, "t" + time.charAt(i), pose.last(), buffers, LightTexture.FULL_BRIGHT,
                        -width / 2 + i * (TIMER_ADVANCE + TIMER_SPACING), 0, 0.015F);
            }
        }
    }

    private static void row(PoseStack pose, MultiBufferSource buffers, String row, String text) {
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == ' ') continue;
            Labels.draw(GLYPHS, row + text.charAt(i), pose.last(), buffers, LightTexture.FULL_BRIGHT,
                    -i * (LCD_ADVANCE + LCD_SPACING), 0, -0.015F);
        }
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose pose, float left, float right, float top, float bottom, float z, int argb) {
        vertex(vc, pose, left, top, z, argb);
        vertex(vc, pose, right, top, z, argb);
        vertex(vc, pose, right, bottom, z, argb);
        vertex(vc, pose, left, bottom, z, argb);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, int argb) {
        vc.addVertex(pose, x, y, z).setColor(argb).setUv(0.5F, 0.5F).setLight(LightTexture.FULL_BRIGHT);
    }
}
