package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.InspectData;
import dev.mirny.zarya.net.InspectRequestPayload;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class InspectHud {
    public static final KeyMapping MODIFIER = new KeyMapping("key.zarya.inspect_modifier", org.lwjgl.glfw.GLFW.GLFW_KEY_GRAVE_ACCENT, "key.categories.zarya");

    private static final ResourceLocation UNKNOWN = ResourceLocation.fromNamespaceAndPath("zarya_ss13", "textures/gui/inspect_unknown.png");
    private static final long SHOW_MILLIS = 8000;
    private static final int WIDTH = 190;
    private static final int PAD = 9;
    private static final int PANEL = 0xD1030509;
    private static final int LINE = 0x38FFFFFF;
    private static final int CREAM = 0xFFF1EDE6;
    private static final int LABEL = 0xFF8F8A80;
    private static final int SOFT = 0xFFD9D4CB;
    private static final float SMALL = 0.75F;

    private static volatile InspectData shown;
    private static volatile long expires;

    private InspectHud() {
    }

    public static void show(InspectData data) {
        shown = data;
        expires = System.currentTimeMillis() + SHOW_MILLIS;
    }

    public static void clear() {
        shown = null;
    }

    static boolean showing() {
        return active() != null;
    }

    private static InspectData active() {
        InspectData data = shown;
        if (data != null && System.currentTimeMillis() > expires) {
            shown = null;
            return null;
        }
        return data;
    }

    private static void text(GuiGraphics g, Font font, String s, int x, int y, int colour, float scale) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, s, 0, 0, colour, false);
        g.pose().popPose();
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        InspectData d = active();
        if (d == null || mc.options.hideGui || RecordMode.on() || mc.player == null) return;
        Font font = mc.font;
        boolean card = d.hasId() && !d.trim().isEmpty();
        int textX = PAD + 39;
        int headH = 32;

        List<FormattedCharSequence> body = d.text().isEmpty() ? List.of()
                : font.split(FormattedText.of(d.text()), (int) ((WIDTH - 2 * PAD) / SMALL));
        int bodyH = body.isEmpty() ? 0 : 8 + body.size() * 7 + (d.hasMore() ? 14 : 0) + 4;
        String[][] rows = d.full() ? new String[0][] : new String[][]{{"Face", d.faceCovered() ? "Covered" : "Visible"}, {"Holding", d.holding()}, {"ID", d.hasId() ? "In slot" : "None"}};
        int rowsH = rows.length == 0 ? 0 : rows.length * 15 + 4;
        int height = PAD + headH + PAD + (bodyH > 0 ? bodyH : 0) + rowsH;

        int x = mc.getWindow().getGuiScaledWidth() / 2 + 25;
        int y = mc.getWindow().getGuiScaledHeight() / 2 - 70;
        g.fill(x, y, x + WIDTH, y + height, PANEL);
        g.renderOutline(x, y, WIDTH, height, LINE);

        if (card) {
            ResourceLocation tex = ResourceLocation.fromNamespaceAndPath("zarya_ss13", "textures/item/" + (dev.mirny.zarya.access.CentcomJob.byKey(d.trim()).isPresent() ? "id_card_centcom/" : "id_card/") + d.trim() + ".png");
            g.blit(tex, x + PAD, y + PAD, 32, 32, 24, 12, 36, 36, 256, 256);
        } else {
            g.blit(UNKNOWN, x + PAD, y + PAD, 32, 32, 0, 0, 9, 9, 9, 9);
        }
        text(g, font, d.name().toUpperCase(Locale.ROOT), x + textX, y + PAD + 1, 0xFFFFFFFF, 1.0F);
        if (!d.job().isEmpty()) {
            text(g, font, d.job().toUpperCase(Locale.ROOT), x + textX, y + PAD + 14, SOFT, SMALL);
            text(g, font, d.department().toUpperCase(Locale.ROOT), x + textX, y + PAD + 24, LABEL, 0.65F);
        } else {
            text(g, font, "NO IDENTIFICATION", x + textX, y + PAD + 14, LABEL, 0.65F);
        }

        int cursor = y + PAD + headH + PAD;
        if (bodyH > 0) {
            g.fill(x, cursor - 1, x + WIDTH, cursor, LINE);
            int ty = cursor + 6;
            for (FormattedCharSequence line : body) {
                g.pose().pushPose();
                g.pose().translate(x + PAD, ty, 0);
                g.pose().scale(SMALL, SMALL, 1);
                g.drawString(font, line, 0, 0, SOFT, false);
                g.pose().popPose();
                ty += 7;
            }
            if (d.hasMore()) {
                text(g, font, "INSPECT AGAIN FOR FULL DESCRIPTION", x + PAD, ty + 6, LABEL, 0.6F);
            }
            cursor += bodyH;
        }
        if (rows.length > 0) g.fill(x, cursor - 1, x + WIDTH, cursor, LINE);
        int ry = cursor + 2;
        for (String[] row : rows) {
            text(g, font, row[0].toUpperCase(Locale.ROOT), x + PAD, ry + 4, LABEL, 0.65F);
            String value = row[1].toUpperCase(Locale.ROOT);
            int w = (int) (font.width(value) * SMALL);
            text(g, font, value, x + WIDTH - PAD - w, ry + 3, CREAM, SMALL);
            ry += 15;
            g.fill(x + PAD, ry - 1, x + WIDTH - PAD, ry, 0x1FFFFFFF);
        }
    }

    @EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
    public static final class ModEvents {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent event) {
            event.register(MODIFIER);
        }
    }

    @EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
    public static final class GameEvents {
        @SubscribeEvent
        public static void use(InputEvent.InteractionKeyMappingTriggered event) {
            if (!event.isUseItem() || !MODIFIER.isDown()) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen != null) return;
            InspectData current = active();
            Player target = mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof Player p ? p : null;
            if (target == null) {
                if (current != null) {
                    clear();
                    event.setCanceled(true);
                    event.setSwingHand(false);
                }
                return;
            }
            event.setCanceled(true);
            event.setSwingHand(false);
            if (current != null && current.targetId() == target.getId()) {
                if (current.full() || !current.hasMore()) {
                    clear();
                    return;
                }
                PacketDistributor.sendToServer(new InspectRequestPayload(target.getId(), true));
                return;
            }
            PacketDistributor.sendToServer(new InspectRequestPayload(target.getId(), false));
        }
    }
}
