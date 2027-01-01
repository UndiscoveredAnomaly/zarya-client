package dev.mirny.zarya.client;

import dev.mirny.zarya.block.ConsoleBlock;
import dev.mirny.zarya.panel.PanelTips;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

final class PanelTipHud {
    private static final int WIDTH = 158, PAD = 7, AWAY = 11, LINE_HEIGHT = 8, HEAD = 12;
    private static final int PANEL = 0xD1030509, EDGE = 0x38FFFFFF, CREAM = 0xFFF1EDE6, SOFT = 0xFFD9D4CB;
    private static final float SMALL = 0.75F;

    private PanelTipHud() {
    }

    private static PanelTips.Tip looked(Minecraft mc) {
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return null;
        BlockState state = mc.level.getBlockState(hit.getBlockPos());
        if (!(state.getBlock() instanceof ConsoleBlock console)) return null;
        String pointed = console.pointed(state, hit.getBlockPos(), mc.player.getEyePosition(), hit.getLocation());
        return pointed == null ? null : PanelTips.of(pointed);
    }

    static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!ZaryaClientConfig.panelTooltips() || mc.screen != null || mc.options.hideGui || RecordMode.on() || mc.player == null || mc.level == null || mc.player.isSpectator()) return;
        PanelTips.Tip tip = looked(mc);
        if (tip == null) return;
        Font font = mc.font;
        Component title = Component.literal(tip.title()).withStyle(ChatFormatting.BOLD);
        int width = Math.max(WIDTH, font.width(title) + 2 * PAD);
        List<FormattedCharSequence> body = font.split(FormattedText.of(tip.text()), (int) ((width - 2 * PAD) / SMALL));
        int height = PAD + HEAD + body.size() * LINE_HEIGHT + PAD - 2;
        int middle = g.guiWidth() / 2;
        int x = InspectHud.showing() || middle + AWAY + width > g.guiWidth() ? middle - AWAY - width : middle + AWAY;
        int y = Math.min(g.guiHeight() / 2 + AWAY - 3, g.guiHeight() - height - 2);
        g.fill(x, y, x + width, y + height, PANEL);
        g.renderOutline(x, y, width, height, EDGE);
        Dyslexia.enter();
        g.drawString(font, title, x + PAD, y + PAD, CREAM, false);
        int line = y + PAD + HEAD;
        for (FormattedCharSequence s : body) {
            g.pose().pushPose();
            g.pose().translate(x + PAD, line, 0);
            g.pose().scale(SMALL, SMALL, 1);
            g.drawString(font, s, 0, 0, SOFT, false);
            g.pose().popPose();
            line += LINE_HEIGHT;
        }
        Dyslexia.leave();
    }
}
