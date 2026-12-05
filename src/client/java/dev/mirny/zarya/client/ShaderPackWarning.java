package dev.mirny.zarya.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

final class ShaderPackWarning {
    private static boolean wasInUse;

    private ShaderPackWarning() {
    }

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            wasInUse = false;
            return;
        }
        boolean inUse = ShaderPacks.inUse();
        if (inUse && !wasInUse) mc.player.displayClientMessage(message(), false);
        wasInUse = inUse;
    }

    static void reset() {
        wasInUse = false;
    }

    private static Component message() {
        MutableComponent text = Component.literal("[").withStyle(ChatFormatting.WHITE)
                .append(Component.literal("ZARYA MOD").withStyle(ChatFormatting.AQUA))
                .append(Component.literal(" | ").withStyle(ChatFormatting.WHITE))
                .append(Component.literal("WARNING").withStyle(ChatFormatting.GOLD))
                .append(Component.literal("] > ").withStyle(ChatFormatting.WHITE));
        return text.append(Component.literal("Shader packs are not officially supported and may cause graphical errors.")
                .withStyle(ChatFormatting.GOLD));
    }
}
