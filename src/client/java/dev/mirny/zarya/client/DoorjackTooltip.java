package dev.mirny.zarya.client;

import com.mojang.datafixers.util.Either;
import dev.mirny.zarya.common.DoorjackCharges;
import dev.mirny.zarya.item.DoorjackItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

public final class DoorjackTooltip {
    private static final int WIDTH = 100;
    private static final int HEIGHT = 7;

    private DoorjackTooltip() {
    }

    public record Bar(float progress) implements TooltipComponent {
    }

    public static void gather(RenderTooltipEvent.GatherComponents event) {
        var level = Minecraft.getInstance().level;
        if (level == null || !(event.getItemStack().getItem() instanceof DoorjackItem)) return;
        long now = level.getGameTime();
        long[] recharge = DoorjackItem.recharge(event.getItemStack());
        int charges = DoorjackCharges.charges(recharge, now);
        var lines = event.getTooltipElements();
        int at = Math.min(1, lines.size());
        ChatFormatting colour = charges == DoorjackCharges.MAX ? ChatFormatting.GREEN : charges > 0 ? ChatFormatting.YELLOW : ChatFormatting.RED;
        lines.add(at++, Either.left(Component.literal("Charges: ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(charges + "/" + DoorjackCharges.MAX).withStyle(colour))));
        if (charges == DoorjackCharges.MAX) return;
        lines.add(at++, Either.left(Component.literal("Next charge in: ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(DoorjackCharges.clock(DoorjackCharges.ticksToNext(recharge, now))).withStyle(ChatFormatting.WHITE))));
        lines.add(at, Either.right(new Bar(DoorjackCharges.progress(recharge, now))));
    }

    public record ClientBar(Bar bar) implements ClientTooltipComponent {
        @Override
        public int getHeight() {
            return HEIGHT + 3;
        }

        @Override
        public int getWidth(Font font) {
            return WIDTH;
        }

        @Override
        public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
            graphics.fill(x, y + 1, x + WIDTH, y + 1 + HEIGHT, 0xFF8B8B8B);
            graphics.fill(x + 1, y + 2, x + WIDTH - 1, y + HEIGHT, 0xFF202020);
            graphics.fill(x + 1, y + 2, x + 1 + Math.round((WIDTH - 2) * bar.progress()), y + HEIGHT, 0xFF55FF55);
        }
    }
}
