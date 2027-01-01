package dev.mirny.zarya.client.comms;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.client.monitor.Canvas;
import dev.mirny.zarya.common.SurgeryView;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class SurgeryPages {
    private static final int ACCENT = 0xFF2F6FD8;
    private static final int VALUE = 0xFFFFD27A;
    private static final int WARN = 0xFFFFB000;
    private static final int AIR = 0xFF4FC3FF;
    private static final int ON = 0xFF8A6420;
    private static final int FAILED = 0xFF7A1C16;
    private static final int FAILED_BACK = 0xFF1C0806;
    private static final int DEAD = 0xFF020304;
    private static final int WHITE = 0xFFFFFFFF;
    private static final float ROW = 8.7F;
    private static final float ROWS = 70F;
    private static final int[][] CHECK = {{0, 3}, {1, 4}, {2, 3}, {3, 2}, {4, 1}, {5, 0}};

    private SurgeryPages() {
    }

    public static void draw(Canvas c, SurgeryView view) {
        if (view.stage() == SurgeryView.Stage.OFF) {
            c.rect(0, 0, CommsPages.W, CommsPages.H, DEAD);
            return;
        }
        c.rect(0, 0, CommsPages.W, CommsPages.H, CommsPages.BG);
        c.rect(0, 0, CommsPages.W, 13, CommsPages.HDR);
        c.rect(0, 13, CommsPages.W, 0.75F, CommsPages.LINE);
        c.rect(0, 0, 2.5F, 13, ACCENT);
        c.text("SURGERY CONSOLE", 7, 3.8F, 0.85F, CommsPages.TX);
        if (view.stage() == SurgeryView.Stage.NO_PATIENT) {
            c.textRight("NO PATIENT", 219, 4.5F, 0.65F, CommsPages.DIM2);
            c.textCentered("NO PATIENT ON TABLE", 112, 52, 1, CommsPages.DIM2);
            return;
        }
        String name = view.name().toUpperCase(Locale.ROOT);
        c.textRight(name, 219, 4.5F, fit(c, name, 0.65F, 118), VALUE);
        patient(c, view);
        if (view.stage() == SurgeryView.Stage.NOT_DRAPED) {
            panel(c, 61, 17, 160, 83);
            sprite(c, "surgical_drapes", 125, 27, 32);
            c.textCentered("NOT DRAPED", 141, 66, 1.4F, CommsPages.DIM2);
            return;
        }
        steps(c, view);
        next(c, view);
    }

    private static void patient(Canvas c, SurgeryView view) {
        panel(c, 3, 17, 55, 83);
        c.text("PATIENT", 7, 20, 0.6F, CommsPages.LINE);
        c.text(view.state(), 7, 29, 1, view.state().equals("AWAKE") ? WARN : view.state().equals("DEAD") ? CommsPages.BAD : CommsPages.TX);
        vital(c, 0, "BRUTE", Integer.toString(view.brute()), CommsPages.BAD);
        vital(c, 1, "BURN", Integer.toString(view.burn()), view.burn() == 0 ? CommsPages.DIM2 : AIR);
        vital(c, 2, "TOXIN", Integer.toString(view.toxin()), view.toxin() == 0 ? CommsPages.DIM2 : AIR);
        vital(c, 3, "OXYGEN", Integer.toString(view.oxygen()), view.oxygen() == 0 ? CommsPages.DIM2 : AIR);
        vital(c, 4, "BLOOD", view.blood() + "%", WARN);
    }

    private static void vital(Canvas c, int row, String label, String value, int colour) {
        float y = 43 + row * 11;
        c.text(label, 7, y + 1, 0.6F, CommsPages.DIM2);
        c.textRight(value, 54, y, 0.85F, colour);
        c.rect(7, y + 8, 47, 0.4F, CommsPages.DIM);
    }

    private static void steps(Canvas c, SurgeryView view) {
        panel(c, 61, 17, 97, 83);
        float partWidth = c.textWidth(view.part(), 0.65F);
        c.text(view.procedure(), 65, 20, fit(c, view.procedure(), 0.65F, 86 - partWidth), CommsPages.LINE);
        c.textRight(view.part(), 154, 20, 0.65F, CommsPages.DIM2);
        List<SurgeryView.Row> steps = view.steps();
        int done = view.done();
        float pitch = Math.min(ROW, ROWS / Math.max(1, steps.size()));
        for (int i = 0; i < steps.size(); i++) {
            float y = 29 + i * pitch;
            boolean current = i == done;
            boolean was = steps.get(i).done();
            if (current) c.rect(62, y - 1.2F, 95, pitch - 0.3F, view.failed() ? FAILED : ON);
            if (was) {
                for (int[] dot : CHECK) c.rect(65 + dot[0] * 0.8F, y + 0.6F + dot[1] * 0.8F, 1.3F, 1.3F, CommsPages.GOOD);
            } else {
                c.text(Integer.toString(i + 1), 65.5F, y + 0.5F, 0.65F, current ? CommsPages.TX : CommsPages.DIM2);
            }
            String label = steps.get(i).label();
            c.text(label, 74, y + 0.5F, fit(c, label, 0.65F, 81), current ? WHITE : was ? CommsPages.DIM2 : CommsPages.TX);
        }
    }

    private static void next(Canvas c, SurgeryView view) {
        boolean failed = view.failed();
        c.rect(161, 17, 60, 83, failed ? FAILED_BACK : CommsPages.FBG);
        outline(c, 161, 17, 60, 83, 0.8F, failed ? CommsPages.BAD : CommsPages.LINE);
        if (view.complete() || view.steps().isEmpty()) {
            c.textCentered("COMPLETE", 191, 54, 1, CommsPages.GOOD);
            return;
        }
        int done = view.done();
        c.textCentered(failed ? "STEP FAILED" : "NEXT", 191, 21, 0.65F, failed ? CommsPages.BAD : CommsPages.DIM2);
        String step = view.steps().get(done).label();
        List<String> lines = CommsPages.wrap(c, step, 0.65F, 56);
        for (int i = 0; i < lines.size() && i < 3; i++) c.textCentered(lines.get(i), 191, 29 + i * 6, 0.65F, CommsPages.TX);
        if (!view.item().isEmpty()) sprite(c, view.item(), 175, 46, 30);
        c.textCentered(view.tool(), 191, 80, fit(c, view.tool(), 0.85F, 56), VALUE);
        c.textCentered((done + 1) + " OF " + view.steps().size(), 191, 91, 0.6F, CommsPages.DIM2);
    }

    private static void panel(Canvas c, float x, float y, float w, float h) {
        c.rect(x, y, w, h, CommsPages.PAN);
        outline(c, x, y, w, h, 0.6F, CommsPages.DIM);
    }

    private static void outline(Canvas c, float x, float y, float w, float h, float t, int colour) {
        c.rect(x, y, w, t, colour);
        c.rect(x, y + h - t, w, t, colour);
        c.rect(x, y, t, h, colour);
        c.rect(x + w - t, y, t, h, colour);
    }

    private static float fit(Canvas c, String text, float scale, float width) {
        float natural = c.textWidth(text, 1);
        return natural * scale > width ? width / natural : scale;
    }

    private static void sprite(Canvas c, String item, float x, float y, float size) {
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, item)));
        if (stack.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        TextureAtlasSprite sprite = mc.getItemRenderer().getModel(stack, mc.level, null, 0).getParticleIcon();
        int width = sprite.contents().width();
        int height = sprite.contents().height();
        float px = size / width;
        float py = size / height;
        for (int v = 0; v < height; v++) {
            for (int u = 0; u < width; u++) {
                int abgr = sprite.getPixelRGBA(0, u, v);
                if ((abgr >>> 24) < 128) continue;
                c.rect(x + u * px, y + v * py, px, py, 0xFF000000 | (abgr & 0xFF) << 16 | (abgr & 0xFF00) | (abgr >> 16 & 0xFF));
            }
        }
    }
}
